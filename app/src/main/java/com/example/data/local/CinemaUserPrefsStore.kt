package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.R
import com.example.model.PremiumMediaCategory
import com.example.model.PremiumMovieEntry
import org.json.JSONArray
import org.json.JSONObject

data class ContinueWatchingEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val targetUrl: String,
    val posterUrl: String?,
    val isPlayableInApp: Boolean,
    val lastWatchedAtMs: Long
)

/**
 * Persists Netflix-style Cinema user preferences: My List, Continue Watching history,
 * and User-Added custom movie links so saved links also appear in shelves & search.
 */
class CinemaUserPrefsStore(context: Context? = null) {

    private val prefs: SharedPreferences? = context?.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadMyListIds(): Set<String> {
        val raw = prefs?.getString(KEY_MY_LIST, null) ?: return emptySet()
        return try {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun toggleMyList(movieId: String): Set<String> {
        val updated = loadMyListIds().toMutableSet()
        if (!updated.add(movieId)) {
            updated.remove(movieId)
        }
        prefs?.edit()?.putString(KEY_MY_LIST, JSONArray(updated.toList()).toString())?.apply()
        return updated
    }

    fun loadContinueWatching(): List<ContinueWatchingEntry> {
        val raw = prefs?.getString(KEY_CONTINUE_WATCHING, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (id.isNotBlank() && title.isNotBlank() && url.isNotBlank()) {
                        add(
                            ContinueWatchingEntry(
                                id = id,
                                title = title,
                                subtitle = obj.optString("subtitle"),
                                targetUrl = url,
                                posterUrl = obj.optString("posterUrl").takeIf { it.isNotBlank() },
                                isPlayableInApp = obj.optBoolean("inApp", false),
                                lastWatchedAtMs = obj.optLong("ts", 0L)
                            )
                        )
                    }
                }
            }.sortedByDescending { it.lastWatchedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordWatched(entry: ContinueWatchingEntry): List<ContinueWatchingEntry> {
        val updated = (listOf(entry) + loadContinueWatching().filterNot { it.id == entry.id })
            .take(10)
        val arr = JSONArray()
        updated.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("subtitle", item.subtitle)
                    put("url", item.targetUrl)
                    put("posterUrl", item.posterUrl.orEmpty())
                    put("inApp", item.isPlayableInApp)
                    put("ts", item.lastWatchedAtMs)
                }
            )
        }
        prefs?.edit()?.putString(KEY_CONTINUE_WATCHING, arr.toString())?.apply()
        return updated
    }

    fun loadCustomMovies(): List<PremiumMovieEntry> {
        val raw = prefs?.getString(KEY_CUSTOM_LINKS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (id.isBlank() || title.isBlank() || url.isBlank()) continue
                    val catId = obj.optString("category", PremiumMediaCategory.BOLLYWOOD.id)
                    val category = PremiumMediaCategory.entries.firstOrNull { it.id == catId }
                        ?: PremiumMediaCategory.BOLLYWOOD
                    val lang = obj.optString("language", "Hindi").ifBlank { "Hindi" }
                    add(
                        PremiumMovieEntry(
                            id = id,
                            title = title,
                            category = category,
                            releaseYear = obj.optString("year", "2026").ifBlank { "2026" },
                            releaseBadge = "SAVED LINK",
                            genre = obj.optString("genre", "Custom Link").ifBlank { "Custom Link" },
                            languages = listOf(lang),
                            durationOrSeasons = "Custom Link",
                            qualityOptions = listOf("HD", "Original"),
                            posterResId = defaultBackdropForCategory(category),
                            features = emptyList(),
                            directRedirectUrl = url,
                            isNewRelease = true,
                            isClassicPublicDomain = isDirectPlayableUrl(url)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addCustomMovieLink(
        title: String,
        url: String,
        language: String = "Hindi",
        category: PremiumMediaCategory = PremiumMediaCategory.BOLLYWOOD
    ): List<PremiumMovieEntry> {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        if (cleanTitle.isBlank() || cleanUrl.isBlank()) return loadCustomMovies()

        val existingArr = try {
            JSONArray(prefs?.getString(KEY_CUSTOM_LINKS, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        val obj = JSONObject().apply {
            put("id", "custom_${System.currentTimeMillis()}")
            put("title", cleanTitle)
            put("url", cleanUrl)
            put("language", language.trim().ifBlank { "Hindi" })
            put("category", category.id)
            put("year", "2026")
            put("genre", category.label)
        }
        val nextArr = JSONArray().apply {
            put(obj)
            for (i in 0 until existingArr.length()) {
                put(existingArr.get(i))
            }
        }
        prefs?.edit()?.putString(KEY_CUSTOM_LINKS, nextArr.toString())?.apply()
        return loadCustomMovies()
    }

    fun removeCustomMovieLink(id: String): List<PremiumMovieEntry> {
        val existingArr = try {
            JSONArray(prefs?.getString(KEY_CUSTOM_LINKS, "[]") ?: "[]")
        } catch (_: Exception) {
            return emptyList()
        }
        val filtered = JSONArray()
        for (i in 0 until existingArr.length()) {
            val obj = existingArr.optJSONObject(i) ?: continue
            if (obj.optString("id") != id) filtered.put(obj)
        }
        prefs?.edit()?.putString(KEY_CUSTOM_LINKS, filtered.toString())?.apply()
        return loadCustomMovies()
    }

    private fun isDirectPlayableUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") ||
            lower.endsWith(".m3u8") || "archive.org/details/" in lower || "archive.org/download/" in lower
    }

    private fun defaultBackdropForCategory(category: PremiumMediaCategory): Int = when (category) {
        PremiumMediaCategory.HOLLYWOOD -> R.drawable.cinema_mystery_bg_1796833253652
        PremiumMediaCategory.SOUTH -> R.drawable.cinema_action_bg_1796833255250
        PremiumMediaCategory.SERIES -> R.drawable.cinema_epic_bg_1796833255423
        else -> R.drawable.cinema_comedy_bg_1796833255398
    }

    companion object {
        private const val PREFS_NAME = "webnexus_cinema_user_prefs"
        private const val KEY_MY_LIST = "my_list_ids"
        private const val KEY_CONTINUE_WATCHING = "continue_watching"
        private const val KEY_CUSTOM_LINKS = "custom_movie_links"
    }
}
