package com.example.data.music

import com.example.model.MusicTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class LrcLine(
    val timestampMs: Long,
    val text: String
)

sealed interface LyricsLookupState {
    data object Idle : LyricsLookupState
    data class Loading(val trackTitle: String) : LyricsLookupState
    data class Success(
        val trackTitle: String,
        val artistName: String,
        val syncedLines: List<LrcLine>,
        val plainLyrics: String,
        val isSynced: Boolean
    ) : LyricsLookupState
    data class Empty(val message: String) : LyricsLookupState
}

/**
 * Pure JVM-testable LRC timestamp & track-title normalization logic.
 */
object LrcLyricsParser {

    private val TIMESTAMP_REGEX = Regex("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]")

    fun cleanTrackTitleForLyrics(rawTitle: String): String {
        return rawTitle
            .replace(Regex("\\((?:From|Feat\\.?|ft\\.?|Official|Audio|Video|Lyrics|Remix|Slowed|Reverb)[^)]*\\)", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\[(?:Official|Lyrics|Audio|Video|Full)[^]]*]", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+-\\s+(?:From|Remix|Slowed|Lofi|Lo-Fi).*$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { rawTitle.trim() }
    }

    fun cleanArtistForLyrics(rawArtist: String): String {
        return MusicTasteLogic.primaryArtistName(rawArtist).ifBlank { rawArtist.trim() }
    }

    fun parseLrc(rawLrc: String?): List<LrcLine> {
        if (rawLrc.isNullOrBlank()) return emptyList()
        val parsed = mutableListOf<LrcLine>()
        rawLrc.lineSequence().forEach { line ->
            val matches = TIMESTAMP_REGEX.findAll(line).toList()
            if (matches.isEmpty()) return@forEach
            val textContent = line.replace(TIMESTAMP_REGEX, "").trim()
            if (textContent.isBlank()) return@forEach
            matches.forEach { m ->
                val mins = m.groupValues[1].toLongOrNull() ?: 0L
                val secs = m.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = m.groupValues.getOrNull(3).orEmpty()
                val millis = when (fracRaw.length) {
                    0 -> 0L
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    else -> fracRaw.take(3).toLongOrNull() ?: 0L
                }
                val totalMs = mins * 60_000L + secs * 1_000L + millis
                parsed += LrcLine(timestampMs = totalMs, text = textContent)
            }
        }
        return parsed.sortedBy { it.timestampMs }
    }

    fun activeLineIndex(lines: List<LrcLine>, positionMs: Long): Int =
        activeLineIndex(lines = lines, positionMs = positionMs, offsetMs = 0L)

    fun activeLineIndex(lines: List<LrcLine>, positionMs: Long, offsetMs: Long): Int {
        if (lines.isEmpty()) return -1
        val adjustedMs = (positionMs + offsetMs).coerceAtLeast(0L)
        var active = 0
        for (i in lines.indices) {
            if (lines[i].timestampMs <= adjustedMs + 180L) {
                active = i
            } else {
                break
            }
        }
        return active
    }

    private val UNWANTED_VERSION_REGEX = Regex(
        "\\b(sped\\s*up|slowed|reverb|nightcore|8d|lofi|lo-fi|karaoke|instrumental|cover|live|acoustic|remix)\\b",
        RegexOption.IGNORE_CASE
    )

    fun scoreLyricsCandidate(
        candidateTitle: String,
        candidateArtist: String,
        candidateDurationSec: Double,
        isSynced: Boolean,
        targetTitle: String,
        targetArtist: String,
        targetDurationMs: Long
    ): Int {
        var score = 0
        if (isSynced) score += 1000

        val normTargetTitle = cleanTrackTitleForLyrics(targetTitle).lowercase()
        val normCandTitle = cleanTrackTitleForLyrics(candidateTitle).lowercase()
        if (normCandTitle == normTargetTitle) {
            score += 260
        } else if (normTargetTitle in normCandTitle || normCandTitle in normTargetTitle) {
            score += 140
        }

        val normTargetArtist = cleanArtistForLyrics(targetArtist).lowercase()
        val normCandArtist = candidateArtist.trim().lowercase()
        if (normTargetArtist.isNotBlank() &&
            (normTargetArtist in normCandArtist || normCandArtist in normTargetArtist)
        ) {
            score += 220
        }

        val targetWantVariant = UNWANTED_VERSION_REGEX.containsMatchIn(targetTitle)
        if (!targetWantVariant && UNWANTED_VERSION_REGEX.containsMatchIn(candidateTitle)) {
            score -= 420
        }

        val targetSec = targetDurationMs / 1000.0
        if (targetSec > 10.0 && candidateDurationSec > 10.0) {
            val delta = kotlin.math.abs(candidateDurationSec - targetSec)
            score += when {
                delta <= 2.5 -> 500
                delta <= 5.0 -> 360
                delta <= 9.0 -> 200
                delta <= 16.0 -> 40
                else -> -550
            }
        }
        return score
    }
}

/**
 * Fetches live synchronized (LRC) & plain lyrics from zero-key LRCLIB public REST API,
 * ranking candidates by exact duration alignment & artist match so timestamps stay locked in sync.
 */
object MusicLyricsService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(9, TimeUnit.SECONDS)
            .build()
    }

    private val cache = mutableMapOf<String, LyricsLookupState.Success>()

    suspend fun fetchLyrics(track: MusicTrack): LyricsLookupState = withContext(Dispatchers.IO) {
        if (track.isLiveRadio) {
            return@withContext LyricsLookupState.Empty("Lyrics are not available for live radio streams.")
        }
        cache[track.id]?.let { return@withContext it }

        val cleanTitle = LrcLyricsParser.cleanTrackTitleForLyrics(track.title)
        val cleanArtist = LrcLyricsParser.cleanArtistForLyrics(track.artist)

        val candidates = mutableListOf<Pair<Int, LyricsLookupState.Success>>()

        // 1) Exact lookup (accept immediately only if synced & duration-compatible)
        val exactUrl = buildString {
            append("https://lrclib.net/api/get?track_name=")
            append(URLEncoder.encode(cleanTitle, "UTF-8"))
            if (cleanArtist.isNotBlank()) {
                append("&artist_name=")
                append(URLEncoder.encode(cleanArtist, "UTF-8"))
            }
            if (track.durationMillis > 10_000L) {
                append("&duration=")
                append((track.durationMillis / 1000L).toInt())
            }
        }
        val exactObj = executeJsonObject(exactUrl)
        parseLrclibCandidate(exactObj, track)?.let { scored ->
            if (scored.second.isSynced && scored.first >= 1200) {
                cache[track.id] = scored.second
                return@withContext scored.second
            }
            candidates += scored
        }

        // 2) Flexible search ranking ALL hits by duration delta + artist + synced availability
        val qUrl = "https://lrclib.net/api/search?q=" + URLEncoder.encode("$cleanTitle $cleanArtist".trim(), "UTF-8")
        val searchArr = executeJsonArray(qUrl)
        if (searchArr != null) {
            for (i in 0 until minOf(searchArr.length(), 12)) {
                val obj = searchArr.optJSONObject(i) ?: continue
                parseLrclibCandidate(obj, track)?.let { candidates += it }
            }
        }

        // 3) Title-only retry if Bollywood/Punjabi artist tags differed or no synced hit found yet
        val hasStrongSynced = candidates.any { it.second.isSynced && it.first >= 1100 }
        if (!hasStrongSynced && cleanTitle != "$cleanTitle $cleanArtist".trim()) {
            val titleOnlyUrl = "https://lrclib.net/api/search?q=" + URLEncoder.encode(cleanTitle, "UTF-8")
            val arr2 = executeJsonArray(titleOnlyUrl)
            if (arr2 != null) {
                for (i in 0 until minOf(arr2.length(), 10)) {
                    val obj = arr2.optJSONObject(i) ?: continue
                    parseLrclibCandidate(obj, track)?.let { candidates += it }
                }
            }
        }

        val winner = candidates.maxByOrNull { it.first }?.second
        if (winner != null) {
            cache[track.id] = winner
            return@withContext winner
        }

        LyricsLookupState.Empty("Couldn't find lyrics for \"${track.title}\" right now.")
    }

    private fun parseLrclibCandidate(obj: JSONObject?, track: MusicTrack): Pair<Int, LyricsLookupState.Success>? {
        if (obj == null) return null
        val syncedRaw = obj.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
        val plainRaw = obj.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
        val parsedSynced = LrcLyricsParser.parseLrc(syncedRaw)
        val effectivePlain = plainRaw
            ?: parsedSynced.joinToString("\n") { it.text }.takeIf { it.isNotBlank() }
            ?: return null

        val candTitle = obj.optString("trackName").ifBlank { track.title }
        val candArtist = obj.optString("artistName").ifBlank { track.artist }
        val candDurSec = obj.optDouble("duration", 0.0)
        val isSynced = parsedSynced.isNotEmpty()

        val score = LrcLyricsParser.scoreLyricsCandidate(
            candidateTitle = candTitle,
            candidateArtist = candArtist,
            candidateDurationSec = candDurSec,
            isSynced = isSynced,
            targetTitle = track.title,
            targetArtist = track.artist,
            targetDurationMs = track.durationMillis
        )

        return score to LyricsLookupState.Success(
            trackTitle = candTitle,
            artistName = candArtist,
            syncedLines = parsedSynced,
            plainLyrics = effectivePlain,
            isSynced = isSynced
        )
    }

    private fun executeJsonObject(url: String): JSONObject? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) null else JSONObject(body)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun executeJsonArray(url: String): JSONArray? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "NaxoraMusic/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) null else JSONArray(body)
            }
        } catch (_: Exception) {
            null
        }
    }
}
