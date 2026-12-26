package com.example.data.music

import android.content.Context
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson
import kotlin.math.roundToInt

data class BlendMatchResult(
    val matchPercent: Int,
    val friendName: String,
    val sharedArtists: List<String>,
    val sharedMoods: List<MusicMood>,
    val blendedTracks: List<MusicTrack>,
    val vibeHeadline: String
)

/**
 * Pure JVM-testable Taste Learning Engine powering:
 * - Play / Complete / Repeat / Skip / Like affinity scoring
 * - "Made For You" personalized Daily Mixes
 * - "Naxora Wrapped" journey & listener persona calculation
 * - Friend "Blend" compatibility percentage & mixed playlist builder
 */
object MusicTasteLogic {

    fun signalWeight(type: TasteSignalType): Double = when (type) {
        TasteSignalType.PLAY -> 1.0
        TasteSignalType.COMPLETE -> 2.2
        TasteSignalType.REPEAT -> 2.6
        TasteSignalType.LIKE -> 3.0
        TasteSignalType.SKIP -> -1.35
    }

    fun computeTasteProfile(
        history: List<ListeningHistoryEntry>,
        favoriteTracks: List<MusicTrack>,
        followedArtists: Set<String>
    ): TasteProfileSummary {
        if (history.isEmpty() && favoriteTracks.isEmpty()) {
            return TasteProfileSummary(followedArtists = followedArtists)
        }

        val moodScores = mutableMapOf<MusicMood, Double>()
        val artistScores = mutableMapOf<String, Double>()
        val languageScores = mutableMapOf<String, Double>()
        val trackWeightedCounts = mutableMapOf<String, Pair<MusicTrack, Int>>()
        var weightedBpmSum = 0.0
        var weightedBpmTotal = 0.0
        var totalListenedMs = 0L
        var playEvents = 0

        for (entry in history) {
            val weight = signalWeight(entry.eventType)
            val track = entry.track
            if (entry.eventType == TasteSignalType.PLAY || entry.eventType == TasteSignalType.REPEAT) {
                playEvents += 1
            }
            totalListenedMs += entry.listenedMs.coerceAtLeast(0L)

            if (track.mood != MusicMood.ALL) {
                moodScores[track.mood] = (moodScores[track.mood] ?: 0.0) + weight
            }
            val cleanArtist = primaryArtistName(track.artist)
            if (cleanArtist.isNotBlank()) {
                artistScores[cleanArtist] = (artistScores[cleanArtist] ?: 0.0) + weight
            }
            val cleanLang = track.language.trim()
            if (cleanLang.isNotBlank() && !cleanLang.equals("Music", ignoreCase = true)) {
                languageScores[cleanLang] = (languageScores[cleanLang] ?: 0.0) + weight
            }
            if (weight > 0.0 && track.bpm in 50..220) {
                weightedBpmSum += track.bpm * weight
                weightedBpmTotal += weight
            }
            val currPair = trackWeightedCounts[track.id]
            val deltaCount = when (entry.eventType) {
                TasteSignalType.PLAY, TasteSignalType.COMPLETE, TasteSignalType.REPEAT -> 1
                else -> 0
            }
            if (currPair == null) {
                trackWeightedCounts[track.id] = track to deltaCount.coerceAtLeast(if (weight > 0) 1 else 0)
            } else {
                trackWeightedCounts[track.id] = currPair.first to (currPair.second + deltaCount)
            }
        }

        // Boost explicitly Liked songs & Followed artists
        for (fav in favoriteTracks) {
            if (fav.mood != MusicMood.ALL) {
                moodScores[fav.mood] = (moodScores[fav.mood] ?: 0.0) + 2.4
            }
            val cleanArtist = primaryArtistName(fav.artist)
            if (cleanArtist.isNotBlank()) {
                artistScores[cleanArtist] = (artistScores[cleanArtist] ?: 0.0) + 2.4
            }
            val curr = trackWeightedCounts[fav.id]
            if (curr == null) {
                trackWeightedCounts[fav.id] = fav to 1
            } else {
                trackWeightedCounts[fav.id] = curr.first to (curr.second + 1)
            }
        }
        for (followed in followedArtists) {
            artistScores[followed] = (artistScores[followed] ?: 0.0) + 3.2
        }

        val topMoods = moodScores.entries
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value }
            .map { it.key }
            .ifEmpty { listOf(MusicMood.BOLLYWOOD) }

