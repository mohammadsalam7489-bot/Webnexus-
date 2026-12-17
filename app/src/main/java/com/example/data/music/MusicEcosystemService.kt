package com.example.data.music

import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.MusicOnlineSearchState
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Pure JVM-testable parser for iTunes Podcast Search JSON & RSS XML audio enclosures.
 */
object PodcastRssParser {

    fun parseItunesPodcastJson(rawJson: String): List<PodcastShow> {
        val root = try {
            SimpleJson.parse(rawJson) as? Map<*, *>
        } catch (_: Exception) {
            null
        } ?: return emptyList()

        val results = root["results"] as? List<*> ?: return emptyList()
        return results.mapNotNull { entry ->
            val obj = entry as? Map<*, *> ?: return@mapNotNull null
            val id = (obj["collectionId"] as? Number)?.toLong()?.toString() ?: return@mapNotNull null
            val title = (obj["collectionName"] as? String)?.trim().orEmpty()
            val feedUrl = (obj["feedUrl"] as? String)?.trim()?.takeIf { it.startsWith("http") }
                ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            val author = (obj["artistName"] as? String)?.trim().orEmpty().ifBlank { "Podcast Creator" }
            val genre = (obj["primaryGenreName"] as? String)?.trim().orEmpty().ifBlank { "Show" }
            val art = (obj["artworkUrl600"] as? String)?.takeIf { it.startsWith("http") }
                ?: (obj["artworkUrl100"] as? String)?.takeIf { it.startsWith("http") }
            PodcastShow(
                showId = "pod_$id",
                title = title,
                author = author,
                category = genre,
                artworkUrl = art,
                feedUrl = feedUrl
            )
        }
    }

