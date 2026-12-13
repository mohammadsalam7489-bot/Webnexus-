package com.example.data.network

import android.net.Uri
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.model.StreamEpisodeItem
import com.example.model.StreamQualityVariant
import com.example.model.StreamSubtitleTrack
import com.example.util.SafeCinemaFilter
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

sealed interface OnlineMovieSearchState {
    data object Idle : OnlineMovieSearchState
    data class Loading(val query: String) : OnlineMovieSearchState
    data class Results(
        val query: String,
        val items: List<OnlineMovieSearchResult>
    ) : OnlineMovieSearchState
    data class Empty(val query: String, val message: String) : OnlineMovieSearchState
}

sealed interface StreamResolveResult {
    data class Ready(val launchData: CinemaPlayerLaunchData) : StreamResolveResult
    data class Unavailable(val message: String, val fallbackUrl: String) : StreamResolveResult
}

internal data class ArchiveMovieDoc(
    val identifier: String,
    val title: String,
    val creator: String,
    val year: String,
    val description: String,
    val downloads: Int
)

internal data class ArchiveVideoFilePick(
    val downloadUrl: String,
    val sizeLabel: String?,
    val durationLabel: String?,
    val formatLabel: String
)

internal data class ArchiveItemStreamsBundle(
    val episodes: List<StreamEpisodeItem>,
    val subtitles: List<StreamSubtitleTrack>
)

/**
 * Live legal Open-Cinema & Public Domain Movie Search + Stream Resolver powered by
 * Internet Archive (archive.org) + official free ad-supported movie platform URL builders.
 * Zero pirated hosts or copyright-infringing scrapers.
 */
