package com.example.data.network

import android.content.Context
import android.content.SharedPreferences
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import com.example.util.SafeCinemaFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs

private const val POSTER_CACHE_VERSION_KEY = "__poster_engine_version"
private const val POSTER_CACHE_VERSION = 2

private const val CHROME_MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

private val BLOCKED_IMAGE_HOSTS = setOf(
    "shutterstock.com",
    "istockphoto.com",
    "alamy.com",
    "123rf.com",
    "dreamstime.com",
    "depositphotos.com",
    "vecteezy.com",
    "freepik.com",
    "gettyimages.com"
)

private val PREFERRED_POSTER_HOSTS = setOf(
    "m.media-amazon.com",
    "ia.media-imdb.com",
    "image.tmdb.org",
    "images.filmibeat.com",
    "posters.onesheet.org",
    "i.ytimg.com",
    "keralatv.in",
    "telugucinema.com",
    "timesofindia.indiatimes.com",
    "bollywoodhungama.com"
)

class MoviePosterLookupService(
    context: Context? = null
) {
    private val prefs: SharedPreferences? = context?.getSharedPreferences(
        "webnexus_movie_poster_cache",
        Context.MODE_PRIVATE
    )

    private val onlinePosterCache = ConcurrentHashMap<String, String>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(9, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun loadCachedPosters(): Map<String, String> {
        val sp = prefs ?: return emptyMap()
        if (sp.getInt(POSTER_CACHE_VERSION_KEY, 0) < POSTER_CACHE_VERSION) {
            return emptyMap()
        }
        return sp.all.mapNotNull { (k, v) ->
            if (k == POSTER_CACHE_VERSION_KEY) return@mapNotNull null
            val url = v as? String
            if (!url.isNullOrBlank() && url.startsWith("https://")) k to url else null
        }.toMap()
    }

    suspend fun resolveMissingPosters(
        movies: List<PremiumMovieEntry>,
        existingCache: Map<String, String>,
        forceRefresh: Boolean = false
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val currentVersion = prefs?.getInt(POSTER_CACHE_VERSION_KEY, 0) ?: POSTER_CACHE_VERSION
        val needsEngineUpgrade = currentVersion < POSTER_CACHE_VERSION
        val result = if (needsEngineUpgrade) mutableMapOf() else existingCache.toMutableMap()

        val targets = movies.filter { movie ->
            !movie.hasOriginalPosterArtwork &&
                (forceRefresh || needsEngineUpgrade || result[movie.id].isNullOrBlank())
        }
        if (targets.isEmpty()) return@withContext result

        val semaphore = Semaphore(6)
        val discovered = coroutineScope {
            targets.map { movie ->
                async {
                    semaphore.withPermit {
                        val url = findPosterForMovie(movie)
                        if (!url.isNullOrBlank()) movie.id to url else null
                    }
                }
            }.awaitAll().filterNotNull()
        }

        if (discovered.isNotEmpty() || needsEngineUpgrade) {
            val editor = prefs?.edit()
            if (needsEngineUpgrade) {
                editor?.clear()
            }
            editor?.putInt(POSTER_CACHE_VERSION_KEY, POSTER_CACHE_VERSION)
            discovered.forEach { (id, url) ->
                result[id] = url
                editor?.putString(id, url)
            }
            editor?.apply()
        }
        result
    }

    /**
     * Resolves a crisp external movie poster (IMDb / iTunes / Wikipedia / DDG Images)
     * for messy online / Archive.org titles, replacing missing or low-res video frame thumbnails.
     */
    suspend fun findCleanPosterForOnlineMovie(
        rawTitle: String,
        releaseYear: String,
        searchQueryHint: String = ""
    ): String? = withContext(Dispatchers.IO) {
        val cleanYear = releaseYear.trim().take(4).takeIf { it.length == 4 && it.all(Char::isDigit) }.orEmpty()
        val targetYear = cleanYear.toIntOrNull()

        val cleanedPrimary = normalizeOnlineMovieTitle(rawTitle)
        val prefixPrimary = cleanedPrimary
            .split(":", "|", " - ", "(")
            .firstOrNull()
            .orEmpty()
            .trim()
        val cleanedHint = normalizeOnlineMovieTitle(searchQueryHint)

        val candidates = listOf(cleanedPrimary, prefixPrimary, cleanedHint)
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinct()

        if (candidates.isEmpty()) return@withContext null

        val cacheKey = "${candidates.first().lowercase()}|$cleanYear"
        onlinePosterCache[cacheKey]?.let { cached ->
            return@withContext cached
        }

        // 1. IMDb Suggestion API across cleaned title variants
        for (candidate in candidates) {
            val prefix = candidate.split(":").firstOrNull().orEmpty().trim()
            val imdbUrl = fetchFromImdb(
                fullTitle = candidate,
                prefixTitle = prefix,
                targetYear = targetYear,
                category = PremiumMediaCategory.ALL
            )
            if (isCleanExternalPoster(imdbUrl)) {
                onlinePosterCache[cacheKey] = imdbUrl!!
                return@withContext imdbUrl
            }
        }

        // 2. Wikipedia Movie Thumbnail (reliable for classic Hindi, regional, and world cinema posters)
        for (candidate in candidates.take(2)) {
            val wikiFilm = fetchFromWikipedia(candidate, isSeries = false)
            if (isCleanExternalPoster(wikiFilm)) {
                onlinePosterCache[cacheKey] = wikiFilm!!
                return@withContext wikiFilm
            }
            val wikiPlain = fetchFromWikipediaPlain(candidate)
            if (isCleanExternalPoster(wikiPlain)) {
                onlinePosterCache[cacheKey] = wikiPlain!!
                return@withContext wikiPlain
            }
        }

        // 3. iTunes Movie Store Artwork
        for (candidate in candidates.take(2)) {
            val itunesUrl = fetchFromItunes(candidate)
            if (isCleanExternalPoster(itunesUrl)) {
                onlinePosterCache[cacheKey] = itunesUrl!!
                return@withContext itunesUrl
            }
        }

        // 4. DuckDuckGo Image Search (movie poster)
        val ddgTitle = candidates.first()
        val ddgUrl = fetchFromDuckDuckGoImages(
            title = ddgTitle,
            releaseYear = cleanYear,
            category = PremiumMediaCategory.ALL,
            excludeArchiveOrg = true
        )
        if (isCleanExternalPoster(ddgUrl)) {
            onlinePosterCache[cacheKey] = ddgUrl!!
            return@withContext ddgUrl
        }

        null
    }

    private fun isCleanExternalPoster(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase()
        if (lower.contains("archive.org")) return false
        return isRasterImageUrl(url) && SafeCinemaFilter.isFamilySafeImageUrl(url)
    }

    private fun findPosterForMovie(movie: PremiumMovieEntry): String? {
        val fullTitle = normalizeFullTitle(movie.title)
        val prefixTitle = normalizeSearchTitle(movie.title)
        if (fullTitle.isBlank() && prefixTitle.isBlank()) return null
        val targetYear = movie.releaseYear.trim().toIntOrNull()

        // 1. Primary: IMDb Suggestion API (covers 2026 Bollywood, South, Hollywood & Hindi Web Series)
        fetchFromImdb(
            fullTitle = fullTitle,
            prefixTitle = prefixTitle,
            targetYear = targetYear,
            category = movie.category
        )?.let { return it }

        // 2. Fallback: DuckDuckGo Image Search (handles regional titles, subtitles & alternate spellings)
        fetchFromDuckDuckGoImages(
            title = fullTitle.ifBlank { prefixTitle },
            releaseYear = movie.releaseYear,
            category = movie.category
        )?.let { return it }

        // 3. Secondary: TVMaze for Series, iTunes for Movies, Wikipedia with pilicense=any
        val searchTitle = prefixTitle.ifBlank { fullTitle }
        if (movie.category == PremiumMediaCategory.SERIES) {
            fetchFromTvMaze(searchTitle)?.let { return it }
            fetchFromWikipedia(searchTitle, isSeries = true)?.let { return it }
        } else {
            fetchFromItunes(searchTitle)?.let { return it }
            fetchFromWikipedia(searchTitle, isSeries = false)?.let { return it }
        }
        return null
    }

    private fun fetchFromImdb(
        fullTitle: String,
        prefixTitle: String,
        targetYear: Int?,
        category: PremiumMediaCategory
    ): String? {
        val variants = buildList {
            if (fullTitle.isNotBlank()) add(fullTitle)
            if (prefixTitle.isNotBlank() && !prefixTitle.equals(fullTitle, ignoreCase = true)) {
                add(prefixTitle)
            }
        }
        for ((index, query) in variants.withIndex()) {
            val encoded = URLEncoder.encode(query.lowercase(), "UTF-8")
            val json = executeGet("https://v3.sg.media-imdb.com/suggestion/x/$encoded.json") ?: continue
            // If title had a subtitle (index > 0 on a 2026 title), require a modern year match on prefix fallback
            val strictModernYear = index > 0 || (targetYear != null && targetYear >= 2025 && category != PremiumMediaCategory.SERIES)
            val poster = parseImdbPosterUrl(
                rawJson = json,
                queryTitle = query,
                targetYear = targetYear,
                category = category,
                requireRecentIfAmbiguous = strictModernYear
            )
            if (!poster.isNullOrBlank()) return poster
        }
        return null
    }

    private fun fetchFromDuckDuckGoImages(
        title: String,
        releaseYear: String,
        category: PremiumMediaCategory,
        excludeArchiveOrg: Boolean = false
    ): String? {
        val mediaWord = if (category == PremiumMediaCategory.SERIES) "web series poster" else "movie poster"
        val query = listOf(title, releaseYear.trim(), mediaWord)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val pageHtml = executeGet("https://duckduckgo.com/?q=$encodedQuery&iax=images&ia=images") ?: return null
        val vqd = extractDuckDuckGoVqd(pageHtml) ?: return null
        val encodedVqd = URLEncoder.encode(vqd, "UTF-8")
        val ijsUrl = "https://duckduckgo.com/i.js?l=us-en&o=json&q=$encodedQuery&vqd=$encodedVqd&f=,,,,,&p=1"
        val json = executeGet(ijsUrl) ?: return null
        val candidates = parseDuckDuckGoImageUrls(json)
        for (candidate in candidates) {
            if (excludeArchiveOrg && candidate.contains("archive.org", ignoreCase = true)) continue
            if (!SafeCinemaFilter.isFamilySafeImageUrl(candidate)) continue
            if (verifyImageReachable(candidate)) {
                return candidate
            }
        }
        return null
    }

    private fun fetchFromTvMaze(cleanTitle: String): String? {
        val encoded = URLEncoder.encode(cleanTitle, "UTF-8")
        val json = executeGet("https://api.tvmaze.com/search/shows?q=$encoded") ?: return null
        return parseTvMazePosterUrl(json, cleanTitle)
    }

    private fun fetchFromItunes(cleanTitle: String): String? {
        val encoded = URLEncoder.encode(cleanTitle, "UTF-8")
        val json = executeGet("https://itunes.apple.com/search?term=$encoded&media=movie&limit=5") ?: return null
        return parseItunesPosterUrl(json, cleanTitle)
    }

    private fun fetchFromWikipedia(
        cleanTitle: String,
        isSeries: Boolean
    ): String? {
        val suffix = if (isSeries) "TV series" else "film"
        val encoded = URLEncoder.encode("$cleanTitle $suffix", "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
            "&gsrsearch=$encoded&gsrlimit=4&prop=pageimages&piprop=thumbnail&pithumbsize=800&pilicense=any&format=json"
        val json = executeGet(url) ?: return null
        return parseWikiPosterUrl(json, cleanTitle)
    }

    private fun fetchFromWikipediaPlain(cleanTitle: String): String? {
        val encoded = URLEncoder.encode(cleanTitle, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
            "&gsrsearch=$encoded&gsrlimit=4&prop=pageimages&piprop=thumbnail&pithumbsize=800&pilicense=any&format=json"
        val json = executeGet(url) ?: return null
        return parseWikiPosterUrl(json, cleanTitle)
    }

    private fun executeGet(url: String): String? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", CHROME_MOBILE_UA)
                .header("Accept-Language", "en-US,en;q=0.9")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                response.body?.string()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun verifyImageReachable(url: String): Boolean {
        if (!SafeCinemaFilter.isFamilySafeImageUrl(url)) return false
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", CHROME_MOBILE_UA)
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val ct = response.header("Content-Type").orEmpty().lowercase()
                response.isSuccessful && (ct.startsWith("image/") || ct.isBlank())
            }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private val IMDB_VALID_QIDS = setOf("movie", "tvSeries", "tvMiniSeries", "tvMovie", "video")

        fun normalizeSearchTitle(rawTitle: String): String {
            return rawTitle
                .replace(Regex("\\(\\s*20[0-2]\\d\\s*\\)"), "")
                .replace(Regex("\\bS\\d{1,2}\\b", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\bSeason\\s*\\d+\\b", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\b20[0-2]\\d\\b"), "")
                .split(" - ")
                .firstOrNull()
                .orEmpty()
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun normalizeFullTitle(rawTitle: String): String {
            return rawTitle
                .replace(Regex("\\(\\s*20[0-2]\\d\\s*\\)"), "")
                .replace(Regex("\\bS\\d{1,2}\\b", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\bSeason\\s*\\d+\\b", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\b20[0-2]\\d\\b"), "")
                .replace(" - ", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun normalizeOnlineMovieTitle(rawTitle: String): String {
            val stripped = rawTitle
                .replace('_', ' ')
                .replace(Regex("\\[[^\\]]*\\]"), " ")
                .replace(Regex("\\(\\s*(?:19\\d{2}|20[0-2]\\d)[^)]*\\)"), " ")
                .replace(
                    Regex(
                        "\\b(full\\s+(?:(?:hindi|tamil|telugu|bhojpuri|south|malayalam|kannada|english)\\s+)?(?:movie|film)|" +
                            "(?:hindi|tamil|telugu|bhojpuri|south|malayalam|kannada)\\s+(?:dubbed\\s+)?(?:full\\s+)?(?:movie|film)|" +
                            "hindi\\s+dubbed|complete\\s+film|with\\s+(?:english\\s+)?subtitles|eng\\s+sub|" +
                            "public\\s+domain|colorized|restored|remastered|uncut|original|official|" +
                            "hd|1080p|720p|480p|360p|bluray|dvdrip|webrip|x264|x265|aac|mp4|mkv)\\b",
                        RegexOption.IGNORE_CASE
                    ),
                    " "
                )
                .replace(Regex("\\(\\s*\\)"), " ")
                .replace(Regex("\\b(?:19\\d{2}|20[0-2]\\d)\\b"), " ")
                .replace(Regex("\\s+"), " ")
                .trim(' ', '-', ':', '|', '.', ',')
            return stripped.ifBlank {
                rawTitle.replace('_', ' ').replace(Regex("\\s+"), " ").trim()
            }
        }

        fun isReasonableTitleMatch(queryTitle: String, candidateTitle: String): Boolean {
            val qTokens = tokenize(queryTitle)
            val cTokens = tokenize(candidateTitle)
            if (qTokens.isEmpty() || cTokens.isEmpty()) return false
            val matches = qTokens.count { qt ->
                cTokens.any { ct -> ct == qt || ct.startsWith(qt) || qt.startsWith(ct) }
            }
            val required = if (qTokens.size == 1) 1 else (qTokens.size + 1) / 2
            return matches >= required
        }

        private fun tokenize(text: String): List<String> {
            val stopWords = setOf("the", "a", "an", "of", "and", "in", "film", "movie", "series", "ya")
            return text.lowercase()
                .replace(Regex("[^a-z0-9\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() && it !in stopWords }
        }

        private fun isRasterImageUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return false
            val lower = url.lowercase()
            return lower.startsWith("https://") &&
                !lower.endsWith(".svg") &&
                (lower.contains(".jpg") || lower.contains(".jpeg") ||
                    lower.contains(".png") || lower.contains(".webp"))
        }

        fun extractDuckDuckGoVqd(html: String): String? {
            val match = Regex("vqd=([\\d-]+)").find(html)
                ?: Regex("vqd=['\"]([^'\"]+)['\"]").find(html)
            return match?.groupValues?.getOrNull(1)
        }

        fun parseDuckDuckGoImageUrls(rawJson: String): List<String> {
            return try {
                val results = JSONObject(rawJson).optJSONArray("results") ?: return emptyList()
                val scored = mutableListOf<Pair<Int, String>>()
                for (i in 0 until minOf(10, results.length())) {
                    val item = results.optJSONObject(i) ?: continue
                    val imageUrl = item.optString("image").trim()
                    if (!imageUrl.startsWith("https://")) continue
                    val lower = imageUrl.lowercase()
                    if (lower.endsWith(".svg") || lower.endsWith(".gif")) continue
                    if (BLOCKED_IMAGE_HOSTS.any { lower.contains(it) }) continue
                    val width = item.optInt("width", 0)
                    val height = item.optInt("height", 0)
                    if (width > 0 && height > 0 && (width < 200 || height < 200)) continue

                    var score = 100 - i * 4
                    if (PREFERRED_POSTER_HOSTS.any { lower.contains(it) }) score += 25
                    if (lower.contains("poster") || lower.contains("movie")) score += 10
                    scored.add(score to imageUrl)
                }
                scored.sortedByDescending { it.first }.map { it.second }
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun parseImdbPosterUrl(
            rawJson: String,
            queryTitle: String,
            targetYear: Int? = null,
            category: PremiumMediaCategory = PremiumMediaCategory.ALL,
            requireRecentIfAmbiguous: Boolean = false
        ): String? {
            return try {
                val list = JSONObject(rawJson).optJSONArray("d") ?: return null
                val qTokens = tokenize(queryTitle)
                if (qTokens.isEmpty()) return null

                var bestScore = Int.MIN_VALUE
                var bestUrl: String? = null

                for (i in 0 until list.length()) {
                    val item = list.optJSONObject(i) ?: continue
                    val qid = item.optString("qid")
                    if (qid !in IMDB_VALID_QIDS) continue
                    val label = item.optString("l")
                    val rawImg = item.optJSONObject("i")?.optString("imageUrl").orEmpty()
                    if (!isRasterImageUrl(rawImg)) continue

                    val cTokens = tokenize(label)
                    val matches = qTokens.count { qt ->
                        cTokens.any { ct -> ct == qt || ct.startsWith(qt) || qt.startsWith(ct) }
                    }
                    val required = if (qTokens.size == 1) 1 else (qTokens.size + 1) / 2
                    if (matches < required && matches < 2) continue

                    val itemYear = if (item.has("y")) item.optInt("y", -1).takeIf { it > 0 } else null
                    if (requireRecentIfAmbiguous && qTokens.size == 1 && targetYear != null && targetYear >= 2025) {
                        if (itemYear == null || itemYear < targetYear - 2) continue
                    }
                    if (targetYear != null && targetYear >= 2025 && itemYear != null && itemYear < 2005 && category != PremiumMediaCategory.SERIES) {
                        continue
                    }

                    var score = matches * 20
                    if (cTokens == qTokens) score += 45
                    else if (label.lowercase().contains(queryTitle.lowercase())) score += 15

                    if (targetYear != null && itemYear == targetYear) {
                        score += 35
                    } else if (targetYear != null && itemYear != null && abs(itemYear - targetYear) <= 2) {
                        score += 22
                    } else if (itemYear != null && itemYear in 2024..2027) {
                        score += 12
                    } else if (itemYear != null && itemYear < 2000 && (targetYear == null || targetYear >= 2020)) {
                        score -= 15
                    }

                    if (category == PremiumMediaCategory.SERIES && (qid == "tvSeries" || qid == "tvMiniSeries")) {
                        score += 12
                    } else if (category != PremiumMediaCategory.SERIES && qid == "movie") {
                        score += 10
                    }

                    if (score > bestScore) {
                        bestScore = score
                        bestUrl = rawImg.replace("._V1_.", "._V1_UX600_.")
                    }
                }
                bestUrl
            } catch (_: Exception) {
                null
            }
        }

        fun parseTvMazePosterUrl(rawJson: String, queryTitle: String): String? {
            return try {
                val arr = JSONArray(rawJson)
                for (i in 0 until arr.length()) {
                    val show = arr.optJSONObject(i)?.optJSONObject("show") ?: continue
                    val name = show.optString("name")
                    if (!isReasonableTitleMatch(queryTitle, name)) continue
                    val imgObj = show.optJSONObject("image") ?: continue
                    val url = imgObj.optString("original")
                        .ifBlank { imgObj.optString("medium") }
                        .replace("http://", "https://")
                    if (isRasterImageUrl(url)) return url
                }
                null
            } catch (_: Exception) {
                null
            }
        }

        fun parseItunesPosterUrl(rawJson: String, queryTitle: String): String? {
            return try {
                val results = JSONObject(rawJson).optJSONArray("results") ?: return null
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val trackName = item.optString("trackName")
                    if (!isReasonableTitleMatch(queryTitle, trackName)) continue
                    val rawArt = item.optString("artworkUrl100")
                    if (rawArt.isBlank()) continue
                    val highRes = rawArt
                        .replace("http://", "https://")
                        .replace("100x100bb", "600x600bb")
                    if (isRasterImageUrl(highRes)) return highRes
                }
                null
            } catch (_: Exception) {
                null
            }
        }

        fun parseWikiPosterUrl(rawJson: String, queryTitle: String): String? {
            return try {
                val pages = JSONObject(rawJson)
                    .optJSONObject("query")
                    ?.optJSONObject("pages") ?: return null
                val keys = pages.keys()
                var bestIndex = Int.MAX_VALUE
                var bestUrl: String? = null
                while (keys.hasNext()) {
                    val key = keys.next()
                    val page = pages.optJSONObject(key) ?: continue
                    val title = page.optString("title")
                    if (!isReasonableTitleMatch(queryTitle, title)) continue
                    val source = page.optJSONObject("thumbnail")?.optString("source")
                    if (!isRasterImageUrl(source)) continue
                    val index = page.optInt("index", Int.MAX_VALUE)
                    if (index < bestIndex) {
                        bestIndex = index
                        bestUrl = source
                    }
                }
                bestUrl
            } catch (_: Exception) {
                null
            }
        }
    }
}

