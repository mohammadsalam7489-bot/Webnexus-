package com.example.data.network

import android.content.Context
import android.content.SharedPreferences
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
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
import java.util.concurrent.TimeUnit

class MoviePosterLookupService(
    context: Context? = null
) {
    private val prefs: SharedPreferences? = context?.getSharedPreferences(
        "webnexus_movie_poster_cache",
        Context.MODE_PRIVATE
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(9, TimeUnit.SECONDS)
        .build()

    fun loadCachedPosters(): Map<String, String> {
        val sp = prefs ?: return emptyMap()
        return sp.all.mapNotNull { (k, v) ->
            val url = v as? String
            if (!url.isNullOrBlank() && url.startsWith("https://")) k to url else null
        }.toMap()
    }

    suspend fun resolveMissingPosters(
        movies: List<PremiumMovieEntry>,
        existingCache: Map<String, String>,
        forceRefresh: Boolean = false
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val result = existingCache.toMutableMap()
        val targets = movies.filter { movie ->
            !movie.hasOriginalPosterArtwork &&
                (forceRefresh || result[movie.id].isNullOrBlank())
        }
        if (targets.isEmpty()) return@withContext result

        val semaphore = Semaphore(4)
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

        if (discovered.isNotEmpty()) {
            val editor = prefs?.edit()
            discovered.forEach { (id, url) ->
                result[id] = url
                editor?.putString(id, url)
            }
            editor?.apply()
        }
        result
    }

    private fun findPosterForMovie(movie: PremiumMovieEntry): String? {
        val cleanTitle = normalizeSearchTitle(movie.title)
        if (cleanTitle.isBlank()) return null

        // 1. Series: TVMaze first, then Wikipedia
        if (movie.category == PremiumMediaCategory.SERIES) {
            fetchFromTvMaze(cleanTitle)?.let { return it }
            fetchFromWikipedia(cleanTitle, isSeries = true, category = movie.category)?.let { return it }
            return null
        }

        // 2. Movies: Wikipedia (great for Indian/South/Bollywood/Hollywood films) + iTunes Movie Search
        fetchFromWikipedia(cleanTitle, isSeries = false, category = movie.category)?.let { return it }
        fetchFromItunes(cleanTitle)?.let { return it }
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
        isSeries: Boolean,
        category: PremiumMediaCategory
    ): String? {
        val suffix = when {
            isSeries -> "TV series"
            category == PremiumMediaCategory.BOLLYWOOD -> "film"
            category == PremiumMediaCategory.SOUTH -> "film"
            else -> "film"
        }
        val query = "$cleanTitle $suffix"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
            "&gsrsearch=$encoded&gsrlimit=4&prop=pageimages&piprop=thumbnail&pithumbsize=800&format=json"
        val json = executeGet(url) ?: return null
        return parseWikiPosterUrl(json, cleanTitle)
    }

    private fun executeGet(url: String): String? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "WebNexusAndroid/1.0 (https://github.com/mohammadsalam7489-bot/Webnexus-)"
                )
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

    companion object {
        fun normalizeSearchTitle(rawTitle: String): String {
            return rawTitle
                .replace(Regex("\\(\\s*20\\d{2}\\s*\\)"), "")
                .replace(Regex("\\bS\\d{1,2}\\b", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\bSeason\\s*\\d+\\b", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\b20\\d{2}\\b"), "")
                .split(" - ")
                .firstOrNull()
                .orEmpty()
                .replace(Regex("\\s+"), " ")
                .trim()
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
            val stopWords = setOf("the", "a", "an", "of", "and", "in", "film", "movie", "series")
            return text.lowercase()
                .replace(Regex("[^a-z0-9\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() && it !in stopWords }
        }

        private fun isRasterImageUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return false
            val lower = url.lowercase()
            return lower.startsWith("https://") &&
                (lower.contains(".jpg") || lower.contains(".jpeg") ||
                    lower.contains(".png") || lower.contains(".webp"))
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