    fun parseRssEpisodesXml(
        rssXml: String,
        show: PodcastShow,
        limit: Int = 12
    ): List<MusicTrack> {
        if (rssXml.isBlank()) return emptyList()
        val itemRegex = Regex("<item\\b[^>]*>(.*?)</item>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val titleRegex = Regex("<title>(.*?)</title>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val enclosureRegex = Regex("<enclosure\\b[^>]*url\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>", RegexOption.IGNORE_CASE)
        val durationRegex = Regex("<itunes:duration>(.*?)</itunes:duration>", RegexOption.IGNORE_CASE)

        val tracks = mutableListOf<MusicTrack>()
        for ((index, match) in itemRegex.findAll(rssXml).take(limit * 2).withIndex()) {
            val block = match.groupValues[1]
            val audioUrl = enclosureRegex.find(block)?.groupValues?.getOrNull(1)?.trim()
                ?.takeIf { it.startsWith("http") } ?: continue
            val rawTitle = titleRegex.find(block)?.groupValues?.getOrNull(1).orEmpty()
                .replace("<![CDATA[", "")
                .replace("]]>", "")
                .replace(Regex("<[^>]+>"), "")
                .trim()
                .ifBlank { "${show.title} • Episode ${index + 1}" }
            val durStr = durationRegex.find(block)?.groupValues?.getOrNull(1).orEmpty().trim()
            val formattedDur = formatPodcastDuration(durStr)

            tracks += MusicTrack(
                id = "${show.showId}_ep_$index",
                title = rawTitle,
                artist = show.author,
                album = show.title,
                mood = MusicMood.ALL,
                language = show.category,
                durationLabel = formattedDur,
                durationMillis = parseDurationMillis(durStr),
                bpm = 92,
                artworkUrl = show.artworkUrl,
                previewAudioUrl = audioUrl,
                externalListenUrl = show.feedUrl ?: "",
                accentHex = 0xFF2CE6FFL,
                isOnlineLive = true,
                isFullStream = true,
                sourceBadge = "Podcast • Episode",
                isLiveRadio = false
            )
            if (tracks.size >= limit) break
        }
        return tracks
    }

    private fun formatPodcastDuration(raw: String): String {
        if (raw.isBlank()) return "Episode"
        if (raw.contains(':')) return raw.take(10)
        val totalSec = raw.toLongOrNull() ?: return "Episode"
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return if (mins >= 60) {
            "%dh %dm".format(mins / 60L, mins % 60L)
        } else {
            "%d:%02d".format(mins, secs)
        }
    }

    private fun parseDurationMillis(raw: String): Long {
        if (raw.isBlank()) return 900_000L
        val plainSec = raw.toLongOrNull()
        if (plainSec != null) return (plainSec * 1000L).coerceAtLeast(60_000L)
        val parts = raw.split(":").mapNotNull { it.trim().toLongOrNull() }
        val seconds = when (parts.size) {
            3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
            2 -> parts[0] * 60L + parts[1]
            else -> 900L
        }
        return (seconds * 1000L).coerceAtLeast(60_000L)
    }
}

/**
 * Provides Artist Pages (bio feel, Top Tracks, Albums, Related Artists),
 * Full Album Tracklists, and real streamable Podcasts & Shows via open RSS/iTunes APIs.
 */
object MusicEcosystemService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .callTimeout(9, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun loadArtistProfile(artistName: String): ArtistProfileBundle = withContext(Dispatchers.IO) {
        val primaryName = MusicTasteLogic.primaryArtistName(artistName).ifBlank { artistName.trim() }
        val searchState = MusicOnlineSearchService.searchOnlineSongs(primaryName)
        val allTracks = (searchState as? MusicOnlineSearchState.Results)?.tracks.orEmpty()
        val artistFocused = allTracks.filter {
            it.artist.contains(primaryName, ignoreCase = true)
        }.ifEmpty { allTracks }

        val albums = artistFocused
            .groupBy { it.album.trim().ifBlank { "Singles" } }
            .entries
            .take(8)
            .mapIndexed { idx, (albumTitle, tracks) ->
                ArtistAlbumSummary(
                    id = "alb_${primaryName.lowercase().replace(" ", "_")}_$idx",
                    title = albumTitle,
                    artist = primaryName,
                    year = tracks.firstOrNull()?.releaseYear ?: "2026",
                    artworkUrl = tracks.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl,
                    tracks = tracks
                )
            }

        val featuredCollaborators = artistFocused
            .flatMap { it.artist.split(",", "&") }
            .map { it.trim() }
            .filter { it.length >= 3 && !it.equals(primaryName, ignoreCase = true) }
            .distinct()
            .take(6)

        val topLanguage = artistFocused.firstOrNull()?.language?.takeIf { it.isNotBlank() } ?: "Indian & Global"
        ArtistProfileBundle(
            artistName = primaryName,
            bioTagline = "$topLanguage artist • ${artistFocused.size} playable tracks & ${albums.size} albums ready in Naxora",
            topTracks = artistFocused.take(15),
            albums = albums,
            relatedArtists = featuredCollaborators
        )
    }

    suspend fun loadAlbumBundle(albumTitle: String, artistHint: String): ArtistAlbumSummary = withContext(Dispatchers.IO) {
        val query = "$albumTitle $artistHint".trim()
        val res = MusicOnlineSearchService.searchOnlineSongs(query)
        val tracks = (res as? MusicOnlineSearchState.Results)?.tracks.orEmpty()
        val filtered = tracks.filter {
            it.album.equals(albumTitle, ignoreCase = true) ||
                it.album.contains(albumTitle, ignoreCase = true)
        }.ifEmpty { tracks.take(10) }

        ArtistAlbumSummary(
            id = "alb_${albumTitle.hashCode()}",
            title = albumTitle,
            artist = artistHint,
            year = filtered.firstOrNull()?.releaseYear ?: "2026",
            artworkUrl = filtered.firstOrNull { !it.artworkUrl.isNullOrBlank() }?.artworkUrl,
            tracks = filtered
        )
    }

    suspend fun searchPodcastShows(query: String = "hindi comedy tech motivation"): List<PodcastShow> =
        withContext(Dispatchers.IO) {
            val cleanQuery = query.trim().ifBlank { "indian podcast shows" }
            val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
            val urls = listOf(
                "https://itunes.apple.com/search?term=$encoded&country=IN&media=podcast&limit=16",
                "https://itunes.apple.com/search?term=$encoded&media=podcast&limit=16"
            )
            coroutineScope {
                for (url in urls) {
                    try {
                        val req = Request.Builder()
                            .url(url)
                            .header("User-Agent", "NaxoraMusic/1.0")
                            .build()
                        val list = client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) emptyList()
                            else PodcastRssParser.parseItunesPodcastJson(resp.body?.string().orEmpty())
                        }
                        if (list.isNotEmpty()) return@coroutineScope list
                    } catch (_: Exception) {
                    }
                }
                emptyList()
            }
        }

    suspend fun fetchPodcastEpisodes(show: PodcastShow): List<MusicTrack> = withContext(Dispatchers.IO) {
        val feedUrl = show.feedUrl ?: return@withContext emptyList()
        try {
            val req = Request.Builder()
                .url(feedUrl)
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                val xml = resp.body?.string().orEmpty()
                PodcastRssParser.parseRssEpisodesXml(xml, show, limit = 15)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun loadFeaturedShowsByCategory(categoryQuery: String): List<PodcastShow> = coroutineScope {
        val firstPass = async { searchPodcastShows(categoryQuery) }.await()
        if (firstPass.isNotEmpty()) firstPass else searchPodcastShows("storytelling music podcast")
    }
}
