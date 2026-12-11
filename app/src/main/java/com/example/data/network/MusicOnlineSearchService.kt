package com.example.data.network

import com.example.data.local.MusicCatalogRepository
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed interface MusicOnlineSearchState {
    data object Idle : MusicOnlineSearchState
    data class Loading(val query: String) : MusicOnlineSearchState
    data class Results(
        val query: String,
        val tracks: List<MusicTrack>
    ) : MusicOnlineSearchState
    data class Empty(val query: String, val message: String) : MusicOnlineSearchState
}

internal data class ArchiveSearchDoc(
    val identifier: String,
    val title: String,
    val creator: String,
    val year: String
)

/**
 * Triple-source keyless live online music search:
 * 1) Audius Open Streaming API -> Full-length real songs (2-6 mins), ZERO ads, high-res cover art.
 * 2) Internet Archive (archive.org) -> Open full-length MP3/M4A/OGG recordings (classical, indie, devotional, retro), ZERO ads.
 * 3) iTunes Search API (India + Global) -> Official commercial film/album catalog with 30s ad-free previews.
 */
object MusicOnlineSearchService {

    private const val FALLBACK_AUDIUS_HOST = "https://discoveryprovider.audius.co"

    @Volatile
    private var cachedAudiusHost: String? = null

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun fetchTrendingAdFreeTracks(): List<MusicTrack> = withContext(Dispatchers.IO) {
        val host = resolveAudiusHost()
        fetchAudiusEndpoint(
            url = "$host/v1/tracks/trending?app_name=WebNexus&limit=20",
            host = host
        )
    }

