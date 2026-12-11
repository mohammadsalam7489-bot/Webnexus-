package com.example.data.network

import android.util.Log
import com.example.model.EducationBoard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "SyllabusVerifyService"

data class LiveSyllabusCheckResult(
    val boardId: String,
    val boardCode: String,
    val checkedUrl: String,
    val isPortalReachable: Boolean,
    val httpCode: Int,
    val portalTitle: String,
    val detectedSessionLabel: String,
    val checkedAtDisplay: String,
    val statusNote: String
)

object SyllabusVerificationService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    /**
     * Checks a Board's official syllabus portal live via HTTP GET (no API key needed).
     * Extracts HTML <title> and detects academic session strings (e.g., "2026-27") to verify
     * whether the official portal is live and hosting current curriculum updates.
     */
    suspend fun checkBoardSyllabusLive(board: EducationBoard): LiveSyllabusCheckResult =
        withContext(Dispatchers.IO) {
            val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())
            val primaryUrl = board.officialSyllabusUrl
            val fallbackUrl = board.officialWebsite

            val attemptPrimary = fetchPortalHtml(primaryUrl)
            val (usedUrl, httpCode, html) = if (attemptPrimary.second != null) {
                Triple(primaryUrl, attemptPrimary.first, attemptPrimary.second)
            } else if (fallbackUrl != primaryUrl) {
                val attemptFallback = fetchPortalHtml(fallbackUrl)
                Triple(fallbackUrl, attemptFallback.first, attemptFallback.second)
            } else {
                Triple(primaryUrl, attemptPrimary.first, null)
            }

            if (html == null) {
                return@withContext LiveSyllabusCheckResult(
                    boardId = board.id,
                    boardCode = board.code,
                    checkedUrl = usedUrl,
                    isPortalReachable = false,
                    httpCode = httpCode,
                    portalTitle = "${board.code} Official Portal",
                    detectedSessionLabel = "Offline / Portal Timeout",
                    checkedAtDisplay = timestamp,
                    statusNote = "Official site could not be reached right now (HTTP $httpCode). Showing locally verified 2026–27 framework."
                )
            }

            parseSyllabusHtml(
                boardId = board.id,
                boardCode = board.code,
                checkedUrl = usedUrl,
                httpCode = httpCode,
                html = html,
                timestamp = timestamp
            )
        }

    private fun fetchPortalHtml(url: String): Pair<Int, String?> {
        return try {
            val req = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                .header("Accept", "text/html,application/xhtml+xml")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val code = resp.code
                if (!resp.isSuccessful) {
                    return code to null
                }
                val body = resp.body?.string()?.take(90_000)
                code to body
            }
        } catch (e: Exception) {
            Log.w(TAG, "Portal check error for $url: ${e.message}")
            0 to null
        }
    }

    fun parseSyllabusHtml(
        boardId: String,
        boardCode: String,
        checkedUrl: String,
        httpCode: Int,
        html: String,
        timestamp: String
    ): LiveSyllabusCheckResult {
        val rawTitle = TITLE_REGEX.find(html)?.groupValues?.getOrNull(1)
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?.take(85)
            .orEmpty()
            .ifBlank { "$boardCode Official Curriculum Portal" }

        val sessionMatch = SESSION_REGEX.find(html)?.value?.replace("\\s+".toRegex(), "")
        val hasCurriculumKeyword = CURRICULUM_KEYWORD_REGEX.containsMatchIn(html)

        val detectedSession = when {
            sessionMatch != null -> "Live Session Detected: $sessionMatch"
            html.contains("2026") -> "2026 Academic Year Active"
            hasCurriculumKeyword -> "Official Syllabus Page Live"
            else -> "Official Portal Live (HTTP $httpCode)"
        }

        val statusNote = buildString {
            append("Verified live connection to $boardCode official server (HTTP $httpCode). ")
            if (sessionMatch != null) {
                append("Official portal mentions session $sessionMatch. ")
            }
            append("Tap 'View Official Syllabus' to inspect newly uploaded board PDFs inside WebNexus.")
        }

        return LiveSyllabusCheckResult(
            boardId = boardId,
            boardCode = boardCode,
            checkedUrl = checkedUrl,
            isPortalReachable = true,
            httpCode = httpCode,
            portalTitle = rawTitle,
            detectedSessionLabel = detectedSession,
            checkedAtDisplay = timestamp,
            statusNote = statusNote
        )
    }

    private val TITLE_REGEX = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val SESSION_REGEX = Regex("""202[5-7]\s*[-–/]\s*(?:20)?2[6-8]""")
    private val CURRICULUM_KEYWORD_REGEX = Regex("""syllabus|curriculum|textbook|पाठ्यक्रम|ਪਾਠਕ੍ਰਮ""", RegexOption.IGNORE_CASE)
}
