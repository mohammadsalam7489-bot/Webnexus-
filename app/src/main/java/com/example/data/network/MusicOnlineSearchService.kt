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
import java.util.concurrent.ConcurrentHashMap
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
 * 1) JioSaavn Open Community Mirrors -> Full 320kbps/160kbps Bollywood, Bhojpuri, South (Tamil/Telugu/Kannada/Malayalam), Punjabi & Indian Indie songs.
 * 2) Piped / Invidious YT Audio Mirrors -> Spotify-scale catalog for Meta/Instagram Reels viral hits, remixes, slowed+reverb, DJ mixes & any rare track.
 * 3) Audius Open Streaming API -> Full-length independent/remix tracks, ZERO ads.
 * 4) Internet Archive (archive.org) -> Full-length MP3/M4A/OGG recordings.
 * 5) Radio Browser Open API -> Continuous 24/7 HTTPS live music stations (Bollywood, Bhojpuri, South, Punjabi, Lo-Fi, Retro, Sufi).
 */
object MusicOnlineSearchService {

    const val WEBYT_SCHEME = "webyt://"

    private const val FALLBACK_AUDIUS_HOST = "https://discoveryprovider.audius.co"
    private const val YT_CACHE_TTL_MS = 20 * 60 * 1000L

    private val SAAVN_HOSTS = listOf(
        "https://saavn.sumit.co",
        "https://saavn.dev",
        "https://jiosaavn-api-privatecvc2.vercel.app",
        "https://jiosaavn-api.vercel.app",
        "https://jiosaavn-api-2-harshithashok.vercel.app"
    )

    private val PIPED_HOSTS = listOf(
        "https://pipedapi.kavin.rocks",
        "https://api.piped.private.coffee",
        "https://pipedapi.adminforge.de",
        "https://pipedapi.in.projectsegfau.lt"
    )

    private val INVIDIOUS_HOSTS = listOf(
        "https://inv.nadeko.net",
        "https://iv.datura.network",
        "https://invidious.nerdvpn.de",
        "https://yewtu.be"
    )

    private val RADIO_BROWSER_HOSTS = listOf(
        "https://de1.api.radio-browser.info",
        "https://fi1.api.radio-browser.info",
        "https://nl1.api.radio-browser.info"
    )

    @Volatile
    private var cachedAudiusHost: String? = null

    private val resolvedYtStreamCache = ConcurrentHashMap<String, Pair<String, Long>>()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    suspend fun fetchTrendingAdFreeTracks(): List<MusicTrack> = withContext(Dispatchers.IO) {
        coroutineScope {
            val saavnHindiDeferred = async { searchSaavnSongsConcurrently("hindi viral trending 2025", limit = 8) }
            val saavnRegionalDeferred = async { searchSaavnSongsConcurrently("pawan singh bhojpuri pushpa 2", limit = 6) }
            val ytReelsDeferred = async { searchYoutubeAudioTracksConcurrently("instagram trending reels song india 2025", limit = 6) }
            val audiusDeferred = async {
                val host = resolveAudiusHost()
                fetchAudiusEndpoint(
                    url = "$host/v1/tracks/trending?app_name=WebNexus&limit=8",
                    host = host
                )
            }

            val fullList = interleaveAllSources(
                saavnSongs = (saavnHindiDeferred.await() + saavnRegionalDeferred.await()).distinctBy { it.id },
                ytSongs = ytReelsDeferred.await(),
                audiusSongs = audiusDeferred.await(),
                archiveSongs = emptyList()
            )
            if (fullList.size >= 8) {
                fullList.take(24)
            } else {
                val itunesBackup = searchItunesSongs("hindi bollywood bhojpuri hits", country = "IN", limit = 12)
                (fullList + itunesBackup).distinctBy { it.id }.take(24)
            }
        }
    }

