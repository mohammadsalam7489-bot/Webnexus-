package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GitHubReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val publishedAt: String
) {
    /** Direct APK asset link when available, otherwise the GitHub release page. */
    val preferredOpenUrl: String
        get() = apkDownloadUrl ?: htmlUrl
}

sealed interface UpdateCheckResult {
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String) : UpdateCheckResult
    data class Error(val message: String, val fallbackReleasesUrl: String) : UpdateCheckResult
}

/**
 * Pure JVM-testable parser and version comparator matching `.github/workflows/android-release.yml`
 * tags (`v1.0.<buildNum>-<YYYYMMDDHHMMSS>`) as well as standard semver tags (`v1.2.3`).
 */
object GitHubUpdateLogic {

    private val timestampSuffixRegex = Regex("^-(\\d{8,14})")
    private val nonDigitRegex = Regex("\\D+")
    private val markdownHeaderRegex = Regex("^#+\\s*", RegexOption.MULTILINE)
    private val multiNewlineRegex = Regex("\\n{3,}")

    fun parseCoreVersionNumbers(version: String): List<Int> {
        val cleaned = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .trim()
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split(".")
            .mapNotNull { segment ->
                val digits = segment.replace(nonDigitRegex, "")
                digits.toIntOrNull()
            }
    }

    fun parseTimestampSuffix(version: String): String? {
        val trimmed = version.trim()
        val dashIdx = trimmed.indexOf('-')
        if (dashIdx < 0 || dashIdx >= trimmed.lastIndex) return null
        val match = timestampSuffixRegex.find(trimmed.substring(dashIdx)) ?: return null
        return match.groupValues[1]
    }

    fun isNewerRelease(currentVersion: String, remoteTag: String): Boolean {
        val currentParts = parseCoreVersionNumbers(currentVersion)
        val remoteParts = parseCoreVersionNumbers(remoteTag)
        if (remoteParts.isEmpty()) return false
        if (currentParts.isEmpty()) return true

        val maxLen = maxOf(currentParts.size, remoteParts.size)
        for (i in 0 until maxLen) {
            val cur = currentParts.getOrElse(i) { 0 }
            val rem = remoteParts.getOrElse(i) { 0 }
            if (rem > cur) return true
            if (rem < cur) return false
        }

        // Only compare build timestamps when BOTH sides contain one, so a freshly
        // installed CI APK (`1.0.14`) won't re-prompt for its own tag (`v1.0.14-2026...`).
        val currentTs = parseTimestampSuffix(currentVersion)
        val remoteTs = parseTimestampSuffix(remoteTag)
        if (currentTs != null && remoteTs != null) {
            return remoteTs > currentTs
        }
        return false
    }

    fun formatDisplayVersion(tagOrVersion: String): String {
        val cleaned = tagOrVersion.trim()
        if (cleaned.isEmpty()) return "v1.0.0"
        val core = cleaned
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .trim()
        return if (core.isNotEmpty()) "v$core" else cleaned
    }

    fun isSafeGitHubUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() || it.isISOControl() }) {
            return false
        }
        return trimmed.startsWith("https://github.com/", ignoreCase = true)
    }

    fun cleanReleaseNotes(rawBody: String, maxChars: Int = 360): String {
        val normalized = rawBody
            .replace("\r\n", "\n")
            .replace(markdownHeaderRegex, "")
            .replace(multiNewlineRegex, "\n\n")
            .trim()
        if (normalized.isEmpty()) {
            return "A newer Naxora Music build is live on GitHub with the latest fixes and improvements."
        }
        return if (normalized.length > maxChars) {
            normalized.take(maxChars).trimEnd() + "…"
        } else {
            normalized
        }
    }

    fun parseReleaseJson(jsonBody: String, fallbackHtmlUrl: String): GitHubReleaseInfo? {
        val trimmed = jsonBody.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val obj = if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                var chosen: JSONObject? = null
                for (i in 0 until arr.length()) {
                    val candidate = arr.optJSONObject(i) ?: continue
                    if (!candidate.optBoolean("draft", false)) {
                        chosen = candidate
                        break
                    }
                }
                chosen ?: return null
            } else {
                val single = JSONObject(trimmed)
                if (single.optBoolean("draft", false)) return null
                single
            }

            val tagName = obj.optString("tag_name").trim()
            if (tagName.isEmpty()) return null

            val title = obj.optString("name").trim().ifEmpty { "Naxora Music $tagName" }
            val rawHtmlUrl = obj.optString("html_url").trim()
            val safeHtmlUrl = if (isSafeGitHubUrl(rawHtmlUrl)) rawHtmlUrl else fallbackHtmlUrl

            var apkUrl: String? = null
            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name").trim()
                    val dlUrl = asset.optString("browser_download_url").trim()
                    if (name.endsWith(".apk", ignoreCase = true) && isSafeGitHubUrl(dlUrl)) {
                        apkUrl = dlUrl
                        break
                    }
                }
            }

            GitHubReleaseInfo(
                tagName = tagName,
                title = title,
                notes = cleanReleaseNotes(obj.optString("body")),
                htmlUrl = safeHtmlUrl,
                apkDownloadUrl = apkUrl,
                publishedAt = obj.optString("published_at").trim().take(10)
            )
        }.getOrNull()
    }
}

