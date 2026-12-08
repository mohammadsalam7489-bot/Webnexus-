package com.example.data.network

import android.net.Uri
import android.util.Log
import com.example.model.TrustStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private const val TAG = "LinkVerifier"

data class LinkCheckResult(
    val sanitizedUrl: String?,
    val domain: String,
    val isReachable: Boolean,
    val httpCode: Int?,
    val status: TrustStatus
)

class LinkVerifier {
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3500, TimeUnit.MILLISECONDS)
            .readTimeout(3500, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun sanitizeHttpsUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return null
        val withScheme = when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.substring(7)
            trimmed.contains("://") -> return null
            else -> "https://$trimmed"
        }
        val uri = runCatching { Uri.parse(withScheme) }.getOrNull() ?: return null
        val host = uri.host?.lowercase()?.trim() ?: return null
        if (host.isBlank() || !host.contains('.')) return null
        if (host == "localhost" || host.startsWith("127.") || host.startsWith("10.") ||
            host.startsWith("192.168.") || host.endsWith(".local")
        ) {
            return null
        }
        // Reject obvious placeholder domains
        if (host == "example.com" || host == "example.org" || host.endsWith(".example")) {
            return null
        }
        return uri.toString()
    }

    fun extractDomain(url: String): String {
        val host = runCatching { Uri.parse(url).host }.getOrNull().orEmpty().lowercase()
        return host.removePrefix("www.")
    }

    suspend fun verifyLiveReachability(rawUrl: String): LinkCheckResult = withContext(Dispatchers.IO) {
        val cleanUrl = sanitizeHttpsUrl(rawUrl)
            ?: return@withContext LinkCheckResult(
                sanitizedUrl = null,
                domain = "",
                isReachable = false,
                httpCode = null,
                status = TrustStatus.UNVERIFIED
            )
        val domain = extractDomain(cleanUrl)

        val code = performHeadOrGet(cleanUrl)
        // 2xx, 3xx, or 403/405 (many legitimate sites like Cloudflare-protected portals return 403 to bots on HEAD)
        val reachable = code != null && (code in 200..399 || code == 403 || code == 405)
        LinkCheckResult(
            sanitizedUrl = cleanUrl,
            domain = domain,
            isReachable = reachable,
            httpCode = code,
            status = if (reachable) TrustStatus.AI_DISCOVERED_REACHABLE else TrustStatus.UNVERIFIED
        )
    }

    private fun performHeadOrGet(url: String): Int? {
        return try {
            val headRequest = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) WebNexusLinkChecker/1.0")
                .build()
            client.newCall(headRequest).execute().use { resp ->
                if (resp.code == 405 || resp.code == 501) {
                    val getRequest = Request.Builder()
                        .url(url)
                        .get()
                        .header("Range", "bytes=0-0")
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) WebNexusLinkChecker/1.0")
                        .build()
                    client.newCall(getRequest).execute().use { getResp ->
                        getResp.code
                    }
                } else {
                    resp.code
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Link check failed for $url: ${e.message}")
            null
        }
    }
}