        val topArtists = artistScores.entries
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value }
            .map { it.key }

        val topTracks = trackWeightedCounts.values
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(10)

        val avgBpm = if (weightedBpmTotal > 0.0) {
            (weightedBpmSum / weightedBpmTotal).roundToInt().coerceIn(60, 190)
        } else {
            108
        }

        // Estimate minutes cleanly even for shorter preview/session plays
        val estimatedMins = (totalListenedMs / 60_000L).toInt().coerceAtLeast(
            if (playEvents > 0) (playEvents * 3) else 0
        )

        val dominantMood = topMoods.firstOrNull() ?: MusicMood.ALL
        val (auraTitle, auraSubtitle) = personaForMoodAndTempo(dominantMood, avgBpm, topArtists.firstOrNull())

        return TasteProfileSummary(
            totalPlays = playEvents.coerceAtLeast(topTracks.sumOf { it.second }),
            totalMinutes = estimatedMins,
            moodScores = moodScores,
            artistScores = artistScores,
            languageScores = languageScores,
            preferredBpm = avgBpm,
            topMoods = topMoods.take(5),
            topArtists = topArtists.take(10),
            topTracks = topTracks,
            followedArtists = followedArtists,
            auraTitle = auraTitle,
            auraSubtitle = auraSubtitle
        )
    }

    fun generateMadeForYouMixes(
        summary: TasteProfileSummary,
        knownTracks: List<MusicTrack>
    ): List<MadeForYouMix> {
        val topMood = summary.topMoods.firstOrNull() ?: MusicMood.BOLLYWOOD
        val secondMood = summary.topMoods.getOrNull(1) ?: MusicMood.PUNJABI
        val topArtist = summary.topArtists.firstOrNull() ?: "Arijit Singh"
        val secondArtist = summary.topArtists.getOrNull(1) ?: "Karan Aujla"

        val distinctKnown = TrackFilterLogic.deduplicateBySongTitle(
            knownTracks.filter { !it.isLiveRadio }.distinctBy { it.id }
        )

        val usedLeadKeys = mutableSetOf<String>()
        fun diversifyMixTracks(candidates: List<MusicTrack>, limit: Int = 12): List<MusicTrack> {
            val unique = TrackFilterLogic.deduplicateBySongTitle(candidates)
            val freshLeadIdx = unique.indexOfFirst { track ->
                val key = TrackFilterLogic.canonicalTitleKey(track.title)
                val art = track.artworkUrl?.trim()?.lowercase().orEmpty()
                key !in usedLeadKeys && (art.isEmpty() || art !in usedLeadKeys)
            }
            val ordered = if (freshLeadIdx > 0) {
                listOf(unique[freshLeadIdx]) + unique.filterIndexed { i, _ -> i != freshLeadIdx }
            } else {
                unique
            }
            ordered.firstOrNull()?.let { lead ->
                val key = TrackFilterLogic.canonicalTitleKey(lead.title)
                if (key.isNotBlank()) usedLeadKeys.add(key)
                lead.artworkUrl?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { usedLeadKeys.add(it) }
            }
            return ordered.take(limit)
        }

        val dailyMix1Tracks = diversifyMixTracks(
            distinctKnown.filter {
                it.mood == topMood || it.artist.contains(topArtist, ignoreCase = true)
            }.ifEmpty { distinctKnown.take(12) }
        )

        val artistSpotlightTracks = diversifyMixTracks(
            distinctKnown.filter {
                it.artist.contains(topArtist, ignoreCase = true) ||
                    it.artist.contains(secondArtist, ignoreCase = true)
            }.ifEmpty { distinctKnown.drop(1).ifEmpty { distinctKnown }.take(12) }
        )

        val discoveryTracks = diversifyMixTracks(
            distinctKnown.filter {
                it.mood == secondMood || kotlin.math.abs(it.bpm - summary.preferredBpm) <= 22
            }.ifEmpty { distinctKnown.reversed().take(12) }
        )

        val midnightTracks = diversifyMixTracks(
            distinctKnown.filter {
                it.mood == MusicMood.LOFI_CHILL ||
                    it.mood == MusicMood.ROMANTIC_LOVE ||
                    it.mood == MusicMood.SAD_HEARTBREAK ||
                    it.bpm <= 105
            }.ifEmpty { distinctKnown.reversed().drop(1).ifEmpty { distinctKnown }.take(10) }
        )

        return listOf(
            MadeForYouMix(
                id = "mix_daily_1",
                title = "Daily Mix 1",
                subtitle = "${topMood.label} • $topArtist & more",
                mood = topMood,
                queryTerms = listOf("$topArtist top songs", "${topMood.label} hits"),
                accentHex = 0xFF24E38BL,
                tracks = dailyMix1Tracks
            ),
            MadeForYouMix(
                id = "mix_artist_spotlight",
                title = "On Repeat Radio",
                subtitle = "Built around $topArtist & $secondArtist",
                mood = topMood,
                queryTerms = listOf("$topArtist hits", "$secondArtist hits"),
                accentHex = 0xFF2CE6FFL,
                tracks = artistSpotlightTracks
            ),
            MadeForYouMix(
                id = "mix_discover_aura",
                title = "Sonic Match (${summary.preferredBpm} BPM)",
                subtitle = "${secondMood.label} & Tempo Twin Picks",
                mood = secondMood,
                queryTerms = listOf("${secondMood.label} trending", "$secondArtist new"),
                accentHex = 0xFFA77BFFL,
                tracks = discoveryTracks
            ),
            MadeForYouMix(
                id = "mix_after_hours",
                title = "Midnight Aura",
                subtitle = "Late-night Acoustic, Romantic & Chill",
                mood = MusicMood.LOFI_CHILL,
                queryTerms = listOf("arijit singh unplugged acoustic", "anuv jain chill"),
                accentHex = 0xFFEFC66DL,
                tracks = midnightTracks
            )
        )
    }

    fun computeWrappedSummary(
        history: List<ListeningHistoryEntry>,
        summary: TasteProfileSummary
    ): WrappedSummary {
        val uniqueArtists = (history.map { primaryArtistName(it.track.artist) } + summary.topArtists)
            .filter { it.isNotBlank() }
            .distinct()
            .size
        val uniqueTracks = (history.map { it.track.id } + summary.topTracks.map { it.first.id })
            .distinct()
            .size

        val artistCounts = history
            .filter { signalWeight(it.eventType) > 0 }
            .groupingBy { primaryArtistName(it.track.artist) }
            .eachCount()
            .filterKeys { it.isNotBlank() }
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
            .take(5)
            .ifEmpty { summary.topArtists.take(5).mapIndexed { idx, a -> a to (5 - idx).coerceAtLeast(1) } }

        val moodBreakdown = summary.moodScores.entries
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value.roundToInt().coerceAtLeast(1) }
            .ifEmpty { listOf(MusicMood.BOLLYWOOD to 1) }

        val topMood = moodBreakdown.first().first
        val accentHex = when (topMood) {
            MusicMood.PARTY_DJ, MusicMood.WEDDING_SHAADI -> 0xFFFF5C7AL
            MusicMood.PUNJABI, MusicMood.WORKOUT_PHONK -> 0xFF2CE6FFL
            MusicMood.ROMANTIC_LOVE, MusicMood.LOFI_CHILL -> 0xFFA77BFFL
            MusicMood.BHOJPURI, MusicMood.META_REELS -> 0xFFEFC66DL
            else -> 0xFF24E38BL
        }

        return WrappedSummary(
            totalMinutes = summary.totalMinutes.coerceAtLeast(summary.totalPlays * 3),
            totalPlays = summary.totalPlays,
            uniqueArtistsCount = uniqueArtists,
            uniqueTracksCount = uniqueTracks,
            topArtists = artistCounts,
            topTracks = summary.topTracks.take(5),
            topMood = topMood,
            moodBreakdown = moodBreakdown,
            avgBpm = summary.preferredBpm,
            personaTitle = summary.auraTitle,
            personaTagline = summary.auraSubtitle,
            accentHex = accentHex
        )
    }

    fun computeFriendBlend(
        mySummary: TasteProfileSummary,
        mySeedTracks: List<MusicTrack>,
        friendProfile: BlendProfileDoc
    ): BlendMatchResult {
        val myMoodNames = mySummary.topMoods.map { it.name }.toSet()
        val friendMoodNames = friendProfile.topMoods.toSet()
        val sharedMoodEnums = myMoodNames.intersect(friendMoodNames)
            .mapNotNull { name -> MusicMood.entries.firstOrNull { it.name == name } }

        val myArtistsLower = mySummary.topArtists.associateBy { it.lowercase() }
        val friendArtistsLower = friendProfile.topArtists.associateBy { it.lowercase() }
        val sharedArtists = myArtistsLower.keys.intersect(friendArtistsLower.keys)
            .mapNotNull { myArtistsLower[it] }

        val moodOverlapRatio = if (myMoodNames.isEmpty() || friendMoodNames.isEmpty()) 0.35
        else sharedMoodEnums.size.toDouble() / maxOf(myMoodNames.size, friendMoodNames.size).coerceAtLeast(1)

        val artistOverlapRatio = if (myArtistsLower.isEmpty() || friendArtistsLower.isEmpty()) 0.25
        else sharedArtists.size.toDouble() / minOf(myArtistsLower.size, friendArtistsLower.size).coerceAtLeast(1)

        val rawPercent = (52.0 + (moodOverlapRatio * 28.0) + (artistOverlapRatio * 20.0))
            .roundToInt()
            .coerceIn(54, 99)

        val friendTracks = friendProfile.seedTracks.mapNotNull { trackFromFirestoreMap(it) }
        val interleaved = buildList {
            val maxSize = maxOf(mySeedTracks.size, friendTracks.size)
            for (i in 0 until maxSize) {
                if (i < mySeedTracks.size) add(mySeedTracks[i])
                if (i < friendTracks.size) add(friendTracks[i])
            }
        }.distinctBy { it.id }.take(20)

        val vibeHeadline = when {
            rawPercent >= 90 -> "Sonic Soulmates"
            rawPercent >= 78 -> "High-Voltage Match"
            rawPercent >= 65 -> "Cross-Vibe Chemistry"
            else -> "Fresh Taste Crossover"
        }

        return BlendMatchResult(
            matchPercent = rawPercent,
            friendName = friendProfile.displayName.ifBlank { "Friend" },
            sharedArtists = sharedArtists,
            sharedMoods = sharedMoodEnums,
            blendedTracks = interleaved,
            vibeHeadline = vibeHeadline
        )
    }

    fun primaryArtistName(rawArtist: String): String {
        return rawArtist
            .split(",", "&", "feat.", "ft.", "|")
            .firstOrNull()
            ?.trim()
            .orEmpty()
    }

    private fun personaForMoodAndTempo(
        mood: MusicMood,
        bpm: Int,
        topArtist: String?
    ): Pair<String, String> {
        val artistSuffix = if (!topArtist.isNullOrBlank()) " led by $topArtist" else ""
        return when (mood) {
            MusicMood.PARTY_DJ, MusicMood.WEDDING_SHAADI ->
                "High-Energy Floor Captain" to "Pure dancefloor & celebration energy at $bpm BPM$artistSuffix."
            MusicMood.ROMANTIC_LOVE ->
                "Midnight Heartstring Curator" to "Warm acoustic melodies & timeless love anthems$artistSuffix."
            MusicMood.LOFI_CHILL ->
                "Velvet Night Wanderer" to "Unplugged focus & late-night calm averaging $bpm BPM$artistSuffix."
            MusicMood.PUNJABI, MusicMood.WORKOUT_PHONK ->
                "Turbo Bass Maverick" to "Unstoppable basslines & high-drive hooks$artistSuffix."
            MusicMood.BHOJPURI ->
                "Desi Rhythm Powerhouse" to "Unfiltered regional beats & viral anthems$artistSuffix."
            MusicMood.SOUTH ->
                "Mass Cinema Maestro" to "Orchestral drops & South Indian chart-toppers$artistSuffix."
            MusicMood.RETRO_90S ->
                "Golden Era Time-Traveler" to "Classic 90s nostalgia and iconic evergreen vocals$artistSuffix."
            MusicMood.SUFI_BHAKTI ->
                "Soulful Horizon Seeker" to "Spiritual depth & timeless qawwali resonance$artistSuffix."
            MusicMood.SAD_HEARTBREAK ->
                "Rainy Window Poet" to "Deeply expressive ballads that hit right in the feels$artistSuffix."
            else ->
                "Mainstream Chart Architect" to "Fresh trending hits tuned to your $bpm BPM sweet spot$artistSuffix."
        }
    }
}