    /**
     * Fetches real trending & viral Instagram/YouTube Reel songs + Audius Trending full songs
     * with HD cover art for the interactive Viral Reels Showcase Carousel.
     */
    suspend fun fetchViralReelShowcase(): List<MusicTrack> = withContext(Dispatchers.IO) {
        coroutineScope {
            val audiusDeferred = async {
                val host = resolveAudiusHost()
                fetchAudiusEndpoint(
                    url = "$host/v1/tracks/trending?app_name=WebNexus&limit=10",
                    host = host
                ).filter { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                    .take(5)
                    .mapIndexed { idx, track ->
                        track.copy(viralBadge = if (idx == 0) "VIRAL FULL • AD-FREE" else "TRENDING FULL • AD-FREE")
                    }
            }

            val reelQueriesDeferred = MusicCatalogRepository.viralReelQueries.map { (query, badge) ->
                async {
                    val hit = fetchFromItunes(query, countryCode = "IN", limit = 2)
                        .ifEmpty { fetchFromItunes(query, countryCode = "US", limit = 2) }
                        .firstOrNull { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                    hit?.copy(viralBadge = badge)
                }
            }

            val viralItunes = reelQueriesDeferred.awaitAll().filterNotNull()
            val viralAudius = audiusDeferred.await()

            val combined = mutableListOf<MusicTrack>()
            val maxLen = maxOf(viralItunes.size, viralAudius.size)
            for (i in 0 until maxLen) {
                if (i < viralItunes.size) combined += viralItunes[i]
                if (i < viralAudius.size) combined += viralAudius[i]
            }
            combined.distinctBy { it.id }
        }
    }

    /**
     * Fetches real live songs across Audius (Full Ad-Free), Internet Archive (Full MP3), and iTunes
     * for any selected MusicMood and pagination index. Zero fake/dummy items.
     */
    suspend fun fetchLiveMoodFeed(mood: MusicMood, page: Int = 0): List<MusicTrack> = withContext(Dispatchers.IO) {
        val (itunesQuery, audiusQuery) = MusicCatalogRepository.getMoodQueryPair(mood, page)
        coroutineScope {
            val audiusDeferred = async {
                val host = resolveAudiusHost()
                val url = if (audiusQuery.isBlank()) {
                    val offset = page * 12
                    "$host/v1/tracks/trending?app_name=WebNexus&limit=12&offset=$offset"
                } else {
                    val encoded = URLEncoder.encode(audiusQuery, "UTF-8")
                    "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=12"
                }
                fetchAudiusEndpoint(url = url, host = host)
            }

            val itunesDeferred = async {
                fetchFromItunes(itunesQuery, countryCode = "IN", limit = 16)
                    .ifEmpty { fetchFromItunes(itunesQuery, countryCode = "US", limit = 16) }
            }

            val archiveDeferred = async {
                if (page == 0 && (mood == MusicMood.SUFI_BHAKTI || mood == MusicMood.RETRO_90S || mood == MusicMood.ALL)) {
                    fetchArchiveAudioTracks(itunesQuery.split(" ").take(2).joinToString(" "))
                } else {
                    emptyList()
                }
            }

            val fullSongs = interleaveFullSources(
                audiusSongs = audiusDeferred.await(),
                archiveSongs = archiveDeferred.await()
            )
            val previewSongs = itunesDeferred.await()
            interleaveResults(fullSongs = fullSongs, previewSongs = previewSongs)
        }
    }

    suspend fun searchOnlineSongs(query: String): MusicOnlineSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery(query)
        if (cleaned.length < 2) {
            return@withContext MusicOnlineSearchState.Idle
        }

        val combined = coroutineScope {
            val audiusDeferred = async {
                val host = resolveAudiusHost()
                val encoded = URLEncoder.encode(cleaned, "UTF-8")
                fetchAudiusEndpoint(
                    url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=20",
                    host = host
                )
            }
            val archiveDeferred = async {
                fetchArchiveAudioTracks(cleaned)
            }
            val itunesDeferred = async {
                fetchFromItunes(cleaned, countryCode = "IN", limit = 20)
                    .ifEmpty { fetchFromItunes(cleaned, countryCode = "US", limit = 20) }
            }

            val fullSongs = interleaveFullSources(
                audiusSongs = audiusDeferred.await(),
                archiveSongs = archiveDeferred.await()
            )
            val previewSongs = itunesDeferred.await()
            interleaveResults(fullSongs = fullSongs, previewSongs = previewSongs)
        }

        if (combined.isNotEmpty()) {
            MusicOnlineSearchState.Results(query = query.trim(), tracks = combined)
        } else {
            MusicOnlineSearchState.Empty(
                query = query.trim(),
                message = "Online server se koi stream nahi mila ya internet slow hai. Neeche YouTube Music par full song open kar sakte ho."
            )
        }
    }

    private fun interleaveFullSources(
        audiusSongs: List<MusicTrack>,
        archiveSongs: List<MusicTrack>
    ): List<MusicTrack> {
        if (audiusSongs.isEmpty()) return archiveSongs
        if (archiveSongs.isEmpty()) return audiusSongs
        val merged = mutableListOf<MusicTrack>()
        val maxLen = maxOf(audiusSongs.size, archiveSongs.size)
        for (i in 0 until maxLen) {
            if (i < audiusSongs.size) merged += audiusSongs[i]
            if (i < archiveSongs.size) merged += archiveSongs[i]
        }
        return merged.distinctBy { it.id }
    }

    private fun interleaveResults(
        fullSongs: List<MusicTrack>,
        previewSongs: List<MusicTrack>
    ): List<MusicTrack> {
        if (fullSongs.isEmpty()) return previewSongs
        if (previewSongs.isEmpty()) return fullSongs
        val merged = mutableListOf<MusicTrack>()
        // Show top official catalog hits + full ad-free tracks together cleanly
        val maxLen = maxOf(fullSongs.size, previewSongs.size)
        for (i in 0 until maxLen) {
            if (i < fullSongs.size) merged += fullSongs[i]
            if (i < previewSongs.size) merged += previewSongs[i]
        }
        return merged.distinctBy { it.id }
    }

    suspend fun findFirstPlayablePreview(title: String, artist: String): Pair<String, Boolean>? = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery("$title $artist")
        if (cleaned.length < 2) return@withContext null

        val host = resolveAudiusHost()
        val encoded = URLEncoder.encode(cleaned, "UTF-8")
        val fullHit = fetchAudiusEndpoint(
            url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=5",
            host = host
        ).firstOrNull { !it.previewAudioUrl.isNullOrBlank() }
        if (fullHit?.previewAudioUrl != null) {
            return@withContext fullHit.previewAudioUrl to true
        }

        val itunesHits = fetchFromItunes(cleaned, countryCode = "IN", limit = 5)
            .ifEmpty { fetchFromItunes(cleaned, countryCode = "US", limit = 5) }
        val preview = itunesHits.firstOrNull { !it.previewAudioUrl.isNullOrBlank() }?.previewAudioUrl
        preview?.let { it to false }
    }