/**
 * Checks the configured GitHub repository's Releases API for newer APK builds and
 * hands users off safely to the official GitHub latest release or `.apk` download link.
 */
object GitHubUpdateChecker {

    private const val PREFS_NAME = "webnexus_update_prefs"
    private const val KEY_LAST_CHECK_MS = "last_update_check_ms"
    private const val KEY_DISMISSED_TAG = "dismissed_release_tag"
    private const val AUTO_CHECK_INTERVAL_MS = 30 * 60 * 1000L

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    val owner: String get() = BuildConfig.GITHUB_OWNER.trim()
    val repo: String get() = BuildConfig.GITHUB_REPO.trim()
    val currentVersionName: String get() = BuildConfig.VERSION_NAME.trim().ifEmpty { "1.0.0" }

    val defaultReleasesPageUrl: String
        get() = "https://github.com/$owner/$repo/releases/latest"

    fun shouldRunAutoCheck(context: Context): Boolean {
        if (owner.isEmpty() || repo.isEmpty()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastMs = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        return (System.currentTimeMillis() - lastMs) >= AUTO_CHECK_INTERVAL_MS
    }

    fun isTagDismissed(context: Context, tagName: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_DISMISSED_TAG, null) == tagName
    }

    fun dismissTag(context: Context, tagName: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DISMISSED_TAG, tagName)
            .apply()
    }

    suspend fun checkForUpdate(
        context: Context,
        isManual: Boolean = false
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val fallbackUrl = defaultReleasesPageUrl
        if (owner.isEmpty() || repo.isEmpty()) {
            return@withContext UpdateCheckResult.Error(
                message = "GitHub repository is not configured.",
                fallbackReleasesUrl = fallbackUrl
            )
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!isManual) {
            val lastMs = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
            if ((System.currentTimeMillis() - lastMs) < AUTO_CHECK_INTERVAL_MS) {
                return@withContext UpdateCheckResult.UpToDate(currentVersionName)
            }
        }

        val latestEndpoint = "https://api.github.com/repos/$owner/$repo/releases/latest"
        val listEndpoint = "https://api.github.com/repos/$owner/$repo/releases?per_page=1"

        val release = runCatching {
            val (code, body) = fetchJson(latestEndpoint)
            when {
                code in 200..299 -> GitHubUpdateLogic.parseReleaseJson(body, fallbackUrl)
                code == 404 -> {
                    val (listCode, listBody) = fetchJson(listEndpoint)
                    if (listCode in 200..299) {
                        GitHubUpdateLogic.parseReleaseJson(listBody, fallbackUrl)
                    } else {
                        return@withContext UpdateCheckResult.Error(
                            message = "Could not check GitHub releases right now.",
                            fallbackReleasesUrl = fallbackUrl
                        )
                    }
                }
                code == 403 -> {
                    return@withContext UpdateCheckResult.Error(
                        message = "GitHub check limit reached. Tap to open latest releases.",
                        fallbackReleasesUrl = fallbackUrl
                    )
                }
                else -> {
                    return@withContext UpdateCheckResult.Error(
                        message = "Update check failed (HTTP $code).",
                        fallbackReleasesUrl = fallbackUrl
                    )
                }
            }
        }.getOrElse {
            return@withContext UpdateCheckResult.Error(
                message = "Check internet connection to look for updates.",
                fallbackReleasesUrl = fallbackUrl
            )
        }

        prefs.edit().putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis()).apply()

        if (release == null) {
            return@withContext UpdateCheckResult.UpToDate(currentVersionName)
        }

        if (GitHubUpdateLogic.isNewerRelease(currentVersionName, release.tagName)) {
            UpdateCheckResult.UpdateAvailable(release)
        } else {
            UpdateCheckResult.UpToDate(currentVersionName)
        }
    }

    private fun fetchJson(url: String): Pair<Int, String> {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "NaxoraMusic/$currentVersionName")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            return resp.code to resp.body?.string().orEmpty()
        }
    }

    fun openReleaseUrl(
        context: Context,
        preferredUrl: String,
        fallbackUrl: String = defaultReleasesPageUrl
    ) {
        val target = when {
            GitHubUpdateLogic.isSafeGitHubUrl(preferredUrl) -> preferredUrl.trim()
            GitHubUpdateLogic.isSafeGitHubUrl(fallbackUrl) -> fallbackUrl.trim()
            else -> return
        }
        val opened = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!opened) {
            Toast.makeText(context, "Could not open browser for update link.", Toast.LENGTH_SHORT).show()
        }
    }
}