object OnlineMovieSearchService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(14, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun buildArchiveMoviesSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "hindi classic movie" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://archive.org/search?query=$encoded&and%5B%5D=mediatype%3A%22movies%22"
    }

    fun buildYoutubeOfficialFreeMovieUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "classic hindi" }
        val encoded = URLEncoder.encode("$clean full movie official", "UTF-8")
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun buildPlexFreeSearchUrl(query: String): String {
        val clean = cleanMovieQuery(query).ifBlank { "classic movies" }
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "https://watch.plex.tv/search?q=$encoded"
    }

    suspend fun searchLegalMoviesOnline(query: String): OnlineMovieSearchState = withContext(Dispatchers.IO) {
        val cleaned = cleanMovieQuery(query)
        if (cleaned.length < 2) {
            return@withContext OnlineMovieSearchState.Idle
        }

        try {
            val safeTerm = cleaned.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()
            if (safeTerm.length < 2) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "Please enter a clearer movie name (e.g., Charade, Mayabazar, Awaara, Sherlock Holmes)."
                )
            }

            val lucene = "(title:($safeTerm) OR creator:($safeTerm) OR subject:($safeTerm) OR description:($safeTerm)) AND mediatype:(movies)"
            val encodedLucene = URLEncoder.encode(lucene, "UTF-8")
            val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedLucene" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year" +
                "&fl%5B%5D=description&fl%5B%5D=downloads&sort%5B%5D=downloads+desc" +
                "&rows=10&output=json"

            val rawDocs = fetchArchiveMovieDocs(searchUrl)
            // Filter out unsafe metadata or irrelevant title matches
            val docs = rawDocs.filter { doc ->
                SafeCinemaFilter.isFamilySafeMetadata(
                    title = doc.title,
                    description = doc.description,
                    subjects = doc.creator,
                    identifier = doc.identifier
                ) && SafeCinemaFilter.isRelevantTitleMatch(cleaned, doc.title)
            }

            if (docs.isEmpty()) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "Internet Archive par \"$cleaned\" ke verified full-length aur family-safe results nahi mile. Neeche YouTube Official Free ya Archive web search try karein."
                )
            }

            val posterLookup = MoviePosterLookupService()
            val enriched = coroutineScope {
                docs.take(10).map { doc ->
                    async {
                        val filePick = fetchBestVideoFileForDoc(doc.identifier)
                        if (filePick == null) return@async null

                        // Ensure it's a full-length movie, not a short clip or trailer
                        val isFull = SafeCinemaFilter.isFullLengthMovie(0L, 0L, "${doc.title} ${filePick.formatLabel}")
                        if (!isFull && doc.downloads < 100) return@async null

                        // Resolve high-res clean poster via IMDb / DuckDuckGo / Itunes
                        val dummyEntry = PremiumMovieEntry(
                            id = doc.identifier,
                            title = doc.title,
                            category = PremiumMediaCategory.BOLLYWOOD,
                            releaseYear = doc.year,
                            releaseBadge = "",
                            genre = "",
                            languages = emptyList(),
                            durationOrSeasons = "",
                            qualityOptions = emptyList(),
                            posterResId = 0,
                            features = emptyList(),
                            directRedirectUrl = ""
                        )
                        val resolvedPoster = try {
                            posterLookup.resolveMissingPosters(listOf(dummyEntry), emptyMap(), true)[doc.identifier]
                        } catch (_: Exception) {
                            null
                        }

                        val finalPoster = if (!resolvedPoster.isNullOrBlank() && SafeCinemaFilter.isFamilySafeImageUrl(resolvedPoster)) {
                            resolvedPoster
                        } else {
                            "https://archive.org/services/img/${doc.identifier}"
                        }

                        OnlineMovieSearchResult(
                            id = doc.identifier,
                            title = doc.title,
                            year = doc.year,
                            creatorOrDirector = doc.creator,
                            description = doc.description,
                            posterUrl = finalPoster,
                            archiveDetailsUrl = "https://archive.org/details/${doc.identifier}",
                            directMp4DownloadUrl = filePick.downloadUrl,
                            fileSizeLabel = filePick.sizeLabel,
                            durationLabel = filePick.durationLabel,
                            formatLabel = filePick.formatLabel,
                            downloadsCount = doc.downloads
                        )
                    }
                }.awaitAll().filterNotNull()
            }

            if (enriched.isEmpty()) {
                return@withContext OnlineMovieSearchState.Empty(
                    query = query.trim(),
                    message = "Aapke search \"$cleaned\" ke liye sirf trailers ya clips mile. WebNexus sirf full-length movies dikhata hai."
                )
            }

            val sorted = enriched.sortedByDescending {
                (if (!it.directMp4DownloadUrl.isNullOrBlank()) 1_000_000 else 0) + it.downloadsCount.coerceAtMost(500_000)
            }

            OnlineMovieSearchState.Results(query = query.trim(), items = sorted)
        } catch (_: Exception) {
            OnlineMovieSearchState.Empty(
                query = query.trim(),
                message = "Online search abhi connect nahi ho paayi. Internet check karein ya neeche legal portals kholein."
            )
        }
    }

    /**
     * Resolves an Archive.org movie/series item, direct video URL, or title query into playable
     * multi-quality streams, subtitles, and episodes for in-app MX-Player-style playback.
     */
    suspend fun resolveStreamForInAppPlayer(
        title: String,
        subtitleMeta: String,
        targetUrl: String,
        searchFallbackQuery: String = title
    ): StreamResolveResult = withContext(Dispatchers.IO) {
        val directLower = targetUrl.lowercase()
        if (directLower.endsWith(".mp4") || directLower.endsWith(".mkv") ||
            directLower.endsWith(".webm") || directLower.endsWith(".m3u8") ||
            directLower.contains("archive.org/download/")
        ) {
            val variant = StreamQualityVariant(
                label = "Original Stream",
                streamUrl = targetUrl,
                formatLabel = guessFormatFromUrl(targetUrl)
            )
            // If it's an Archive download URL, also try to fetch sibling resolutions + subtitles
            val archiveId = extractArchiveIdentifierFromUrl(targetUrl)
            if (!archiveId.isNullOrBlank()) {
                val bundle = fetchStreamsBundleForIdentifier(archiveId)
                if (bundle != null && bundle.episodes.isNotEmpty()) {
                    return@withContext StreamResolveResult.Ready(
                        CinemaPlayerLaunchData(
                            title = title,
                            subtitleMeta = subtitleMeta,
                            archiveDetailsUrl = "https://archive.org/details/$archiveId",
                            episodes = bundle.episodes,
                            subtitles = bundle.subtitles,
                            fallbackDirectUrl = targetUrl
                        )
                    )
                }
            }
            return@withContext StreamResolveResult.Ready(
                CinemaPlayerLaunchData(
                    title = title,
                    subtitleMeta = subtitleMeta,
                    archiveDetailsUrl = archiveId?.let { "https://archive.org/details/$it" } ?: targetUrl,
                    episodes = listOf(StreamEpisodeItem(index = 0, title = title, variants = listOf(variant))),
                    fallbackDirectUrl = targetUrl
                )
            )
        }

        // Case 1: Archive details URL -> /metadata/{id}/files
        val explicitId = extractArchiveIdentifierFromUrl(targetUrl)
        if (!explicitId.isNullOrBlank()) {
            val bundle = fetchStreamsBundleForIdentifier(explicitId)
            if (bundle != null && bundle.episodes.isNotEmpty()) {
                return@withContext StreamResolveResult.Ready(
                    CinemaPlayerLaunchData(
                        title = title,
                        subtitleMeta = subtitleMeta,
                        archiveDetailsUrl = "https://archive.org/details/$explicitId",
                        episodes = bundle.episodes,
                        subtitles = bundle.subtitles,
                        fallbackDirectUrl = targetUrl
                    )
                )
            }
        }

        // Case 2: Search Archive.org for the title/query and resolve the top downloadable item
        val cleanSearch = cleanMovieQuery(
            extractArchiveSearchQuery(targetUrl) ?: searchFallbackQuery.ifBlank { title }
        ).replace(Regex("[^\\p{L}\\p{N}\\s]"), " ").trim()

        if (cleanSearch.length >= 2) {
            try {
                val lucene = "(title:($cleanSearch) OR creator:($cleanSearch) OR subject:($cleanSearch)) AND mediatype:(movies)"
                val encodedLucene = URLEncoder.encode(lucene, "UTF-8")
                val searchUrl = "https://archive.org/advancedsearch.php?q=$encodedLucene" +
                    "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=creator&fl%5B%5D=year" +
                    "&fl%5B%5D=description&fl%5B%5D=downloads&sort%5B%5D=downloads+desc" +
                    "&rows=5&output=json"
                val docs = fetchArchiveMovieDocs(searchUrl)
                for (doc in docs) {
                    val bundle = fetchStreamsBundleForIdentifier(doc.identifier)
                    if (bundle != null && bundle.episodes.isNotEmpty()) {
                        return@withContext StreamResolveResult.Ready(
                            CinemaPlayerLaunchData(
                                title = title.ifBlank { doc.title },
                                subtitleMeta = subtitleMeta.ifBlank { "${doc.year} • ${doc.creator}" },
                                archiveDetailsUrl = "https://archive.org/details/${doc.identifier}",
                                episodes = bundle.episodes,
                                subtitles = bundle.subtitles,
                                fallbackDirectUrl = "https://archive.org/details/${doc.identifier}"
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                // Fall through to Unavailable with safe fallback
            }
        }

        StreamResolveResult.Unavailable(
            message = "Direct stream abhi available nahi hua — aap browser me open karke dekh sakte hain.",
            fallbackUrl = targetUrl
        )
    }

    private fun fetchArchiveMovieDocs(url: String): List<ArchiveMovieDoc> {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "WebNexusCinema/1.0")
            .get()
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            parseArchiveMovieSearchJson(resp.body?.string().orEmpty())
        }
    }

    private fun fetchBestVideoFileForDoc(identifier: String): ArchiveVideoFilePick? {
        return try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/$identifier/files")
                .header("User-Agent", "WebNexusCinema/1.0")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                pickBestArchiveVideoFile(resp.body?.string().orEmpty(), identifier)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchStreamsBundleForIdentifier(identifier: String): ArchiveItemStreamsBundle? {
        return try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/$identifier/files")
                .header("User-Agent", "WebNexusCinema/1.0")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                parseArchiveItemStreamsBundle(resp.body?.string().orEmpty(), identifier)
            }
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseArchiveItemStreamsBundle(rawFilesJson: String, identifier: String): ArchiveItemStreamsBundle? {
        return try {
            val root = SimpleJson.parse(rawFilesJson) as? Map<String, Any?> ?: return null
            val files = root["result"] as? List<Any?> ?: return null

            data class RawVideo(
                val name: String,
                val baseKey: String,
                val url: String,
                val format: String,
                val heightPx: Int,
                val sizeBytes: Long,
                val durationSec: Long,
                val isOriginal: Boolean
            )

            val videos = mutableListOf<RawVideo>()
            val subtitles = mutableListOf<StreamSubtitleTrack>()

            files.forEach { entry ->
                val obj = entry as? Map<String, Any?> ?: return@forEach
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isBlank()) return@forEach
                val lower = name.lowercase()
                val isPrivate = (obj["private"] as? String).equals("true", ignoreCase = true)
                if (isPrivate) return@forEach

                if (lower.endsWith(".vtt") || lower.endsWith(".srt")) {
                    val mime = if (lower.endsWith(".vtt")) "text/vtt" else "application/x-subrip"
                    val langHint = guessLanguageFromFilename(name)
                    subtitles += StreamSubtitleTrack(
                        label = "$langHint (${if (lower.endsWith(".vtt")) "VTT" else "SRT"})",
                        languageCode = langHint.take(2).lowercase(),
                        subtitleUrl = buildArchiveDownloadUrl(identifier, name),
                        mimeType = mime
                    )
                    return@forEach
                }

                val formatLabel = when {
                    lower.endsWith(".mp4") -> "MP4"
                    lower.endsWith(".mkv") -> "MKV"
                    lower.endsWith(".webm") -> "WEBM"
                    lower.endsWith(".ogv") -> "OGV"
                    else -> ""
                }
                if (formatLabel.isEmpty()) return@forEach

                val isTrailer = ("trailer" in lower || "sample" in lower || "preview" in lower) && "full" !in lower
                if (isTrailer && files.size > 3) return@forEach

                val heightPx = obj["height"]?.toString()?.toIntOrNull()
                    ?: Regex("(\\d{3,4})p").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    ?: 0
                val sizeBytes = obj["size"]?.toString()?.toLongOrNull() ?: 0L
                val lengthSec = parseDurationSeconds(obj["length"]?.toString())
                val isOriginal = (obj["source"] as? String).equals("original", ignoreCase = true)
                val baseKey = normalizeEpisodeGroupKey(name)

                videos += RawVideo(
                    name = name,
                    baseKey = baseKey,
                    url = buildArchiveDownloadUrl(identifier, name),
                    format = formatLabel,
                    heightPx = heightPx,
                    sizeBytes = sizeBytes,
                    durationSec = lengthSec,
                    isOriginal = isOriginal
                )
            }

            if (videos.isEmpty()) return null

            // Group by base filename so derivatives (e.g. Ep1.mp4 + Ep1_512kb.mp4) become quality options of one episode
            val grouped = videos.groupBy { it.baseKey }
            val episodes = grouped.entries
                .sortedBy { it.value.first().name.lowercase() }
                .mapIndexed { idx, (_, groupVideos) ->
                    val sortedVariants = groupVideos
                        .sortedWith(
                            compareByDescending<RawVideo> { it.format == "MP4" }
                                .thenByDescending { it.heightPx }
                                .thenByDescending { it.isOriginal }
                                .thenByDescending { it.sizeBytes }
                        )
                        .distinctBy { "${it.heightPx}_${it.format}" }
                        .map { raw ->
                            val qLabel = buildString {
                                if (raw.heightPx >= 1000) append("1080p HD")
                                else if (raw.heightPx >= 700) append("720p HD")
                                else if (raw.heightPx >= 460) append("480p SD")
                                else if (raw.heightPx in 1..459) append("${raw.heightPx}p Saver")
                                else if (raw.isOriginal) append("Original ${raw.format}")
                                else append("${raw.format} Stream")
                            }
                            StreamQualityVariant(
                                label = qLabel,
                                streamUrl = raw.url,
                                formatLabel = raw.format,
                                sizeLabel = formatFileSize(raw.sizeBytes),
                                heightPx = raw.heightPx
                            )
                        }

                    val longestDuration = groupVideos.maxOfOrNull { it.durationSec } ?: 0L
                    val cleanEpisodeName = groupVideos.first().name
                        .substringAfterLast('/')
                        .substringBeforeLast('.')
                        .replace('_', ' ')
                        .replace(Regex("\\s+"), " ")
                        .trim()
                        .ifBlank { "Part ${idx + 1}" }

                    StreamEpisodeItem(
                        index = idx,
                        title = cleanEpisodeName,
                        durationLabel = formatRuntime(longestDuration),
                        variants = sortedVariants
                    )
                }

            ArchiveItemStreamsBundle(
                episodes = episodes,
                subtitles = subtitles.distinctBy { it.subtitleUrl }
            )
        } catch (_: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun parseArchiveMovieSearchJson(rawJson: String): List<ArchiveMovieDoc> {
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
                }.ifBlank { "Public Domain Archive" }

                val year = obj["year"]?.toString()?.trim()
                    ?.take(4)
                    ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: "Classic"

                val rawDesc = when (val d = obj["description"]) {
                    is String -> d.trim()
                    is List<*> -> d.firstOrNull()?.toString()?.trim().orEmpty()
                    else -> ""
                }.replace(Regex("<[^>]+>"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(150)

                val downloads = (obj["downloads"] as? Number)?.toInt() ?: 0

                ArchiveMovieDoc(
                    identifier = identifier,
                    title = title,
                    creator = creator,
                    year = year,
                    description = rawDesc.ifBlank { "Open-access public domain / archive film." },
                    downloads = downloads
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    internal fun pickBestArchiveVideoFile(rawFilesJson: String, identifier: String): ArchiveVideoFilePick? {
        return try {
            val root = SimpleJson.parse(rawFilesJson) as? Map<String, Any?> ?: return null
            val files = root["result"] as? List<Any?> ?: return null

            var bestName: String? = null
            var bestScore = -1
            var bestSizeBytes = 0L
            var bestDurationSec = 0L
            var bestFormat = "MP4"

            files.forEach { entry ->
                val obj = entry as? Map<String, Any?> ?: return@forEach
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (name.isBlank()) return@forEach
                val lower = name.lowercase()
                val isPrivate = (obj["private"] as? String).equals("true", ignoreCase = true)
                if (isPrivate) return@forEach

                val (extScore, fmtLabel) = when {
                    lower.endsWith(".mp4") -> 100 to "MP4"
                    lower.endsWith(".mkv") -> 90 to "MKV"
                    lower.endsWith(".ogv") -> 70 to "OGV"
                    lower.endsWith(".webm") -> 80 to "WEBM"
                    else -> -1 to ""
                }
                if (extScore < 0) return@forEach

                val sizeBytes = obj["size"]?.toString()?.toLongOrNull() ?: 0L
                val lengthSec = parseDurationSeconds(obj["length"]?.toString())
                val isTrailerOrSample = ("trailer" in lower || "sample" in lower || "preview" in lower) &&
                    "full" !in lower
                val isFeatureLength = lengthSec >= 1800L || sizeBytes >= 80_000_000L
                val score = extScore +
                    (if (isFeatureLength) 30 else 0) +
                    (if ((obj["source"] as? String) == "original") 10 else 0) -
                    (if (isTrailerOrSample) 40 else 0)

                if (score > bestScore) {
                    bestScore = score
                    bestName = name
                    bestSizeBytes = sizeBytes
                    bestDurationSec = lengthSec
                    bestFormat = fmtLabel
                }
            }

            val chosenName = bestName ?: return null

            ArchiveVideoFilePick(
                downloadUrl = buildArchiveDownloadUrl(identifier, chosenName),
                sizeLabel = formatFileSize(bestSizeBytes),
                durationLabel = formatRuntime(bestDurationSec),
                formatLabel = bestFormat
            )
        } catch (_: Exception) {
            null
        }
    }

    internal fun extractArchiveIdentifierFromUrl(url: String): String? {
        val detailsMatch = Regex("archive\\.org/(?:details|download)/([^/?#]+)", RegexOption.IGNORE_CASE)
            .find(url)
        return detailsMatch?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun extractArchiveSearchQuery(url: String): String? {
        if (!url.contains("archive.org/search", ignoreCase = true)) return null
        return try {
            Uri.parse(url).getQueryParameter("query")
        } catch (_: Exception) {
            null
        }
    }

    private fun buildArchiveDownloadUrl(identifier: String, filePath: String): String {
        val encodedPath = filePath.split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        return "https://archive.org/download/$identifier/$encodedPath"
    }

    private fun normalizeEpisodeGroupKey(name: String): String {
        return name.substringAfterLast('/')
            .substringBeforeLast('.')
            .lowercase()
            .replace(Regex("(_512kb|_ia|_archive|\\d{3,4}p|_hd|_sd)"), "")
            .trim()
    }

    private fun guessLanguageFromFilename(name: String): String {
        val lower = name.lowercase()
        return when {
            "hi" in lower || "hindi" in lower -> "Hindi"
            "ta" in lower || "tamil" in lower -> "Tamil"
            "te" in lower || "telugu" in lower -> "Telugu"
            "es" in lower || "spa" in lower -> "Spanish"
            "fr" in lower -> "French"
            else -> "English"
        }
    }

    private fun guessFormatFromUrl(url: String): String {
        val lower = url.lowercase()
        return when {
            ".m3u8" in lower -> "HLS"
            ".mkv" in lower -> "MKV"
            ".webm" in lower -> "WEBM"
            ".ogv" in lower -> "OGV"
            else -> "MP4"
        }
    }

    internal fun cleanMovieQuery(raw: String): String {
        return raw.trim()
            .replace(Regex("\\s+"), " ")
            .take(80)
    }

    private fun parseDurationSeconds(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val trimmed = raw.trim()
        if (":" in trimmed) {
            val parts = trimmed.split(":").mapNotNull { it.toDoubleOrNull()?.toLong() }
            return when (parts.size) {
                2 -> (parts[0] * 60L + parts[1]).coerceAtLeast(0L)
                3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]).coerceAtLeast(0L)
                else -> 0L
            }
        }
        return trimmed.toDoubleOrNull()?.toLong()?.coerceAtLeast(0L) ?: 0L
    }

    private fun formatFileSize(bytes: Long): String? {
        if (bytes <= 0L) return null
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024.0) {
            String.format(java.util.Locale.US, "%.1f GB", mb / 1024.0)
        } else {
            String.format(java.util.Locale.US, "%.0f MB", mb.coerceAtLeast(1.0))
        }
    }

    private fun formatRuntime(seconds: Long): String? {
        if (seconds < 60L) return null
        val minsTotal = seconds / 60L
        val hrs = minsTotal / 60L
        val mins = minsTotal % 60L
        return if (hrs > 0L) "${hrs}h ${mins}m" else "${mins}m"
    }
}
