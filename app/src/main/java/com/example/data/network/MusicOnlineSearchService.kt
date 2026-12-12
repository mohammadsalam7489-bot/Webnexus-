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
 * Multi-source keyless full-length native audio engine (100% in-app playback, zero external hops):
 * 1) Audius Open Streaming API -> Full-length real tracks, remixes, lo-fi & covers (2-8 mins), ZERO ads.
 * 2) Internet Archive (archive.org) -> Full-length MP3/M4A/OGG recordings, ZERO ads.
 * 3) Radio Browser Open API -> Continuous 24/7 HTTPS live music stations (Bollywood, Punjabi, Lo-Fi, Retro, Sufi).
 */
object MusicOnlineSearchService {

    private const val FALLBACK_AUDIUS_HOST = "https://discoveryprovider.audius.co"
    private val RADIO_BROWSER_HOSTS = listOf(
        "https://de1.api.radio-browser.info",
        "https://fi1.api.radio-browser.info",
        "https://nl1.api.radio-browser.info"
    )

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
     * Fetches 100% FULL-LENGTH trending & viral showcase tracks (Audius Trending + Viral Hindi/Punjabi/Lo-Fi
     * full remixes + Live 24/7 Bollywood/Punjabi Radio) with HD cover art. Zero 30s cutoffs.
     */
    suspend fun fetchViralReelShowcase(): List<MusicTrack> = withContext(Dispatchers.IO) {
        coroutineScope {
            val host = resolveAudiusHost()
            val trendingDeferred = async {
                fetchAudiusEndpoint(
                    url = "$host/v1/tracks/trending?app_name=WebNexus&limit=10",
                    host = host
                ).filter { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                    .take(5)
                    .mapIndexed { idx, track ->
                        track.copy(viralBadge = if (idx == 0) "TRENDING FULL #1" else "FULL • AD-FREE")
                    }
            }

            val viralFullDeferred = MusicCatalogRepository.fullViralShowcaseQueries.map { (query, badge) ->
                async {
                    val encoded = URLEncoder.encode(query, "UTF-8")
                    fetchAudiusEndpoint(
                        url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=4",
                        host = host
                    ).firstOrNull { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                        ?.copy(viralBadge = badge)
                }
            }

            val radioDeferred = async {
                fetchLiveRadioStations(queryOrTag = "bollywood", byTag = true, limit = 4)
                    .filter { !it.previewAudioUrl.isNullOrBlank() }
                    .take(2)
                    .map { it.copy(viralBadge = "24/7 LIVE RADIO") }
            }

            val viralFull = viralFullDeferred.awaitAll().filterNotNull()
            val trendingFull = trendingDeferred.await()
            val liveRadio = radioDeferred.await()

            val combined = mutableListOf<MusicTrack>()
            val maxLen = maxOf(viralFull.size, trendingFull.size)
            for (i in 0 until maxLen) {
                if (i < viralFull.size) combined += viralFull[i]
                if (i < trendingFull.size) combined += trendingFull[i]
            }
            combined += liveRadio
            combined.distinctBy { it.id }
        }
    }

    /**
     * Fetches 100% FULL-LENGTH songs across Audius, Internet Archive, and 24/7 Live Radio
     * for any selected MusicMood and page. Zero 30-second previews.
     */
    suspend fun fetchLiveMoodFeed(mood: MusicMood, page: Int = 0): List<MusicTrack> = withContext(Dispatchers.IO) {
        val (_, audiusQuery) = MusicCatalogRepository.getMoodQueryPair(mood, page)
        val archiveQuery = MusicCatalogRepository.getArchiveMoodQuery(mood, page)
        val radioTag = MusicCatalogRepository.getRadioTagForMood(mood)

        coroutineScope {
            val audiusDeferred = async {
                val host = resolveAudiusHost()
                val url = if (audiusQuery.isBlank()) {
                    val offset = page * 14
                    "$host/v1/tracks/trending?app_name=WebNexus&limit=14&offset=$offset"
                } else {
                    val encoded = URLEncoder.encode(audiusQuery, "UTF-8")
                    "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=14"
                }
                fetchAudiusEndpoint(url = url, host = host)
            }

            val archiveDeferred = async {
                fetchArchiveAudioTracks(archiveQuery, maxDocs = 6)
            }

            val radioDeferred = async {
                if (page == 0) {
                    fetchLiveRadioStations(queryOrTag = radioTag, byTag = true, limit = 6).take(3)
                } else {
                    emptyList()
                }
            }

            val fullTracks = interleaveFullSources(
                audiusSongs = audiusDeferred.await(),
                archiveSongs = archiveDeferred.await()
            )
            val stations = radioDeferred.await()
            if (stations.isEmpty()) fullTracks else (fullTracks + stations).distinctBy { it.id }
        }
    }

    /**
     * Native in-app multi-query search across Audius, Internet Archive, and Smart 24/7 Radio.
     * Automatically expands multi-word Bollywood/Punjabi queries so users get full-length
     * tracks, remixes, lo-fi versions, and matching live radio right inside WebNexus's player.
     */
    suspend fun searchOnlineSongs(query: String): MusicOnlineSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery(query)
        if (cleaned.length < 2) {
            return@withContext MusicOnlineSearchState.Idle
        }

        val combined = coroutineScope {
            val host = resolveAudiusHost()
            val audiusPrimaryDeferred = async {
                val encoded = URLEncoder.encode(cleaned, "UTF-8")
                fetchAudiusEndpoint(
                    url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=20",
                    host = host
                )
            }

            val tokens = cleaned.split(" ").filter { it.length >= 3 }
            val expansionTerms = buildAudiusExpansionTerms(cleaned, tokens)
            val audiusExpandedDeferred = expansionTerms.map { term ->
                async {
                    val encoded = URLEncoder.encode(term, "UTF-8")
                    fetchAudiusEndpoint(
                        url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=8",
                        host = host
                    )
                }
            }

            val archiveDeferred = async {
                fetchArchiveAudioTracks(cleaned, maxDocs = 8)
            }

            val radioByNameDeferred = async {
                fetchLiveRadioStations(queryOrTag = cleaned, byTag = false, limit = 6)
            }
            val smartRadioTag = MusicCatalogRepository.inferSmartRadioTag(cleaned)
            val radioBySmartTagDeferred = async {
                fetchLiveRadioStations(queryOrTag = smartRadioTag, byTag = true, limit = 6)
            }

            val primaryAudius = audiusPrimaryDeferred.await()
            val extraAudius = if (primaryAudius.size < 6) {
                audiusExpandedDeferred.awaitAll().flatten()
            } else {
                emptyList()
            }
            val allAudius = (primaryAudius + extraAudius).distinctBy { it.id }

            val archiveHits = archiveDeferred.await()
            val fullSongs = interleaveFullSources(
                audiusSongs = allAudius,
                archiveSongs = archiveHits
            )

            val namedStations = radioByNameDeferred.await()
            val tagStations = radioBySmartTagDeferred.await()
            val radios = (namedStations + tagStations).distinctBy { it.id }.take(5)

            (fullSongs + radios).distinctBy { it.id }
        }

        if (combined.isNotEmpty()) {
            MusicOnlineSearchState.Results(query = query.trim(), tracks = combined)
        } else {
            MusicOnlineSearchState.Empty(
                query = query.trim(),
                message = "Abhi is keyword ke liye stream nahi mila. Chhota keyword (jaise singer ka naam) try karo ya 24/7 Radio chalao."
            )
        }
    }

    internal fun buildAudiusExpansionTerms(cleaned: String, tokens: List<String>): List<String> {
        if (tokens.size < 2) return emptyList()
        val candidates = mutableListOf<String>()
        candidates += tokens.take(2).joinToString(" ")
        if (tokens.size >= 3) {
            candidates += tokens.takeLast(2).joinToString(" ")
        }
        candidates += "${tokens.first()} lofi"
        return candidates
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals(cleaned, ignoreCase = true) }
            .distinct()
            .take(3)
    }

