package com.example.data.music

import android.content.Context
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson

data class BlockedTrackEntry(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String? = null,
    val language: String = "",
    val mood: String = MusicMood.ALL.name,
    val blockedAtMs: Long = System.currentTimeMillis()
) {
    val canonicalKey: String
        get() = TrackFilterLogic.canonicalTitleArtistKey(title, artist)
}

/**
 * Pure JVM-testable filtering, canonical title deduplication, and
 * same-language / same-mood queue ranking used across Search, Home,
 * Playlists, Auto-Play Radio, and Naxora Voice Assistant.
 */
object TrackFilterLogic {

    private val parentheticalNoiseRegex = Regex("\\([^)]*\\)|\\[[^\\]]*\\]|\\{[^}]*\\}")
    private val splitSuffixRegex = Regex("\\s[-–—|:]\\s.*$")
    private val featuringRegex = Regex("\\b(feat\\.?|ft\\.?|featuring)\\b.*$", RegexOption.IGNORE_CASE)
    private val versionNoiseRegex = Regex(
        "\\b(official|video|audio|lyrics?|lyrical|full\\s*song|hd|4k|8d|mp3|lofi|lo-fi|slowed|reverb|sped\\s*up|speed\\s*up|nightcore|remix|unplugged|acoustic|mashup|version|cover|live|instrumental|reprise|female|male|sad\\s+version|dj|mix|extended|radio\\s+edit|from|movie|film|ost|theme|soundtrack)\\b",
        RegexOption.IGNORE_CASE
    )
    private val nonWordRegex = Regex("[^\\p{L}\\p{N}\\s]")
    private val multiSpaceRegex = Regex("\\s+")

    private val genericLanguageTokens = setOf(
        "", "full audio", "open audio", "mp3", "online music", "unknown", "audio", "music", "all"
    )

    private val knownLanguageAliases = listOf(
        "bhojpuri" to "bhojpuri",
        "punjabi" to "punjabi",
        "haryanvi" to "haryanvi",
        "hindi" to "hindi",
        "bollywood" to "hindi",
        "urdu" to "hindi",
        "tamil" to "tamil",
        "kollywood" to "tamil",
        "telugu" to "telugu",
        "tollywood" to "telugu",
        "malayalam" to "malayalam",
        "kannada" to "kannada",
        "bengali" to "bengali",
        "bangla" to "bengali",
        "marathi" to "marathi",
        "gujarati" to "gujarati",
        "rajasthani" to "rajasthani",
        "assamese" to "assamese",
        "odia" to "odia",
        "english" to "english",
        "spanish" to "spanish",
        "korean" to "korean",
        "k-pop" to "korean",
        "kpop" to "korean",
        "japanese" to "japanese"
    )

