package com.example.data.music

import com.example.model.MusicTrack
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class LyricSongHint(
    val title: String,
    val artist: String,
    val source: String = "ai",
    val confidence: Int = 80
)

/**
 * Pure JVM-testable decision & scoring engine for Spotify/YouTube-style
 * lyric-line search (e.g., "pal pal jeena muhal", "jo tu mera humdard hai",
 * "woh lamhe woh baatein", or Hinglish typos).
 */
object LyricMatchLogic {

    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")
    private val multiSpaceRegex = Regex("\\s+")
    private val fillerTokens = setOf(
        "song", "songs", "gana", "gaana", "full", "official", "video", "audio",
        "lyrics", "lyric", "line", "music", "mp3", "hd", "new", "latest", "best",
        "by", "from", "the", "a", "an"
    )

    fun normalizeTokens(text: String): List<String> {
        return text.lowercase()
            .replace(nonWordRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
            .split(" ")
            .filter { it.length >= 2 && it !in fillerTokens }
    }

    fun looksLikeLyricPhrase(query: String): Boolean {
        val tokens = normalizeTokens(query)
        val cleanLen = query.trim().length
        return tokens.size >= 3 || (tokens.size >= 2 && cleanLen >= 16)
    }

    /**
     * Measures how strongly the best direct catalog hit actually matches the user's
     * words in title/artist/album. Returns 0f..1f.
     */
    fun bestTitleArtistCoverage(query: String, directTracks: List<MusicTrack>): Float {
        val qTokens = normalizeTokens(query)
        if (qTokens.isEmpty() || directTracks.isEmpty()) return 0f
        val qJoined = qTokens.joinToString(" ")

        return directTracks.take(5).maxOf { track ->
            val titleNorm = track.title.lowercase()
                .replace(nonWordRegex, " ")
                .replace(multiSpaceRegex, " ")
                .trim()
            val artistNorm = track.artist.lowercase()
                .replace(nonWordRegex, " ")
                .replace(multiSpaceRegex, " ")
                .trim()
            val hay = "$titleNorm $artistNorm ${track.album.lowercase()}"
            val hayWords = hay.split(multiSpaceRegex).toSet()

            if (titleNorm == qJoined || titleNorm.startsWith("$qJoined ") || " $qJoined " in " $titleNorm ") {
                1.0f
            } else if (artistNorm.isNotBlank() && (artistNorm == qJoined || qJoined in artistNorm)) {
                0.98f
            } else {
                val matched = qTokens.count { qt ->
                    qt in hayWords || hayWords.any { hw ->
                        hw.length >= 4 && qt.length >= 4 && (hw.startsWith(qt) || qt.startsWith(hw))
                    }
                }
                matched.toFloat() / qTokens.size.toFloat()
            }
        }
    }

    /**
     * Decides when to invoke the dual-engine Lyric-to-Song Resolver:
     * - Zero direct hits -> ALWAYS resolve (catches typos & lyric lines).
     * - Multi-word query whose best direct title/artist hit misses words -> resolve!
     * - 4+ word query whose top track title doesn't literally contain the phrase -> resolve!
     * Single-word exact title searches (e.g. "Sahiba", "Kesariya") skip with 0ms delay.
     */
    fun needsLyricResolution(query: String, directTracks: List<MusicTrack>): Boolean {
        val tokens = normalizeTokens(query)
        if (tokens.isEmpty()) return false
        if (directTracks.isEmpty()) return true
        val coverage = bestTitleArtistCoverage(query, directTracks)
        if (tokens.size >= 2 && coverage < 0.78f) return true
        if (tokens.size >= 4) {
            val qJoined = tokens.joinToString(" ")
            val exactPhraseInTopTitle = directTracks.take(3).any { track ->
                val cleanTitle = TrackFilterLogic.canonicalTitleKey(track.title)
                cleanTitle.isNotBlank() && (
                    qJoined in cleanTitle ||
                        (cleanTitle.length >= (qJoined.length * 0.75).toInt() && cleanTitle in qJoined)
                    )
            }
            if (!exactPhraseInTopTitle) return true
        }
        if (tokens.size == 1 && tokens[0].length >= 4 && coverage < 0.6f) {
            return true
        }
        return false
    }

    /**
     * Scores an LRCLIB candidate by how strongly its actual lyrics (or title)
     * match the user's searched phrase.
     */
    fun scoreLrclibLyricHit(
        query: String,
        trackName: String,
        artistName: String,
        lyricsText: String
    ): Int {
        val qTokens = normalizeTokens(query)
        if (qTokens.isEmpty() || trackName.isBlank()) return 0
        val qPhrase = qTokens.joinToString(" ")
        val hayLyrics = lyricsText.lowercase()
            .replace(nonWordRegex, " ")
            .replace(multiSpaceRegex, " ")
        val hayTitleArtist = "$trackName $artistName".lowercase()
            .replace(nonWordRegex, " ")
            .replace(multiSpaceRegex, " ")
        val hayWords = "$hayLyrics $hayTitleArtist".split(" ").filter { it.isNotBlank() }.toSet()

        var score = 0
        if (qPhrase.length >= 5 && qPhrase in hayLyrics) score += 520
        if (qPhrase.length >= 4 && qPhrase in hayTitleArtist) score += 340

        // Consecutive bigram match rewards real lyric phrases over scattered words
        var bigramHits = 0
        for (i in 0 until qTokens.size - 1) {
            val bigram = "${qTokens[i]} ${qTokens[i + 1]}"
            if (bigram in hayLyrics || bigram in hayTitleArtist) {
                bigramHits++
            }
        }
        score += bigramHits * 110

        val tokenHits = qTokens.count { it in hayWords }
        score += ((tokenHits.toFloat() / qTokens.size.toFloat()) * 220f).toInt()

        // Require meaningful lyric/title evidence so random unrelated tracks are ignored
        return if (tokenHits == qTokens.size || (qTokens.size >= 3 && tokenHits >= qTokens.size - 1 && score >= 280)) {
            score
        } else {
            0
        }
    }

    fun parseAiHintsJson(rawJson: String): List<LyricSongHint> {
        val cleaned = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        if (cleaned.isBlank()) return emptyList()
        return runCatching {
            val obj = JSONObject(cleaned)
            val arr = obj.optJSONArray("matches") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    val artist = item.optString("artist").trim()
                    val confidence = item.optInt("confidence", 75).coerceIn(0, 100)
                    if (title.length >= 2 && confidence >= 40) {
                        add(
                            LyricSongHint(
                                title = title,
                                artist = artist,
                                source = "ai",
                                confidence = confidence
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun mergeAndDedupeHints(
        aiHints: List<LyricSongHint>,
        lrclibHints: List<LyricSongHint>
    ): List<LyricSongHint> {
        val byKey = linkedMapOf<String, LyricSongHint>()
        fun upsert(hint: LyricSongHint) {
            val key = TrackFilterLogic.canonicalTitleArtistKey(hint.title, hint.artist)
            if (key.isBlank()) return
            val existing = byKey[key]
            if (existing == null) {
                byKey[key] = hint
            } else {
                // Boost hints confirmed by both Gemini lyric memory AND real LRCLIB index
                val combinedSource = if (existing.source != hint.source) "both" else existing.source
                val boosted = maxOf(existing.confidence, hint.confidence) +
                    if (combinedSource == "both") 20 else 0
                byKey[key] = existing.copy(
                    artist = existing.artist.ifBlank { hint.artist },
                    source = combinedSource,
                    confidence = boosted.coerceAtMost(120)
                )
            }
        }
        aiHints.forEach(::upsert)
        lrclibHints.forEach(::upsert)
        return byKey.values
            .sortedByDescending { it.confidence }
            .take(4)
    }
}

/**
 * Dual-engine Spotify/YouTube-style Lyric-to-Song Resolver:
 * 1) Firebase AI (`gemini-3.5-flash-lite`, ThinkingLevel.MINIMAL) identifies songs
 *    from Hindi, Hinglish, Punjabi, Bhojpuri, South, Urdu, or English lyrics & typos.
 * 2) Keyless LRCLIB public lyrics REST API verifies exact lyric-line hits in parallel.
 */
object LyricSongResolver {

    private const val CACHE_TTL_MS = 15 * 60 * 1000L
    private val cache = ConcurrentHashMap<String, Pair<List<LyricSongHint>, Long>>()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(4, TimeUnit.SECONDS)
            .build()
    }

    private val lyricSchema = Schema.obj(
        properties = mapOf(
            "matches" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Exact official song title"),
                        "artist" to Schema.string("Primary singer name"),
                        "confidence" to Schema.integer("0-100 match confidence")
                    ),
                    optionalProperties = emptyList()
                ),
                description = "Top 1-3 real songs whose lyrics, chorus, or misspelled title match the query"
            )
        ),
        optionalProperties = emptyList()
    )

    private val lyricModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = lyricSchema
                maxOutputTokens = 512
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    """
                    You are a lightning-fast music lyric identifier for Indian & global songs (Bollywood, Hindi, Hinglish, Punjabi, Bhojpuri, Tamil, Telugu, Urdu, Indie, English).
                    Given a user's search query — which may be a middle lyric line, chorus, humming phrase, phonetic spelling, or Hinglish typo — return the 1-3 most likely REAL official songs (exact song title + primary singer).
                    Only include songs you genuinely recognize with confidence >= 55. If unsure, return an empty matches array.
                    """.trimIndent()
                )
            }
        )
    }

    suspend fun resolveSongHints(query: String): List<LyricSongHint> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 3) return@withContext emptyList()
        val cacheKey = clean.lowercase()
        val now = System.currentTimeMillis()
        cache[cacheKey]?.let { (cached, ts) ->
            if (now - ts < CACHE_TTL_MS) return@withContext cached
        }

        val resolved = coroutineScope {
            val aiDeferred = async {
                withTimeoutOrNull(4_000L) {
                    runCatching {
                        val resp = lyricModel.generateContent(
                            content {
                                text("Identify the exact song(s) matching this lyric line or search phrase: \"$clean\"")
                            }
                        )
                        LyricMatchLogic.parseAiHintsJson(resp.text.orEmpty())
                    }.getOrDefault(emptyList())
                }.orEmpty()
            }
            val lrclibDeferred = async {
                withTimeoutOrNull(3_200L) {
                    queryLrclibByLyrics(clean)
                }.orEmpty()
            }
            LyricMatchLogic.mergeAndDedupeHints(
                aiHints = aiDeferred.await(),
                lrclibHints = lrclibDeferred.await()
            )
        }

        if (resolved.isNotEmpty()) {
            if (cache.size > 60) cache.clear()
            cache[cacheKey] = resolved to System.currentTimeMillis()
        }
        resolved
    }

    private fun queryLrclibByLyrics(query: String): List<LyricSongHint> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val req = Request.Builder()
            .url("https://lrclib.net/api/search?q=$encoded")
            .header("User-Agent", "NaxoraMusic/1.0")
            .build()
        return runCatching {
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()
                val arr = JSONArray(body)
                val scored = mutableListOf<Pair<Int, LyricSongHint>>()
                for (i in 0 until minOf(arr.length(), 10)) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val trackName = obj.optString("trackName").trim()
                    val artistName = obj.optString("artistName").trim()
                    val plain = obj.optString("plainLyrics").takeIf { it != "null" }.orEmpty()
                    val synced = obj.optString("syncedLyrics").takeIf { it != "null" }.orEmpty()
                    val score = LyricMatchLogic.scoreLrclibLyricHit(
                        query = query,
                        trackName = trackName,
                        artistName = artistName,
                        lyricsText = plain.ifBlank { synced }
                    )
                    if (score > 0) {
                        val conf = (55 + (score / 18)).coerceIn(55, 96)
                        scored += score to LyricSongHint(
                            title = trackName,
                            artist = artistName,
                            source = "lrclib",
                            confidence = conf
                        )
                    }
                }
                scored.sortedByDescending { it.first }
                    .map { it.second }
                    .take(3)
            }
        }.getOrDefault(emptyList())
    }
}