    suspend fun fetchLiveRadioStations(
        queryOrTag: String,
        byTag: Boolean = true,
        limit: Int = 20
    ): List<MusicTrack> = withContext(Dispatchers.IO) {
        val safeTerm = queryOrTag.trim().lowercase().take(50)
        if (safeTerm.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(safeTerm, "UTF-8").replace("+", "%20")

        val pathSuffix = if (byTag) {
            "/json/stations/bytag/$encoded?hidebroken=true&order=clickcount&reverse=true&limit=$limit"
        } else {
            "/json/stations/search?name=$encoded&hidebroken=true&order=clickcount&reverse=true&limit=$limit"
        }

        for (host in RADIO_BROWSER_HOSTS) {
            try {
                val req = Request.Builder()
                    .url("$host$pathSuffix")
                    .header("User-Agent", "WebNexusMusic/1.0")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parseRadioBrowserJson(body)
                }
                if (parsed != null) {
                    if (parsed.isNotEmpty() || byTag) return@withContext parsed
                    val tagPath = "/json/stations/bytag/$encoded?hidebroken=true&order=clickcount&reverse=true&limit=$limit"
                    val tagReq = Request.Builder()
                        .url("$host$tagPath")
                        .header("User-Agent", "WebNexusMusic/1.0")
                        .build()
                    val byTagFallback = client.newCall(tagReq).execute().use { resp ->
                        if (!resp.isSuccessful) emptyList()
                        else parseRadioBrowserJson(resp.body?.string().orEmpty())
                    }
                    return@withContext byTagFallback
                }
            } catch (_: Exception) {
                // Try next Radio Browser mirror
            }
        }
        emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseRadioBrowserJson(rawJson: String): List<MusicTrack> {
        return try {
            val items = SimpleJson.parse(rawJson) as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val uuid = (obj["stationuuid"] as? String)?.trim().orEmpty()
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (uuid.isBlank() || name.isBlank()) return@mapNotNull null

                val lastCheckOk = (obj["lastcheckok"] as? Number)?.toInt() ?: 1
                if (lastCheckOk != 1) return@mapNotNull null

                val rawResolved = (obj["url_resolved"] as? String)?.trim().orEmpty()
                val streamUrl = rawResolved.ifBlank { (obj["url"] as? String)?.trim().orEmpty() }
                if (!streamUrl.startsWith("https://", ignoreCase = true)) return@mapNotNull null
                val lowerUrl = streamUrl.lowercase()
                if (lowerUrl.endsWith(".m3u8") || lowerUrl.endsWith(".pls")) return@mapNotNull null

                val codec = (obj["codec"] as? String)?.trim().orEmpty().uppercase()
                if (codec.isNotBlank() && codec !in setOf("MP3", "AAC", "AAC+", "OGG", "OPUS", "FLAC")) {
                    return@mapNotNull null
                }

                val id = "radio_$uuid"
                if (!seen.add(id)) return@mapNotNull null

                val tags = (obj["tags"] as? String)?.trim().orEmpty()
                val country = (obj["country"] as? String)?.trim().orEmpty().ifBlank { "Global" }
                val bitrate = (obj["bitrate"] as? Number)?.toInt() ?: 128
                val favicon = (obj["favicon"] as? String)?.trim()?.takeIf {
                    it.startsWith("https://", ignoreCase = true)
                }

                val mood = inferMoodFromGenre(tags, name, country)
                val qualityText = if (bitrate > 0) "${bitrate}kbps" else "Live"
                MusicTrack(
                    id = id,
                    title = name,
                    artist = "24/7 Live Radio • $country",
                    album = tags.split(',').take(3).filter { it.isNotBlank() }.joinToString(" • ")
                        .ifBlank { "Nonstop Ad-Free Stream" },
                    mood = mood,
                    language = codec.ifBlank { "MP3" },
                    durationLabel = "LIVE 24/7",
                    durationMillis = 0L,
                    bpm = 110,
                    artworkUrl = favicon,
                    previewAudioUrl = streamUrl,
                    externalListenUrl = (obj["homepage"] as? String)?.trim()
                        ?.takeIf { it.startsWith("https://") }
                        ?: MusicCatalogRepository.buildYoutubeMusicSearchUrl(name, "live radio"),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "24/7 Radio • $qualityText",
                    releaseYear = "LIVE",
                    isLiveRadio = true
                )
            }
        } catch (_: Exception) {
            emptyList()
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

    suspend fun findFirstPlayableFullStream(title: String, artist: String): String? = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery("$title $artist")
        if (cleaned.length < 2) return@withContext null

        val host = resolveAudiusHost()
        val encoded = URLEncoder.encode(cleaned, "UTF-8")
        val audiusHit = fetchAudiusEndpoint(
            url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=5",
            host = host
        ).firstOrNull { !it.previewAudioUrl.isNullOrBlank() }?.previewAudioUrl
        if (!audiusHit.isNullOrBlank()) return@withContext audiusHit

        fetchArchiveAudioTracks(cleaned, maxDocs = 3)
            .firstOrNull { !it.previewAudioUrl.isNullOrBlank() }
            ?.previewAudioUrl
    }

    /**
     * Resolves 302 CDN redirects on Audius / Archive streaming URLs before handing the direct HTTPS CDN URL
     * to Android MediaPlayer. Live 24/7 radio URLs are passed directly without Range probes.
     */
    suspend fun resolveFinalStreamUrl(rawUrl: String, isLiveRadio: Boolean = false): String = withContext(Dispatchers.IO) {
        if (isLiveRadio) return@withContext rawUrl
        try {
            val headReq = Request.Builder()
                .url(rawUrl)
                .header("User-Agent", "WebNexusMusic/1.0")
                .head()
                .build()
            client.newCall(headReq).execute().use { resp ->
                val resolved = resp.request.url.toString()
                if (resp.isSuccessful && (resolved.startsWith("https://") || resolved.startsWith("http://"))) {
                    return@withContext resolved
                }
            }
        } catch (_: Exception) {
        }

        try {
            val getReq = Request.Builder()
                .url(rawUrl)
                .header("User-Agent", "WebNexusMusic/1.0")
                .header("Range", "bytes=0-1")
                .get()
                .build()
            client.newCall(getReq).execute().use { resp ->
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

    private suspend fun fetchArchiveAudioTracks(query: String, maxDocs: Int = 6): List<MusicTrack> = coroutineScope {
        try {
            val safeTerm = query.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()
            if (safeTerm.length < 2) return@coroutineScope emptyList()
            val luceneQuery = "(title:($safeTerm) OR creator:($safeTerm) OR subject:($safeTerm)) AND mediatype:(audio)"
            val encodedQuery = URLEncoder.encode(luceneQuery, "UTF-8")
            val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedQuery" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year&rows=${maxDocs + 3}&output=json"
            val req = Request.Builder()
                .url(searchUrl)
                .header("User-Agent", "WebNexusMusic/1.0")
                .build()
            val docs = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                parseArchiveSearchJson(resp.body?.string().orEmpty())
            }
            if (docs.isEmpty()) return@coroutineScope emptyList()

            docs.take(maxDocs).map { doc ->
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
                val lenSec = parseArchiveLengthSeconds(obj["length"]?.toString())
                val isSampleOrPreview = "sample" in lower && "full" !in lower
                val isSongDuration = lenSec in 45L..900L
                val score = extScore +
                    (if ("mp3" in format) 20 else 0) +
                    (if ((obj["source"] as? String) == "original") 10 else 0) +
                    (if (isSongDuration) 15 else 0) -
                    (if (isSampleOrPreview) 30 else 0)

                if (score > bestScore) {
                    bestScore = score
                    bestName = name
                    bestLengthSec = lenSec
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