    /**
     * Collapses different uploads, covers, remixes, slowed/lofi edits, or film tags
     * of the same song title into one canonical key so duplicate same-name songs
     * never play back-to-back.
     */
    fun canonicalTitleKey(title: String): String {
        val raw = title.trim().lowercase()
        if (raw.isBlank()) return ""
        var cleaned = raw
            .replace(parentheticalNoiseRegex, " ")
            .replace(splitSuffixRegex, "")
            .replace(featuringRegex, " ")
            .replace(versionNoiseRegex, " ")
            .replace(nonWordRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
        if (cleaned.length < 2) {
            cleaned = raw
                .replace(parentheticalNoiseRegex, " ")
                .replace(nonWordRegex, " ")
                .replace(multiSpaceRegex, " ")
                .trim()
        }
        return cleaned.ifBlank { raw }
    }

    /**
     * Canonical title + primary artist key used to block a song across different
     * backend IDs/mirrors (e.g., JioSaavn vs YT Audio).
     */
    fun canonicalTitleArtistKey(title: String, artist: String): String {
        val tKey = canonicalTitleKey(title)
        val primaryArtist = artist.lowercase()
            .split(",", "&", "feat.", "ft.", "|")
            .firstOrNull()
            .orEmpty()
            .replace(nonWordRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
        return if (primaryArtist.isNotBlank() &&
            primaryArtist != "featured artist" &&
            primaryArtist != "youtube music audio" &&
            primaryArtist != "unknown artist"
        ) {
            "$tKey|$primaryArtist"
        } else {
            tKey
        }
    }

    fun isBlocked(
        track: MusicTrack,
        blockedIds: Set<String>,
        blockedKeys: Set<String>
    ): Boolean {
        if (blockedIds.isEmpty() && blockedKeys.isEmpty()) return false
        if (track.id in blockedIds) return true
        val key = canonicalTitleArtistKey(track.title, track.artist)
        return key.isNotBlank() && key in blockedKeys
    }

    fun filterOutBlocked(
        tracks: List<MusicTrack>,
        blockedIds: Set<String>,
        blockedKeys: Set<String>
    ): List<MusicTrack> {
        if (blockedIds.isEmpty() && blockedKeys.isEmpty()) return tracks
        return tracks.filterNot { isBlocked(it, blockedIds, blockedKeys) }
    }

    /**
     * Removes duplicate songs sharing the same canonical title (even when uploaded
     * by different channels or with different artists/tags like Remix, Slowed, Lofi).
     */
    fun deduplicateBySongTitle(tracks: List<MusicTrack>): List<MusicTrack> {
        if (tracks.size <= 1) return tracks
        val seenTitles = mutableSetOf<String>()
        val result = mutableListOf<MusicTrack>()
        for (track in tracks) {
            if (track.isLiveRadio) {
                result += track
                continue
            }
            val key = canonicalTitleKey(track.title)
            if (key.isBlank() || seenTitles.add(key)) {
                result += track
            }
        }
        return result
    }

    fun normalizeLanguageBucket(raw: String): String {
        val clean = raw.trim().lowercase()
        if (clean in genericLanguageTokens) return ""
        for ((token, bucket) in knownLanguageAliases) {
            if (clean == token || token in clean) return bucket
        }
        return clean
    }

    fun detectLanguageBucket(track: MusicTrack): String {
        val explicit = normalizeLanguageBucket(track.language)
        if (explicit.isNotBlank()) return explicit
        val hintText = "${track.title} ${track.artist} ${track.album}".lowercase()
        for ((token, bucket) in knownLanguageAliases) {
            if (Regex("\\b${Regex.escape(token)}\\b").containsMatchIn(hintText)) {
                return bucket
            }
        }
        return when (track.mood) {
            MusicMood.BHOJPURI -> "bhojpuri"
            MusicMood.PUNJABI -> "punjabi"
            MusicMood.SOUTH -> "south"
            MusicMood.BOLLYWOOD -> "hindi"
            MusicMood.ENGLISH_POP -> "english"
            else -> ""
        }
    }

    private val titleStopwords = setOf(
        "o", "oh", "a", "an", "the", "my", "to", "of", "in", "on", "at", "for", "with", "by", "from", "and", "or",
        "aye", "ai", "aa", "mere", "meri", "mera", "tera", "teri", "tere", "tu", "tum", "tujhe", "tujh", "mujhe",
        "re", "ve", "ye", "yeh", "wo", "woh", "hai", "hain", "ho", "ki", "ke", "ka", "na", "nahi", "se", "pe",
        "mein", "main", "hum", "humne", "ya", "bhi", "ek", "do", "dil", "pyar", "pyaar", "ishq", "love", "song",
        "songs", "gana", "gaana", "part", "pt", "vol", "chapter", "title", "track", "new", "old", "hit", "hits",
        "sad", "romantic", "club", "dj", "mix", "slow", "fast", "female", "male", "version", "reprise", "original"
    )

    private fun extractDistinctiveTokens(title: String): List<String> {
        val canonical = canonicalTitleKey(title)
        if (canonical.isBlank()) return emptyList()
        val words = canonical.split(multiSpaceRegex).filter { it.isNotBlank() }
        val distinctive = words.filter { it.length >= 3 && it !in titleStopwords }
        return if (distinctive.isNotEmpty()) distinctive else words.filter { it.length >= 2 }
    }

    private fun collapseRepeatedLetters(word: String): String {
        if (word.length <= 2) return word
        return buildString(word.length) {
            var prev = '\u0000'
            for (ch in word) {
                if (ch != prev) {
                    append(ch)
                    prev = ch
                }
            }
        }
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in a.indices) {
            curr[0] = i + 1
            for (j in b.indices) {
                val cost = if (a[i] == b[j]) 0 else 1
                curr[j + 1] = minOf(
                    curr[j] + 1,
                    prev[j + 1] + 1,
                    prev[j] + cost
                )
            }
            System.arraycopy(curr, 0, prev, 0, prev.size)
        }
        return prev[b.length]
    }

    private fun wordsSoundSimilar(a: String, b: String): Boolean {
        if (a == b) return true
        val ca = collapseRepeatedLetters(a)
        val cb = collapseRepeatedLetters(b)
        if (ca == cb) return true
        val minLen = minOf(ca.length, cb.length)
        val maxLen = maxOf(ca.length, cb.length)
        if (minLen < 4) return false
        // Reject only when edit distance is tiny relative to length (e.g., sahiba vs saahiba/sahib)
        val dist = levenshteinDistance(ca, cb)
        return (dist <= 1 && minLen >= 5) || (dist.toFloat() / maxLen.toFloat() <= 0.22f && maxLen >= 6)
    }

    /**
     * Spotify-grade check returning true when two song titles are too similar to play
     * back-to-back in Up-Next / Radio (e.g., "Sahiba" vs "O Sahiba", "Sahiba Aye Ghar",
     * "Saahiba", "Mere Sahiba", "Tum Hi Ho" vs "Tum Hi Ho Sad Version").
     */
    fun titlesAreTooSimilar(first: String, second: String): Boolean {
        val k1 = canonicalTitleKey(first)
        val k2 = canonicalTitleKey(second)
        if (k1.isBlank() || k2.isBlank()) return false
        if (k1 == k2) return true

        // 1) Whole canonical title similarity (catches spelling tweaks like Sahiba / Saahiba / Sahibaa)
        val c1 = collapseRepeatedLetters(k1.replace(" ", ""))
        val c2 = collapseRepeatedLetters(k2.replace(" ", ""))
        if (c1 == c2) return true
        val maxWholeLen = maxOf(c1.length, c2.length)
        if (maxWholeLen >= 5) {
            val wholeSim = 1f - (levenshteinDistance(c1, c2).toFloat() / maxWholeLen.toFloat())
            if (wholeSim >= 0.78f) return true
        }

        // 2) Phrase containment for multi-char canonical titles (e.g. "sahiba" in "sahiba aye ghar")
        val padded1 = " $k1 "
        val padded2 = " $k2 "
        if (k1.length >= 4 && padded2.contains(padded1)) return true
        if (k2.length >= 4 && padded1.contains(padded2)) return true

        // 3) Distinctive word matching (catches "O Sahiba" vs "Sahiba Tu", "Mere Saahiba", etc.)
        val t1 = extractDistinctiveTokens(first)
        val t2 = extractDistinctiveTokens(second)
        if (t1.isEmpty() || t2.isEmpty()) return false

        val shorter = if (t1.size <= t2.size) t1 else t2
        val longer = if (t1.size <= t2.size) t2 else t1

        // Single distinctive word (like "sahiba" in "Sahiba" or "O Sahiba") matching any distinctive word
        if (shorter.size == 1 && shorter[0].length >= 4) {
            if (longer.any { wordsSoundSimilar(shorter[0], it) }) return true
        }

        // All distinctive words of shorter title appear similarly in longer title
        val matchedCount = shorter.count { sw -> longer.any { lw -> wordsSoundSimilar(sw, lw) } }
        if (matchedCount == shorter.size) return true

        // Strong Jaccard overlap on multi-word titles
        val unionSize = (t1.size + t2.size - matchedCount).coerceAtLeast(1)
        return matchedCount >= 2 && (matchedCount.toFloat() / unionSize.toFloat()) >= 0.55f
    }

    /**
     * Removes both exact duplicates AND similar-named variants (e.g., "Sahiba Aye Ghar",
     * "O Sahiba", "Saahiba") from Up-Next queues and radio mixes.
     */
    fun deduplicateBySimilarTitle(tracks: List<MusicTrack>): List<MusicTrack> {
        if (tracks.size <= 1) return tracks
        val accepted = mutableListOf<MusicTrack>()
        for (track in tracks) {
            if (track.isLiveRadio) {
                accepted += track
                continue
            }
            if (accepted.none { !it.isLiveRadio && titlesAreTooSimilar(it.title, track.title) }) {
                accepted += track
            }
        }
        return accepted
    }

    /**
     * Keeps [leadTrack] first, strips blocked songs & ANY similar-named song sharing the
     * name/theme words of [leadTrack], [extraBlockedTitleHints], or each other, and ranks
     * remaining tracks so same-language + same-mood songs always play next.
     */
    fun buildSameLanguageMoodQueue(
        leadTrack: MusicTrack,
        candidatePool: List<MusicTrack>,
        blockedIds: Set<String> = emptySet(),
        blockedKeys: Set<String> = emptySet(),
        extraBlockedTitleHints: Set<String> = emptySet()
    ): List<MusicTrack> {
        val leadLang = detectLanguageBucket(leadTrack)
        val leadMood = leadTrack.mood
        val cleanHints = extraBlockedTitleHints.map { it.trim() }.filter { it.length >= 3 }

        val seenIds = mutableSetOf(leadTrack.id)
        val acceptedTitles = mutableListOf(leadTrack.title)

        val uniqueCandidates = candidatePool.filter { cand ->
            if (cand.isLiveRadio) return@filter false
            if (cand.id in seenIds) return@filter false
            if (isBlocked(cand, blockedIds, blockedKeys)) return@filter false
            if (titlesAreTooSimilar(leadTrack.title, cand.title)) return@filter false
            if (cleanHints.any { hint -> titlesAreTooSimilar(hint, cand.title) }) return@filter false
            if (acceptedTitles.any { prevTitle -> titlesAreTooSimilar(prevTitle, cand.title) }) return@filter false
            seenIds += cand.id
            acceptedTitles += cand.title
            true
        }

        val ranked = uniqueCandidates.withIndex().sortedByDescending { (idx, cand) ->
            val candLang = detectLanguageBucket(cand)
            val langScore = when {
                leadLang.isBlank() -> 0
                candLang == leadLang -> 120
                candLang.isBlank() -> 10
                else -> -80
            }
            val moodScore = when {
                leadMood == MusicMood.ALL -> 0
                cand.mood == leadMood -> 50
                cand.mood == MusicMood.ALL -> 5
                else -> -10
            }
            // Preserve original list order among equal-scoring songs via small negative index tie-breaker
            (langScore + moodScore) * 10_000 - idx
        }.map { it.value }

        return listOf(leadTrack) + ranked
    }

    fun serializeBlockedEntries(entries: List<BlockedTrackEntry>): String {
        return buildString {
            append('[')
            entries.forEachIndexed { index, e ->
                if (index > 0) append(',')
                append('{')
                append("\"id\":").append(SimpleJson.escape(e.id)).append(',')
                append("\"title\":").append(SimpleJson.escape(e.title)).append(',')
                append("\"artist\":").append(SimpleJson.escape(e.artist)).append(',')
                append("\"album\":").append(SimpleJson.escape(e.album)).append(',')
                append("\"artworkUrl\":").append(SimpleJson.escape(e.artworkUrl.orEmpty())).append(',')
                append("\"language\":").append(SimpleJson.escape(e.language)).append(',')
                append("\"mood\":").append(SimpleJson.escape(e.mood)).append(',')
                append("\"blockedAtMs\":").append(e.blockedAtMs)
                append('}')
            }
            append(']')
        }
    }

    fun deserializeBlockedEntries(raw: String): List<BlockedTrackEntry> {
        val parsed = try {
            SimpleJson.parse(raw) as? List<*>
        } catch (_: Exception) {
            null
        } ?: return emptyList()

        return parsed.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val id = (map["id"] as? String)?.trim().orEmpty()
            val title = (map["title"] as? String)?.trim().orEmpty()
            if (id.isBlank() || title.isBlank()) return@mapNotNull null
            BlockedTrackEntry(
                id = id,
                title = title,
                artist = (map["artist"] as? String).orEmpty(),
                album = (map["album"] as? String).orEmpty(),
                artworkUrl = (map["artworkUrl"] as? String)?.takeIf { it.isNotBlank() },
                language = (map["language"] as? String).orEmpty(),
                mood = (map["mood"] as? String).orEmpty().ifBlank { MusicMood.ALL.name },
                blockedAtMs = (map["blockedAtMs"] as? Number)?.toLong() ?: System.currentTimeMillis()
            )
        }
    }
}