/**
 * SharedPreferences-backed persistence for Taste History & Followed Artists.
 * Uses SimpleJson so serialization works cleanly without Android org.json stubs.
 */
class MusicTasteEngine(context: Context) {

    private val prefs = context.getSharedPreferences("naxora_taste_engine", Context.MODE_PRIVATE)

    fun loadHistory(): List<ListeningHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY_JSON, null) ?: return emptyList()
        return deserializeHistory(raw)
    }

    fun loadFollowedArtists(): Set<String> {
        return prefs.getStringSet(KEY_FOLLOWED_ARTISTS, emptySet()).orEmpty().toSet()
    }

    fun isFollowingArtist(artistName: String): Boolean {
        val target = MusicTasteLogic.primaryArtistName(artistName).lowercase()
        return loadFollowedArtists().any { it.lowercase() == target }
    }

    fun toggleFollowArtist(artistName: String): Set<String> {
        val clean = MusicTasteLogic.primaryArtistName(artistName).ifBlank { artistName.trim() }
        if (clean.isBlank()) return loadFollowedArtists()
        val current = loadFollowedArtists().toMutableSet()
        val existing = current.firstOrNull { it.equals(clean, ignoreCase = true) }
        if (existing != null) {
            current.remove(existing)
        } else {
            current.add(clean)
        }
        prefs.edit().putStringSet(KEY_FOLLOWED_ARTISTS, current).apply()
        return current
    }

    fun recordSignal(
        track: MusicTrack,
        eventType: TasteSignalType,
        listenedMs: Long = 0L
    ): List<ListeningHistoryEntry> {
        val entry = ListeningHistoryEntry(
            eventId = "evt_${System.currentTimeMillis()}_${(100..999).random()}",
            track = track,
            eventType = eventType,
            listenedMs = listenedMs.coerceAtLeast(0L),
            timestampMs = System.currentTimeMillis()
        )
        val updated = (listOf(entry) + loadHistory()).take(MAX_HISTORY_ENTRIES)
        prefs.edit().putString(KEY_HISTORY_JSON, serializeHistory(updated)).apply()
        return updated
    }

    companion object {
        private const val KEY_HISTORY_JSON = "history_entries_v1"
        private const val KEY_FOLLOWED_ARTISTS = "followed_artists_v1"
        private const val MAX_HISTORY_ENTRIES = 120

        fun serializeHistory(entries: List<ListeningHistoryEntry>): String {
            return buildString {
                append('[')
                entries.forEachIndexed { index, entry ->
                    if (index > 0) append(',')
                    append('{')
                    append("\"eventId\":").append(SimpleJson.escape(entry.eventId)).append(',')
                    append("\"eventType\":").append(SimpleJson.escape(entry.eventType.name)).append(',')
                    append("\"listenedMs\":").append(entry.listenedMs).append(',')
                    append("\"timestampMs\":").append(entry.timestampMs).append(',')
                    append("\"track\":").append(serializeTrackJson(entry.track))
                    append('}')
                }
                append(']')
            }
        }

        fun deserializeHistory(raw: String): List<ListeningHistoryEntry> {
            val parsed = try {
                SimpleJson.parse(raw) as? List<*>
            } catch (_: Exception) {
                null
            } ?: return emptyList()

            return parsed.mapNotNull { item ->
                val map = item as? Map<*, *> ?: return@mapNotNull null
                val eventId = map["eventId"] as? String ?: return@mapNotNull null
                val typeName = map["eventType"] as? String ?: "PLAY"
                val type = TasteSignalType.entries.firstOrNull { it.name == typeName } ?: TasteSignalType.PLAY
                val listenedMs = (map["listenedMs"] as? Number)?.toLong() ?: 0L
                val timestampMs = (map["timestampMs"] as? Number)?.toLong() ?: 0L
                @Suppress("UNCHECKED_CAST")
                val trackMap = map["track"] as? Map<String, Any?> ?: return@mapNotNull null
                val track = trackFromSimpleMap(trackMap) ?: return@mapNotNull null
                ListeningHistoryEntry(
                    eventId = eventId,
                    track = track,
                    eventType = type,
                    listenedMs = listenedMs,
                    timestampMs = timestampMs
                )
            }
        }

        fun serializeTrackJson(track: MusicTrack): String {
            return buildString {
                append('{')
                append("\"id\":").append(SimpleJson.escape(track.id)).append(',')
                append("\"title\":").append(SimpleJson.escape(track.title)).append(',')
                append("\"artist\":").append(SimpleJson.escape(track.artist)).append(',')
                append("\"album\":").append(SimpleJson.escape(track.album)).append(',')
                append("\"mood\":").append(SimpleJson.escape(track.mood.name)).append(',')
                append("\"language\":").append(SimpleJson.escape(track.language)).append(',')
                append("\"durationLabel\":").append(SimpleJson.escape(track.durationLabel)).append(',')
                append("\"durationMillis\":").append(track.durationMillis).append(',')
                append("\"bpm\":").append(track.bpm).append(',')
                append("\"artworkUrl\":").append(SimpleJson.escape(track.artworkUrl ?: "")).append(',')
                append("\"previewAudioUrl\":").append(SimpleJson.escape(track.previewAudioUrl ?: "")).append(',')
                append("\"accentHex\":").append(track.accentHex).append(',')
                append("\"sourceBadge\":").append(SimpleJson.escape(track.sourceBadge)).append(',')
                append("\"isLiveRadio\":").append(track.isLiveRadio)
                append('}')
            }
        }

        fun trackFromSimpleMap(raw: Map<String, Any?>): MusicTrack? {
            val id = (raw["id"] as? String)?.trim().orEmpty()
            val title = (raw["title"] as? String)?.trim().orEmpty()
            if (id.isBlank() || title.isBlank()) return null
            val moodName = raw["mood"] as? String ?: ""
            val mood = MusicMood.entries.firstOrNull { it.name == moodName } ?: MusicMood.ALL
            val preview = (raw["previewAudioUrl"] as? String)?.takeIf { it.isNotBlank() }
            return MusicTrack(
                id = id,
                title = title,
                artist = (raw["artist"] as? String)?.ifBlank { "Artist" } ?: "Artist",
                album = (raw["album"] as? String)?.ifBlank { "Single" } ?: "Single",
                mood = mood,
                language = (raw["language"] as? String)?.ifBlank { "Music" } ?: "Music",
                durationLabel = (raw["durationLabel"] as? String)?.ifBlank { "Full" } ?: "Full",
                durationMillis = (raw["durationMillis"] as? Number)?.toLong() ?: 180_000L,
                bpm = (raw["bpm"] as? Number)?.toInt() ?: 108,
                artworkUrl = (raw["artworkUrl"] as? String)?.takeIf { it.isNotBlank() },
                previewAudioUrl = preview,
                externalListenUrl = "",
                accentHex = (raw["accentHex"] as? Number)?.toLong() ?: 0xFF24E38BL,
                isOnlineLive = preview?.startsWith("http") == true || preview?.startsWith("webyt://") == true,
                isFullStream = true,
                sourceBadge = (raw["sourceBadge"] as? String)?.ifBlank { "Full • Ad-Free" } ?: "Full • Ad-Free",
                isLiveRadio = (raw["isLiveRadio"] as? Boolean) ?: false
            )
        }
    }
}