    /**
     * Resolves 302 CDN redirects on Audius / streaming URLs before handing the direct HTTPS CDN URL
     * to Android MediaPlayer so playback starts reliably without redirect stalls.
     */
    suspend fun resolveFinalStreamUrl(rawUrl: String): String = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(rawUrl)
                .header("User-Agent", "WebNexusMusic/1.0")
                .header("Range", "bytes=0-1")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val resolved = resp.request.url.toString()
                if (resolved.startsWith("https://") || resolved.startsWith("http://")) resolved else rawUrl
            }
        } catch (_: Exception) {
            rawUrl
        }
    }

    private fun resolveAudiusHost(): String {
        cachedAudiusHost?.let { return it }
        return try {
            val req = Request.Builder()
                .url("https://api.audius.co")
                .header("User-Agent", "WebNexusMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return FALLBACK_AUDIUS_HOST
                val body = resp.body?.string().orEmpty()
                @Suppress("UNCHECKED_CAST")
                val root = SimpleJson.parse(body) as? Map<String, Any?>
                val nodes = (root?.get("data") as? List<Any?>)
                    ?.mapNotNull { (it as? String)?.trim()?.removeSuffix("/") }
                    ?.filter { it.startsWith("https://") }
                    .orEmpty()
                val picked = nodes.firstOrNull() ?: FALLBACK_AUDIUS_HOST
                cachedAudiusHost = picked
                picked
            }
        } catch (_: Exception) {
            FALLBACK_AUDIUS_HOST
        }
    }

    private fun fetchAudiusEndpoint(url: String, host: String): List<MusicTrack> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "WebNexusMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                parseAudiusJson(body, host)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchFromItunes(query: String, countryCode: String, limit: Int): List<MusicTrack> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://itunes.apple.com/search?term=$encoded&media=music&entity=song&country=$countryCode&limit=$limit"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "WebNexusMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                parseItunesSearchJson(body)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun fetchArchiveAudioTracks(query: String): List<MusicTrack> = coroutineScope {
        try {
            val safeTerm = query.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()
            if (safeTerm.length < 2) return@coroutineScope emptyList()
            val luceneQuery = "(title:($safeTerm) OR creator:($safeTerm) OR subject:($safeTerm)) AND mediatype:(audio)"
            val encodedQuery = URLEncoder.encode(luceneQuery, "UTF-8")
            val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedQuery" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year&rows=8&output=json"
            val req = Request.Builder()
                .url(searchUrl)
                .header("User-Agent", "WebNexusMusic/1.0")
                .build()
            val docs = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                parseArchiveSearchJson(resp.body?.string().orEmpty())
            }
            if (docs.isEmpty()) return@coroutineScope emptyList()

            docs.take(5).map { doc ->
                async {
                    fetchArchiveMetadataTrack(doc)
                }
            }.awaitAll().filterNotNull()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchArchiveMetadataTrack(doc: ArchiveSearchDoc): MusicTrack? {
        return try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/${doc.identifier}/files")
                .header("User-Agent", "WebNexusMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return null
                pickBestArchiveAudioFile(body, doc)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseArchiveSearchJson(rawJson: String): List<ArchiveSearchDoc> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val response = root["response"] as? Map<String, Any?> ?: return emptyList()
            val docs = response["docs"] as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            docs.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val identifier = (obj["identifier"] as? String)?.trim().orEmpty()
                val title = when (val t = obj["title"]) {
                    is String -> t.trim()
                    is List<*> -> t.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }
                if (identifier.isBlank() || title.isBlank() || !seen.add(identifier)) return@mapNotNull null
                val creator = when (val c = obj["creator"]) {
                    is String -> c.trim()
                    is List<*> -> c.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }.ifBlank { "Internet Archive Audio" }
                val year = (obj["year"]?.toString())?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "Open"

                ArchiveSearchDoc(
                    identifier = identifier,
                    title = title,
                    creator = creator,
                    year = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun pickBestArchiveAudioFile(rawFilesJson: String, doc: ArchiveSearchDoc): MusicTrack? {
        return try {
            val root = SimpleJson.parse(rawFilesJson) as? Map<String, Any?> ?: return null
            val files = root["result"] as? List<Any?> ?: return null

            var bestName: String? = null
            var bestScore = -1
            var bestLengthSec = 0L

            files.forEach { entry ->
                val obj = entry as? Map<String, Any?> ?: return@forEach
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isBlank()) return@forEach
                val lower = name.lowercase()
                val isPrivate = (obj["private"] as? String).equals("true", ignoreCase = true)
                if (isPrivate) return@forEach

                val extScore = when {
                    lower.endsWith(".mp3") -> 100
                    lower.endsWith(".m4a") -> 85
                    lower.endsWith(".ogg") -> 70
                    else -> -1
                }
                if (extScore < 0) return@forEach

                val format = (obj["format"] as? String).orEmpty().lowercase()
                val isSampleOrPreview = "sample" in lower && "full" !in lower
                val score = extScore +
                    (if ("mp3" in format) 20 else 0) +
                    (if ((obj["source"] as? String) == "original") 10 else 0) -
                    (if (isSampleOrPreview) 30 else 0)

                if (score > bestScore) {
                    bestScore = score
                    bestName = name
                    bestLengthSec = parseArchiveLengthSeconds(obj["length"]?.toString())
                }
            }

            val chosenName = bestName ?: return null
            val encodedPath = chosenName.split('/').joinToString("/") { segment ->
                URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
            }
            val safeSec = if (bestLengthSec > 0L) bestLengthSec else 180L
            val durationLabel = if (bestLengthSec > 0L) {
                "%d:%02d".format(bestLengthSec / 60L, bestLengthSec % 60L)
            } else {
                "Full"
            }
            val mood = inferMoodFromGenre("archive audio", doc.title, doc.creator)

            MusicTrack(
                id = "archive_${doc.identifier}",
                title = doc.title,
                artist = doc.creator,
                album = "Internet Archive (${doc.year})",
                mood = mood,
                language = "Open Audio",
                durationLabel = durationLabel,
                durationMillis = safeSec * 1000L,
                bpm = 100,
                artworkUrl = "https://archive.org/services/img/${doc.identifier}",
                previewAudioUrl = "https://archive.org/download/${doc.identifier}/$encodedPath",
                externalListenUrl = "https://archive.org/details/${doc.identifier}",
                accentHex = accentForMood(mood),
                isOnlineLive = true,
                isFullStream = true,
                sourceBadge = "Archive Full • Ad-Free",
                releaseYear = doc.year
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseArchiveLengthSeconds(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val cleaned = raw.trim()
        if (":" in cleaned) {
            val parts = cleaned.split(":").mapNotNull { it.toDoubleOrNull()?.toLong() }
            return when (parts.size) {
                2 -> (parts[0] * 60L + parts[1]).coerceAtLeast(0L)
                3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]).coerceAtLeast(0L)
                else -> 0L
            }
        }
        return cleaned.toDoubleOrNull()?.toLong()?.coerceAtLeast(0L) ?: 0L
    }

    internal fun cleanMusicQuery(raw: String): String {
        return raw.trim()
            .replace(Regex("\\s+"), " ")
            .take(80)
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseAudiusJson(rawJson: String, hostBaseUrl: String = FALLBACK_AUDIUS_HOST): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val items = root["data"] as? List<Any?> ?: return emptyList()
            val cleanHost = hostBaseUrl.removeSuffix("/")
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val trackId = (obj["id"] as? String)?.trim().orEmpty()
                val title = (obj["title"] as? String)?.trim().orEmpty()
                if (trackId.isBlank() || title.isBlank()) return@mapNotNull null

                val isStreamable = (obj["is_streamable"] as? Boolean) ?: true
                if (!isStreamable) return@mapNotNull null

                val userObj = obj["user"] as? Map<String, Any?>
                val artist = (userObj?.get("name") as? String)?.trim().orEmpty()
                    .ifBlank { (userObj?.get("handle") as? String)?.trim().orEmpty() }
                    .ifBlank { "Independent Artist" }

                val id = "audius_$trackId"
                if (!seen.add(id)) return@mapNotNull null

                val genre = (obj["genre"] as? String)?.trim().orEmpty()
                val moodText = (obj["mood"] as? String)?.trim().orEmpty()
                val durationSec = ((obj["duration"] as? Number)?.toLong() ?: 180L).coerceAtLeast(10L)
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)

                val artworkMap = obj["artwork"] as? Map<String, Any?>
                val artworkUrl = listOf("480x480", "150x150", "1000x1000")
                    .firstNotNullOfOrNull { key -> (artworkMap?.get(key) as? String)?.trim()?.takeIf { it.startsWith("https://") } }

                val releaseDate = (obj["release_date"] as? String)?.trim().orEmpty()
                val year = releaseDate.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) } ?: "2026"

                val mood = inferMoodFromGenre("$genre $moodText", title, artist)
                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = genre.ifBlank { "Audius Open Stream" },
                    mood = mood,
                    language = genre.ifBlank { "Full Audio" },
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = 100,
                    artworkUrl = artworkUrl,
                    previewAudioUrl = "$cleanHost/v1/tracks/$trackId/stream?app_name=WebNexus",
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "Full • Ad-Free",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseItunesSearchJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val results = root["results"] as? List<Any?> ?: return emptyList()
            val seenIds = mutableSetOf<String>()

            results.mapNotNull { item ->
                val obj = item as? Map<String, Any?> ?: return@mapNotNull null
                val trackName = (obj["trackName"] as? String)?.trim().orEmpty()
                val artistName = (obj["artistName"] as? String)?.trim().orEmpty()
                if (trackName.isBlank() || artistName.isBlank()) return@mapNotNull null

                val rawId = (obj["trackId"] as? Number)?.toLong()?.toString()
                    ?: "${trackName.lowercase()}_${artistName.lowercase()}"
                val id = "live_$rawId"
                if (!seenIds.add(id)) return@mapNotNull null

                val album = (obj["collectionName"] as? String)?.trim().orEmpty()
                    .ifBlank { "Single Release" }
                val genre = (obj["primaryGenreName"] as? String)?.trim().orEmpty()
                val previewUrl = (obj["previewUrl"] as? String)?.trim()?.takeIf {
                    it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
                }?.replace("http://", "https://")

                val artwork100 = (obj["artworkUrl100"] as? String)?.trim().orEmpty()
                val artworkHd = if (artwork100.isNotBlank()) {
                    artwork100
                        .replace("http://", "https://")
                        .replace("100x100bb", "600x600bb")
                } else {
                    null
                }

                val durationMs = (obj["trackTimeMillis"] as? Number)?.toLong() ?: 180_000L
                val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
                val mins = totalSec / 60L
                val secs = totalSec % 60L
                val durationLabel = "%d:%02d".format(mins, secs)

                val releaseDate = (obj["releaseDate"] as? String)?.trim().orEmpty()
                val year = releaseDate.take(4).takeIf { it.all(Char::isDigit) && it.length == 4 } ?: "2026"

                val mood = inferMoodFromGenre(genre, trackName, artistName)
                MusicTrack(
                    id = id,
                    title = trackName,
                    artist = artistName,
                    album = album,
                    mood = mood,
                    language = genre.ifBlank { "Online Music" },
                    durationLabel = durationLabel,
                    durationMillis = durationMs,
                    bpm = 100,
                    artworkUrl = artworkHd,
                    previewAudioUrl = previewUrl,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(trackName, artistName),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = false,
                    sourceBadge = "30s Preview",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun accentForMood(mood: MusicMood): Long = when (mood) {
        MusicMood.BOLLYWOOD -> 0xFF00E5FF
        MusicMood.PUNJABI -> 0xFFFFC857
        MusicMood.LOFI_CHILL -> 0xFF9D6BFF
        MusicMood.ENGLISH_POP -> 0xFF22E58A
        MusicMood.WORKOUT_PHONK -> 0xFFFF5C7A
        MusicMood.RETRO_90S -> 0xFFFF9F43
        MusicMood.SUFI_BHAKTI -> 0xFFFFC857
        MusicMood.ALL -> 0xFF00E5FF
    }

    private fun inferMoodFromGenre(genre: String, title: String, artist: String): MusicMood {
        val combined = "$genre $title $artist".lowercase()
        return when {
            "punjabi" in combined || "bhangra" in combined || "diljit" in combined || "moose" in combined || "aujla" in combined ->
                MusicMood.PUNJABI
            "sufi" in combined || "devotional" in combined || "bhajan" in combined || "qawwali" in combined ->
                MusicMood.SUFI_BHAKTI
            "lofi" in combined || "lo-fi" in combined || "chill" in combined || "ambient" in combined ->
                MusicMood.LOFI_CHILL
            "hip-hop" in combined || "rap" in combined || "workout" in combined || "phonk" in combined ->
                MusicMood.WORKOUT_PHONK
            "bollywood" in combined || "hindi" in combined || "indian" in combined || "soundtrack" in combined ->
                MusicMood.BOLLYWOOD
            else -> MusicMood.ENGLISH_POP
        }
    }
}