    /**
     * Fetches 100% FULL-LENGTH trending & viral showcase tracks across Meta Reels, Bhojpuri,
     * South Indian, Bollywood, Punjabi + Live 24/7 Radio with HD cover art.
     */
    suspend fun fetchViralReelShowcase(): List<MusicTrack> = withContext(Dispatchers.IO) {
        coroutineScope {
            val host = resolveAudiusHost()
            val viralFullDeferred = MusicCatalogRepository.fullViralShowcaseQueries.map { (query, badge) ->
                async {
                    val saavnHit = searchSaavnSongsConcurrently(query, limit = 3)
                        .firstOrNull { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                    val hit = saavnHit
                        ?: searchYoutubeAudioTracksConcurrently(query, limit = 3)
                            .firstOrNull { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                        ?: run {
                            val encoded = URLEncoder.encode(query, "UTF-8")
                            fetchAudiusEndpoint(
                                url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=4",
                                host = host
                            ).firstOrNull { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                        }
                        ?: searchItunesSongs(query, country = "IN", limit = 3)
                            .firstOrNull { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                    hit?.copy(viralBadge = badge)
                }
            }

            val trendingSaavnDeferred = async {
                searchSaavnSongsConcurrently("trending reels hindi 2025", limit = 6)
                    .filter { !it.artworkUrl.isNullOrBlank() && !it.previewAudioUrl.isNullOrBlank() }
                    .take(3)
                    .mapIndexed { idx, track ->
                        track.copy(viralBadge = if (idx == 0) "TRENDING #1" else "TRENDING")
                    }
            }

            val radioDeferred = async {
                fetchLiveRadioStations(queryOrTag = "bollywood", byTag = true, limit = 4)
                    .filter { !it.previewAudioUrl.isNullOrBlank() }
                    .take(2)
                    .map { it.copy(viralBadge = "LIVE RADIO") }
            }

            val viralFull = viralFullDeferred.awaitAll().filterNotNull()
            val trendingFull = trendingSaavnDeferred.await()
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
     * Fetches songs across JioSaavn Mirrors, Piped/Invidious YT Audio,
     * Audius, Internet Archive, iTunes India, and 24/7 Live Radio for any MusicMood and page.
     */
    suspend fun fetchLiveMoodFeed(mood: MusicMood, page: Int = 0): List<MusicTrack> = withContext(Dispatchers.IO) {
        val saavnQuery = MusicCatalogRepository.getSaavnMoodQuery(mood, page)
        val ytQuery = MusicCatalogRepository.getYtMusicMoodQuery(mood, page)
        val (_, audiusQuery) = MusicCatalogRepository.getMoodQueryPair(mood, page)
        val archiveQuery = MusicCatalogRepository.getArchiveMoodQuery(mood, page)
        val radioTag = MusicCatalogRepository.getRadioTagForMood(mood)

        coroutineScope {
            val saavnDeferred = async {
                searchSaavnSongsConcurrently(saavnQuery, limit = 16)
            }
            val ytDeferred = async {
                searchYoutubeAudioTracksConcurrently(ytQuery, limit = 10)
            }
            val audiusDeferred = async {
                val host = resolveAudiusHost()
                val url = if (audiusQuery.isBlank()) {
                    val offset = page * 8
                    "$host/v1/tracks/trending?app_name=WebNexus&limit=8&offset=$offset"
                } else {
                    val encoded = URLEncoder.encode(audiusQuery, "UTF-8")
                    "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=8"
                }
                fetchAudiusEndpoint(url = url, host = host)
            }
            val archiveDeferred = async {
                fetchArchiveAudioTracks(archiveQuery, maxDocs = 4)
            }
            val radioDeferred = async {
                if (page == 0) {
                    fetchLiveRadioStations(queryOrTag = radioTag, byTag = true, limit = 5).take(3)
                } else {
                    emptyList()
                }
            }

            val fullTracks = interleaveAllSources(
                saavnSongs = saavnDeferred.await(),
                ytSongs = ytDeferred.await(),
                audiusSongs = audiusDeferred.await(),
                archiveSongs = archiveDeferred.await()
            )
            val tracksWithBackup = if (fullTracks.size >= 4) {
                fullTracks
            } else {
                val itunesBackup = searchItunesSongs(saavnQuery, country = "IN", limit = 14)
                (fullTracks + itunesBackup).distinctBy { it.id }
            }
            val stations = radioDeferred.await()
            if (stations.isEmpty()) tracksWithBackup else (tracksWithBackup + stations).distinctBy { it.id }
        }
    }

    /**
     * Universal Spotify-scale in-app search across JioSaavn Mirrors, Piped/Invidious YT Audio,
     * Audius, Internet Archive, and Smart 24/7 Radio. Covers Bhojpuri, Hindi, South Indian,
     * Punjabi, English, and Meta/Instagram Trending Reels tracks with full-length playback.
     */
    suspend fun searchOnlineSongs(query: String): MusicOnlineSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery(query)
        if (cleaned.length < 2) {
            return@withContext MusicOnlineSearchState.Idle
        }

        val simplified = simplifyMusicSearchQuery(cleaned)
        val combined = coroutineScope {
            val saavnPrimaryDeferred = async {
                searchSaavnSongsConcurrently(cleaned, limit = 20)
            }
            val saavnSimplifiedDeferred = async {
                if (simplified.isNotBlank() && !simplified.equals(cleaned, ignoreCase = true)) {
                    searchSaavnSongsConcurrently(simplified, limit = 15)
                } else {
                    emptyList()
                }
            }
            val ytPrimaryDeferred = async {
                searchYoutubeAudioTracksConcurrently(cleaned, limit = 14)
            }
            val itunesIndiaDeferred = async {
                searchItunesSongs(cleaned, country = "IN", limit = 18)
            }
            val host = resolveAudiusHost()
            val audiusPrimaryDeferred = async {
                val encoded = URLEncoder.encode(cleaned, "UTF-8")
                fetchAudiusEndpoint(
                    url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=10",
                    host = host
                )
            }

            val tokens = cleaned.split(" ").filter { it.length >= 3 }
            val expansionTerms = buildAudiusExpansionTerms(cleaned, tokens)
            val audiusExpandedDeferred = expansionTerms.map { term ->
                async {
                    val encoded = URLEncoder.encode(term, "UTF-8")
                    fetchAudiusEndpoint(
                        url = "$host/v1/tracks/search?query=$encoded&app_name=WebNexus&limit=6",
                        host = host
                    )
                }
            }

            val archiveDeferred = async {
                fetchArchiveAudioTracks(cleaned, maxDocs = 5)
            }
            val radioByNameDeferred = async {
                fetchLiveRadioStations(queryOrTag = cleaned, byTag = false, limit = 4)
            }
            val smartRadioTag = MusicCatalogRepository.inferSmartRadioTag(cleaned)
            val radioBySmartTagDeferred = async {
                fetchLiveRadioStations(queryOrTag = smartRadioTag, byTag = true, limit = 4)
            }

            val saavnHits = (saavnPrimaryDeferred.await() + saavnSimplifiedDeferred.await()).distinctBy { it.id }
            var ytHits = ytPrimaryDeferred.await()
            if (ytHits.isEmpty() && simplified.isNotBlank() && !simplified.equals(cleaned, ignoreCase = true)) {
                ytHits = searchYoutubeAudioTracksConcurrently(simplified, limit = 10)
            }
            val primaryAudius = audiusPrimaryDeferred.await()
            val extraAudius = if (saavnHits.size + ytHits.size + primaryAudius.size < 8) {
                audiusExpandedDeferred.awaitAll().flatten()
            } else {
                emptyList()
            }
            val allAudius = (primaryAudius + extraAudius).distinctBy { it.id }
            val archiveHits = archiveDeferred.await()
            val itunesHits = itunesIndiaDeferred.await().let { hits ->
                if (hits.isNotEmpty() || simplified.isBlank()) hits
                else searchItunesSongs(simplified, country = "IN", limit = 15)
            }

            // Full-stream sources take top priority; iTunes tracks fill gaps cleanly so searches rarely miss
            val fullSongs = interleaveSearchResults(
                query = cleaned,
                saavnSongs = saavnHits,
                ytSongs = ytHits,
                audiusSongs = allAudius,
                archiveSongs = archiveHits
            )

            val existingTitles = fullSongs.map { "${it.title.lowercase()}|${it.artist.lowercase()}" }.toSet()
            val extraItunes = itunesHits.filter {
                "${it.title.lowercase()}|${it.artist.lowercase()}" !in existingTitles
            }

            val namedStations = radioByNameDeferred.await()
            val tagStations = radioBySmartTagDeferred.await()
            val radios = (namedStations + tagStations).distinctBy { it.id }.take(4)

            (fullSongs + extraItunes + radios).distinctBy { it.id }
        }

        if (combined.isNotEmpty()) {
            MusicOnlineSearchState.Results(query = query.trim(), tracks = combined)
        } else {
            MusicOnlineSearchState.Empty(
                query = query.trim(),
                message = "No exact match for \"${query.trim()}\". Try song or singer name."
            )
        }
    }

    internal fun simplifyMusicSearchQuery(cleaned: String): String {
        val noise = setOf(
            "song", "songs", "gana", "gaana", "full", "mp3", "audio", "video",
            "official", "new", "latest", "hd", "ka", "ke", "ki", "wala", "wali", "remix"
        )
        val core = cleaned
            .split(" ")
            .filter { token -> token.isNotBlank() && token.lowercase() !in noise }
            .joinToString(" ")
            .trim()
        return if (core.length >= 2) core else cleaned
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

    private suspend fun searchSaavnSongsConcurrently(query: String, limit: Int = 20): List<MusicTrack> = coroutineScope {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return@coroutineScope emptyList()

        val deferred = SAAVN_HOSTS.map { host ->
            async {
                val urls = listOf(
                    "$host/api/search/songs?query=$encoded&limit=$limit",
                    "$host/search/songs?query=$encoded&limit=$limit"
                )
                for (url in urls) {
                    try {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "WebNexusMusic/1.0")
                            .build()
                        val parsed = client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) return@use emptyList()
                            val body = resp.body?.string().orEmpty()
                            if (body.isBlank()) return@use emptyList()
                            parseSaavnSongsJson(body)
                        }
                        if (parsed.isNotEmpty()) return@async parsed
                    } catch (_: Exception) {
                    }
                }
                emptyList()
            }
        }
        deferred.awaitAll().firstOrNull { it.isNotEmpty() } ?: emptyList()
    }

    private fun searchItunesSongs(query: String, country: String = "IN", limit: Int = 15): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()
        return try {
            val req = Request.Builder()
                .url("https://itunes.apple.com/search?term=$encoded&country=$country&media=music&entity=song&limit=$limit")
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

    private fun searchSaavnSongs(query: String, limit: Int = 20): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()

        for (host in SAAVN_HOSTS) {
            val urls = listOf(
                "$host/api/search/songs?query=$encoded&limit=$limit",
                "$host/search/songs?query=$encoded&limit=$limit"
            )
            for (url in urls) {
                try {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "WebNexusMusic/1.0")
                        .build()
                    val parsed = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        parseSaavnSongsJson(body)
                    }
                    if (parsed.isNotEmpty()) return parsed
                } catch (_: Exception) {
                    // Try next endpoint / mirror
                }
            }
        }
        return emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseSaavnSongsJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val dataObj = root["data"] as? Map<String, Any?>
            val results = (dataObj?.get("results") as? List<Any?>)
                ?: (root["results"] as? List<Any?>)
                ?: return emptyList()
            val seenIds = mutableSetOf<String>()

            results.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val rawId = obj["id"]?.toString()?.trim().orEmpty()
                val rawTitle = ((obj["name"] as? String) ?: (obj["title"] as? String)).orEmpty()
                val title = decodeHtmlEntities(rawTitle).trim()
                if (rawId.isBlank() || title.isBlank()) return@mapNotNull null

                val id = "saavn_$rawId"
                if (!seenIds.add(id)) return@mapNotNull null

                val downloadChoice = pickBestSaavnStream(obj["downloadUrl"] as? List<Any?>)
                    ?: return@mapNotNull null

                val albumObj = obj["album"] as? Map<String, Any?>
                val album = decodeHtmlEntities(
                    ((albumObj?.get("name") as? String) ?: (obj["album"] as? String)).orEmpty()
                ).trim().ifBlank { "Single Release" }

                val artist = extractSaavnArtists(obj)
                val language = (obj["language"] as? String)?.trim()?.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }.orEmpty().ifBlank { "Indian Music" }

                val durationSec = (obj["duration"]?.toString()?.toLongOrNull() ?: 210L).coerceAtLeast(15L)
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val artworkUrl = pickBestSaavnArtwork(obj["image"] as? List<Any?>)
                val year = (obj["year"]?.toString())?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "2026"

                val mood = inferMoodFromGenre("$language $album", title, artist)
                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    mood = mood,
                    language = language,
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = 104,
                    artworkUrl = artworkUrl,
                    previewAudioUrl = downloadChoice.first,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "Full • ${downloadChoice.second}",
                    releaseYear = year
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun extractSaavnArtists(obj: Map<String, Any?>): String {
        val artistsMap = obj["artists"] as? Map<String, Any?>
        val primaryList = artistsMap?.get("primary") as? List<Any?>
        val primaryNames = primaryList.orEmpty().mapNotNull { item ->
            val map = item as? Map<String, Any?>
            decodeHtmlEntities((map?.get("name") as? String).orEmpty()).trim().takeIf { it.isNotBlank() }
        }.distinct()
        if (primaryNames.isNotEmpty()) return primaryNames.take(3).joinToString(", ")

        val flat = decodeHtmlEntities((obj["primaryArtists"] as? String).orEmpty()).trim()
        if (flat.isNotBlank()) return flat

        val moreInfo = obj["more_info"] as? Map<String, Any?>
        val music = decodeHtmlEntities((moreInfo?.get("music") as? String).orEmpty()).trim()
        return music.ifBlank { "Featured Artist" }
    }

    @Suppress("UNCHECKED_CAST")
    private fun pickBestSaavnArtwork(images: List<Any?>?): String? {
        if (images.isNullOrEmpty()) return null
        val mapped = images.mapNotNull { entry ->
            val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
            val quality = (obj["quality"] as? String)?.trim().orEmpty()
            val url = ((obj["url"] as? String) ?: (obj["link"] as? String))?.trim()
                ?.replace("http://", "https://")
                ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                ?: return@mapNotNull null
            quality to url
        }
        return mapped.firstOrNull { "500" in it.first }?.second
            ?: mapped.firstOrNull { "150" in it.first }?.second
            ?: mapped.lastOrNull()?.second
    }

    @Suppress("UNCHECKED_CAST")
    private fun pickBestSaavnStream(downloads: List<Any?>?): Pair<String, String>? {
        if (downloads.isNullOrEmpty()) return null
        val mapped = downloads.mapNotNull { entry ->
            val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
            val quality = (obj["quality"] as? String)?.trim().orEmpty().ifBlank { "HD" }
            val url = ((obj["url"] as? String) ?: (obj["link"] as? String))?.trim()
                ?.replace("http://", "https://")
                ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                ?: return@mapNotNull null
            quality to url
        }
        val preferredOrder = listOf("320kbps", "160kbps", "96kbps", "48kbps")
        preferredOrder.forEach { target ->
            mapped.firstOrNull { it.first.equals(target, ignoreCase = true) }?.let {
                return it.second to target
            }
        }
        return mapped.lastOrNull()?.let { it.second to it.first }
    }

    private suspend fun searchYoutubeAudioTracksConcurrently(query: String, limit: Int = 12): List<MusicTrack> = coroutineScope {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return@coroutineScope emptyList()

        val pipedDeferred = PIPED_HOSTS.map { host ->
            async {
                val urls = listOf(
                    "$host/search?q=$encoded&filter=music_songs",
                    "$host/search?q=$encoded&filter=videos"
                )
                for (url in urls) {
                    try {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "WebNexusMusic/1.0")
                            .build()
                        val parsed = client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) return@use emptyList()
                            val body = resp.body?.string().orEmpty()
                            if (body.isBlank()) return@use emptyList()
                            parsePipedSearchJson(body).take(limit)
                        }
                        if (parsed.isNotEmpty()) return@async parsed
                    } catch (_: Exception) {
                    }
                }
                emptyList()
            }
        }

        val invDeferred = INVIDIOUS_HOSTS.map { host ->
            async {
                try {
                    val req = Request.Builder()
                        .url("$host/api/v1/search?q=$encoded&type=video")
                        .header("User-Agent", "WebNexusMusic/1.0")
                        .build()
                    client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        parseInvidiousSearchJson(body).take(limit)
                    }
                } catch (_: Exception) {
                    emptyList()
                }
            }
        }

        val allLists = (pipedDeferred + invDeferred).awaitAll()
        allLists.firstOrNull { it.isNotEmpty() } ?: emptyList()
    }

    private fun searchYoutubeAudioTracks(query: String, limit: Int = 12): List<MusicTrack> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        if (encoded.isBlank()) return emptyList()

        for (host in PIPED_HOSTS) {
            val urls = listOf(
                "$host/search?q=$encoded&filter=music_songs",
                "$host/search?q=$encoded&filter=videos"
            )
            for (url in urls) {
                try {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "WebNexusMusic/1.0")
                        .build()
                    val parsed = client.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use emptyList()
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) return@use emptyList()
                        parsePipedSearchJson(body).take(limit)
                    }
                    if (parsed.isNotEmpty()) return parsed
                } catch (_: Exception) {
                    // Try next Piped filter / mirror
                }
            }
        }

        for (host in INVIDIOUS_HOSTS) {
            try {
                val req = Request.Builder()
                    .url("$host/api/v1/search?q=$encoded&type=video")
                    .header("User-Agent", "WebNexusMusic/1.0")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use emptyList()
                    parseInvidiousSearchJson(body).take(limit)
                }
                if (parsed.isNotEmpty()) return parsed
            } catch (_: Exception) {
                // Try next Invidious mirror
            }
        }
        return emptyList()
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parsePipedSearchJson(rawJson: String): List<MusicTrack> {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return emptyList()
            val items = root["items"] as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val rawUrl = (obj["url"] as? String)?.trim().orEmpty()
                val videoId = extractYoutubeVideoId(rawUrl) ?: return@mapNotNull null
                val title = decodeHtmlEntities((obj["title"] as? String).orEmpty()).trim()
                if (title.isBlank() || !seen.add(videoId)) return@mapNotNull null

                val durationSec = (obj["duration"] as? Number)?.toLong() ?: 0L
                if (durationSec !in 45L..900L) return@mapNotNull null

                val artist = decodeHtmlEntities((obj["uploaderName"] as? String).orEmpty())
                    .trim()
                    .ifBlank { "YouTube Music Audio" }
                val artworkUrl = ((obj["thumbnail"] as? String)?.trim())
                    ?.replace("http://", "https://")
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                    ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val mood = inferMoodFromGenre("yt music", title, artist)

                MusicTrack(
                    id = "webyt_$videoId",
                    title = title,
                    artist = artist,
                    album = "YT Music Full Audio",
                    mood = mood,
                    language = "Full Audio",
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = 104,
                    artworkUrl = artworkUrl,
                    previewAudioUrl = "$WEBYT_SCHEME$videoId",
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "YT Audio • Full",
                    releaseYear = "2026"
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseInvidiousSearchJson(rawJson: String): List<MusicTrack> {
        return try {
            val items = SimpleJson.parse(rawJson) as? List<Any?> ?: return emptyList()
            val seen = mutableSetOf<String>()

            items.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val videoId = (obj["videoId"] as? String)?.trim().orEmpty()
                val title = decodeHtmlEntities((obj["title"] as? String).orEmpty()).trim()
                if (videoId.isBlank() || title.isBlank() || !seen.add(videoId)) return@mapNotNull null

                val durationSec = (obj["lengthSeconds"] as? Number)?.toLong() ?: 0L
                if (durationSec !in 45L..900L) return@mapNotNull null

                val artist = decodeHtmlEntities((obj["author"] as? String).orEmpty())
                    .trim()
                    .ifBlank { "YouTube Music Audio" }

                val thumbs = obj["videoThumbnails"] as? List<Any?>
                val thumbUrl = thumbs.orEmpty().mapNotNull { t ->
                    val tm = t as? Map<String, Any?> ?: return@mapNotNull null
                    val q = (tm["quality"] as? String)?.trim().orEmpty()
                    val raw = (tm["url"] as? String)?.trim().orEmpty()
                    val normalized = when {
                        raw.startsWith("//") -> "https:$raw"
                        raw.startsWith("http://", ignoreCase = true) -> raw.replace("http://", "https://")
                        else -> raw
                    }.takeIf { it.startsWith("https://", ignoreCase = true) } ?: return@mapNotNull null
                    q to normalized
                }.let { list ->
                    list.firstOrNull { it.first == "high" || it.first == "sddefault" }?.second
                        ?: list.firstOrNull { it.first == "medium" || it.first == "hqdefault" }?.second
                        ?: list.firstOrNull()?.second
                } ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

                val durationLabel = "%d:%02d".format(durationSec / 60L, durationSec % 60L)
                val mood = inferMoodFromGenre("yt music", title, artist)

                MusicTrack(
                    id = "webyt_$videoId",
                    title = title,
                    artist = artist,
                    album = "YT Music Full Audio",
                    mood = mood,
                    language = "Full Audio",
                    durationLabel = durationLabel,
                    durationMillis = durationSec * 1000L,
                    bpm = 104,
                    artworkUrl = thumbUrl,
                    previewAudioUrl = "$WEBYT_SCHEME$videoId",
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentForMood(mood),
                    isOnlineLive = true,
                    isFullStream = true,
                    sourceBadge = "YT Audio • Full",
                    releaseYear = "2026"
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal fun extractYoutubeVideoId(rawUrl: String): String? {
        if (rawUrl.isBlank()) return null
        val vMatch = Regex("[?&]v=([A-Za-z0-9_-]{6,20})").find(rawUrl)?.groupValues?.getOrNull(1)
        if (!vMatch.isNullOrBlank()) return vMatch
        val shortMatch = Regex("youtu\\.be/([A-Za-z0-9_-]{6,20})").find(rawUrl)?.groupValues?.getOrNull(1)
        if (!shortMatch.isNullOrBlank()) return shortMatch
        return if (rawUrl.matches(Regex("^[A-Za-z0-9_-]{11}$"))) rawUrl else null
    }

    /**
     * Resolves a `webyt://{videoId}` URI synchronously on the calling background/IO thread
     * via Piped `/streams/{id}` and Invidious `/api/v1/videos/{id}` mirrors.
     * Used by both `resolveFinalStreamUrl` and [com.example.service.MusicPlaybackService].
     */
    fun resolveWebYtStreamUrlBlocking(videoId: String): String? {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return null

        val now = System.currentTimeMillis()
        resolvedYtStreamCache[cleanId]?.let { (cachedUrl, ts) ->
            if (now - ts < YT_CACHE_TTL_MS) return cachedUrl
        }

        for (host in PIPED_HOSTS) {
            try {
                val req = Request.Builder()
                    .url("$host/streams/$cleanId")
                    .header("User-Agent", "WebNexusMusic/1.0")
                    .build()
                val streamUrl = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parsePipedAudioStreamsJson(body)
                }
                if (!streamUrl.isNullOrBlank()) {
                    resolvedYtStreamCache[cleanId] = streamUrl to now
                    return streamUrl
                }
            } catch (_: Exception) {
                // Try next Piped host
            }
        }

        for (host in INVIDIOUS_HOSTS) {
            try {
                val req = Request.Builder()
                    .url("$host/api/v1/videos/$cleanId")
                    .header("User-Agent", "WebNexusMusic/1.0")
                    .build()
                val streamUrl = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parseInvidiousAudioStreamsJson(body)
                }
                if (!streamUrl.isNullOrBlank()) {
                    resolvedYtStreamCache[cleanId] = streamUrl to now
                    return streamUrl
                }
            } catch (_: Exception) {
                // Try next Invidious host
            }
        }

        return null
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parsePipedAudioStreamsJson(rawJson: String): String? {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return null
            val streams = root["audioStreams"] as? List<Any?> ?: return null
            val candidates = streams.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val url = (obj["url"] as? String)?.trim()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
                    ?: return@mapNotNull null
                val mime = (obj["mimeType"] as? String).orEmpty().lowercase()
                val bitrate = (obj["bitrate"] as? Number)?.toInt() ?: 0
                val isMp4 = "mp4" in mime || "m4a" in mime || "aac" in mime
                Triple(url, bitrate, isMp4)
            }
            candidates.sortedWith(
                compareByDescending<Triple<String, Int, Boolean>> { it.third }
                    .thenByDescending { it.second }
            ).firstOrNull()?.first
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseInvidiousAudioStreamsJson(rawJson: String): String? {
        return try {
            val root = SimpleJson.parse(rawJson) as? Map<String, Any?> ?: return null
            val formats = root["adaptiveFormats"] as? List<Any?> ?: return null
            val candidates = formats.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val type = (obj["type"] as? String).orEmpty().lowercase()
                if (!type.startsWith("audio/")) return@mapNotNull null
                val url = (obj["url"] as? String)?.trim()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
                    ?: return@mapNotNull null
                val bitrate = (obj["bitrate"]?.toString()?.toIntOrNull()) ?: 0
                val isMp4 = "mp4" in type || "m4a" in type
                Triple(url, bitrate, isMp4)
            }
            candidates.sortedWith(
                compareByDescending<Triple<String, Int, Boolean>> { it.third }
                    .thenByDescending { it.second }
            ).firstOrNull()?.first
        } catch (_: Exception) {
            null
        }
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

    private fun interleaveAllSources(
        saavnSongs: List<MusicTrack>,
        ytSongs: List<MusicTrack>,
        audiusSongs: List<MusicTrack>,
        archiveSongs: List<MusicTrack>
    ): List<MusicTrack> {
        val merged = mutableListOf<MusicTrack>()
        val maxLen = maxOf(saavnSongs.size, ytSongs.size, audiusSongs.size, archiveSongs.size)
        for (i in 0 until maxLen) {
            if (i < saavnSongs.size) merged += saavnSongs[i]
            if (i < ytSongs.size) merged += ytSongs[i]
            if (i < audiusSongs.size) merged += audiusSongs[i]
            if (i < archiveSongs.size) merged += archiveSongs[i]
        }
        return merged.distinctBy { it.id }
    }

    private fun interleaveSearchResults(
        query: String,
        saavnSongs: List<MusicTrack>,
        ytSongs: List<MusicTrack>,
        audiusSongs: List<MusicTrack>,
        archiveSongs: List<MusicTrack>
    ): List<MusicTrack> {
        val qLower = query.lowercase()
        val tokens = qLower.split(" ").filter { it.length >= 2 }

        fun relevanceScore(track: MusicTrack): Int {
            val hay = "${track.title} ${track.artist} ${track.album}".lowercase()
            var score = 0
            if (track.title.lowercase() == qLower) score += 120
            else if (qLower in hay) score += 70
            tokens.forEach { t ->
                if (t in track.title.lowercase()) score += 25
                else if (t in track.artist.lowercase()) score += 18
                else if (t in hay) score += 8
            }
            if (track.id.startsWith("saavn_")) score += 15
            else if (track.id.startsWith("webyt_")) score += 10
            return score
        }

        val rankedSaavn = saavnSongs.sortedByDescending(::relevanceScore)
        val rankedYt = ytSongs.sortedByDescending(::relevanceScore)
        val rankedAudius = audiusSongs.sortedByDescending(::relevanceScore)
        val rankedArchive = archiveSongs.sortedByDescending(::relevanceScore)

        return interleaveAllSources(
            saavnSongs = rankedSaavn,
            ytSongs = rankedYt,
            audiusSongs = rankedAudius,
            archiveSongs = rankedArchive
        )
    }

    suspend fun findFirstPlayableFullStream(title: String, artist: String): String? = withContext(Dispatchers.IO) {
        val cleaned = cleanMusicQuery("$title $artist")
        if (cleaned.length < 2) return@withContext null

        val saavnHit = searchSaavnSongsConcurrently(cleaned, limit = 4)
            .firstOrNull { !it.previewAudioUrl.isNullOrBlank() }?.previewAudioUrl
        if (!saavnHit.isNullOrBlank()) return@withContext saavnHit

        val ytHit = searchYoutubeAudioTracksConcurrently(cleaned, limit = 3)
            .firstOrNull { !it.previewAudioUrl.isNullOrBlank() }?.previewAudioUrl
        if (!ytHit.isNullOrBlank()) {
            val resolvedYt = resolveFinalStreamUrl(ytHit, false)
            if (resolvedYt.startsWith("https://") || resolvedYt.startsWith("http://")) {
                return@withContext resolvedYt
            }
        }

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
     * Resolves `webyt://` YouTube audio streams via Piped/Invidious OR 302 CDN redirects on
     * Saavn / Audius / Archive streaming URLs before handing the direct HTTPS CDN URL to ExoPlayer.
     */
    suspend fun resolveFinalStreamUrl(rawUrl: String, isLiveRadio: Boolean = false): String = withContext(Dispatchers.IO) {
        if (isLiveRadio) return@withContext rawUrl

        if (rawUrl.startsWith(WEBYT_SCHEME)) {
            val videoId = rawUrl.removePrefix(WEBYT_SCHEME)
            return@withContext resolveWebYtStreamUrlBlocking(videoId) ?: rawUrl
        }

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

    private fun decodeHtmlEntities(raw: String): String {
        if ('&' !in raw) return raw
        return raw
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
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
        MusicMood.META_REELS -> 0xFFFF5C7A
        MusicMood.BHOJPURI -> 0xFFFF9F43
        MusicMood.WEDDING_SHAADI -> 0xFFFFC857
        MusicMood.ROMANTIC_LOVE -> 0xFFFF5C7A
        MusicMood.PARTY_DJ -> 0xFF00E5FF
        MusicMood.SAD_HEARTBREAK -> 0xFF9D6BFF
        MusicMood.SOUTH -> 0xFF22E58A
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
            "shaadi" in combined || "wedding" in combined || "vivah" in combined ||
                "mehndi" in combined || "haldi" in combined || "sangeet" in combined || "baraat" in combined ->
                MusicMood.WEDDING_SHAADI
            "bhojpuri" in combined || "pawan singh" in combined || "khesari" in combined ||
                "shilpi raj" in combined || "neelkamal" in combined || "ritesh pandey" in combined ->
                MusicMood.BHOJPURI
            "tamil" in combined || "telugu" in combined || "kannada" in combined || "malayalam" in combined ||
                "anirudh" in combined || "pushpa" in combined || "devara" in combined || "thaman" in combined ||
                "sid sriram" in combined || "devi sri prasad" in combined ->
                MusicMood.SOUTH
            "reel" in combined || "instagram" in combined || "meta" in combined || "viral" in combined ->
                MusicMood.META_REELS
            "punjabi" in combined || "bhangra" in combined || "diljit" in combined || "moose" in combined || "aujla" in combined ->
                MusicMood.PUNJABI
            "sufi" in combined || "devotional" in combined || "bhajan" in combined || "qawwali" in combined ->
                MusicMood.SUFI_BHAKTI
            "lofi" in combined || "lo-fi" in combined || "chill" in combined || "ambient" in combined ->
                MusicMood.LOFI_CHILL
            "sad" in combined || "bewafa" in combined || "dard" in combined || "heartbreak" in combined ->
                MusicMood.SAD_HEARTBREAK
            "party" in combined || "dj" in combined || "club" in combined || "honey singh" in combined ->
                MusicMood.PARTY_DJ
            "romantic" in combined || "ishq" in combined || "love" in combined ->
                MusicMood.ROMANTIC_LOVE
            "hip-hop" in combined || "rap" in combined || "workout" in combined || "phonk" in combined ->
                MusicMood.WORKOUT_PHONK
            "bollywood" in combined || "hindi" in combined || "indian" in combined || "soundtrack" in combined ->
                MusicMood.BOLLYWOOD
            else -> MusicMood.ENGLISH_POP
        }
    }
}