/**
 * Persists blocked songs in the shared `webnexus_music_prefs` SharedPreferences
 * so both the foreground UI and background [com.example.voice.playback.VoicePlaybackController]
 * strictly refuse to play or surface any blocked song until unblocked.
 */
class BlockedTracksStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAll(): List<BlockedTrackEntry> {
        val raw = prefs.getString(KEY_BLOCKED_JSON, null) ?: return emptyList()
        return TrackFilterLogic.deserializeBlockedEntries(raw)
            .sortedByDescending { it.blockedAtMs }
    }

    fun loadBlockedIds(): Set<String> =
        prefs.getStringSet(KEY_BLOCKED_IDS, emptySet()).orEmpty().toSet()

    fun loadBlockedKeys(): Set<String> =
        prefs.getStringSet(KEY_BLOCKED_KEYS, emptySet()).orEmpty().toSet()

    fun isBlocked(track: MusicTrack): Boolean =
        TrackFilterLogic.isBlocked(track, loadBlockedIds(), loadBlockedKeys())

    fun block(track: MusicTrack): List<BlockedTrackEntry> {
        val current = loadAll().filterNot {
            it.id == track.id ||
                it.canonicalKey == TrackFilterLogic.canonicalTitleArtistKey(track.title, track.artist)
        }
        val entry = BlockedTrackEntry(
            id = track.id,
            title = track.title,
            artist = track.artist,
            album = track.album,
            artworkUrl = track.artworkUrl,
            language = track.language,
            mood = track.mood.name,
            blockedAtMs = System.currentTimeMillis()
        )
        val updated = listOf(entry) + current
        save(updated)
        return updated
    }

    fun unblock(trackId: String): List<BlockedTrackEntry> {
        val updated = loadAll().filterNot { it.id == trackId }
        save(updated)
        return updated
    }

    fun unblockAll(): List<BlockedTrackEntry> {
        save(emptyList())
        return emptyList()
    }

    private fun save(entries: List<BlockedTrackEntry>) {
        val ids = entries.map { it.id }.toSet()
        val keys = entries.map { it.canonicalKey }.filter { it.isNotBlank() }.toSet()
        prefs.edit()
            .putString(KEY_BLOCKED_JSON, TrackFilterLogic.serializeBlockedEntries(entries))
            .putStringSet(KEY_BLOCKED_IDS, ids)
            .putStringSet(KEY_BLOCKED_KEYS, keys)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "webnexus_music_prefs"
        const val KEY_BLOCKED_JSON = "blocked_tracks_json_v1"
        const val KEY_BLOCKED_IDS = "blocked_track_ids_v1"
        const val KEY_BLOCKED_KEYS = "blocked_title_artist_keys_v1"
    }
}
