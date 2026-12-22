package com.example

import com.example.data.music.BlendProfileDoc
import com.example.data.music.ListeningHistoryEntry
import com.example.data.music.LrcLine
import com.example.data.music.LrcLyricsParser
import com.example.data.music.MusicPlaylist
import com.example.data.music.MusicPlaylistLogic
import com.example.data.music.MusicTasteLogic
import com.example.data.music.PodcastRssParser
import com.example.data.music.PodcastShow
import com.example.data.music.TasteSignalType
import com.example.data.music.toFirestoreMap
import com.example.data.music.trackFromFirestoreMap
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.service.MusicAudioFxLogic
import com.example.ui.components.RgbPowerMode
import com.example.ui.components.RgbPowerPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicPillarsUnitTest {

    private fun sampleTrack(
        id: String,
        title: String,
        artist: String,
        mood: MusicMood,
        bpm: Int = 110
    ) = MusicTrack(
        id = id,
        title = title,
        artist = artist,
        album = "Naxora Hits",
        mood = mood,
        language = "Hindi",
        durationLabel = "3:30",
        durationMillis = 210_000L,
        bpm = bpm,
        artworkUrl = "https://example.com/art.jpg",
        previewAudioUrl = "https://example.com/$id.mp3",
        externalListenUrl = "",
        accentHex = 0xFF24E38BL,
        isOnlineLive = true,
        isFullStream = true,
        sourceBadge = "Full • 320kbps"
    )

    @Test
    fun tasteEngine_computesDominantArtistMoodWrappedAndMadeForYou() {
        val arijit = sampleTrack("t1", "Apna Bana Le", "Arijit Singh", MusicMood.ROMANTIC_LOVE, bpm = 94)
        val aujla = sampleTrack("t2", "Tauba Tauba", "Karan Aujla", MusicMood.PUNJABI, bpm = 122)
        val skipped = sampleTrack("t3", "Skip Song", "Random Artist", MusicMood.WORKOUT_PHONK, bpm = 150)

        val history = listOf(
            ListeningHistoryEntry("e1", arijit, TasteSignalType.PLAY, 210_000L, 1000L),
            ListeningHistoryEntry("e2", arijit, TasteSignalType.COMPLETE, 210_000L, 2000L),
            ListeningHistoryEntry("e3", arijit, TasteSignalType.REPEAT, 210_000L, 3000L),
            ListeningHistoryEntry("e4", aujla, TasteSignalType.PLAY, 180_000L, 4000L),
            ListeningHistoryEntry("e5", skipped, TasteSignalType.SKIP, 10_000L, 5000L)
        )

        val summary = MusicTasteLogic.computeTasteProfile(
            history = history,
            favoriteTracks = listOf(arijit),
            followedArtists = setOf("Arijit Singh")
        )

        assertEquals("Arijit Singh", summary.topArtists.first())
        assertEquals(MusicMood.ROMANTIC_LOVE, summary.topMoods.first())
        assertTrue(summary.totalPlays >= 3)
        assertTrue(summary.preferredBpm in 80..125)

        val mixes = MusicTasteLogic.generateMadeForYouMixes(summary, listOf(arijit, aujla))
        assertEquals(4, mixes.size)
        assertTrue(mixes.first().tracks.isNotEmpty())

        val wrapped = MusicTasteLogic.computeWrappedSummary(history, summary)
        assertEquals(MusicMood.ROMANTIC_LOVE, wrapped.topMood)
        assertEquals("Arijit Singh", wrapped.topArtists.first().first)
        assertTrue(wrapped.totalMinutes > 0)
    }

    @Test
    fun tasteEngine_computesFriendBlendMatchPercentageAndInterleavedTracks() {
        val t1 = sampleTrack("t1", "Kesariya", "Arijit Singh", MusicMood.ROMANTIC_LOVE)
        val t2 = sampleTrack("t2", "Softly", "Karan Aujla", MusicMood.PUNJABI)
        val summary = MusicTasteLogic.computeTasteProfile(
            history = listOf(
                ListeningHistoryEntry("e1", t1, TasteSignalType.PLAY, 200_000L, 100L),
                ListeningHistoryEntry("e2", t2, TasteSignalType.COMPLETE, 200_000L, 200L)
            ),
            favoriteTracks = listOf(t1),
            followedArtists = emptySet()
        )

        val friendDoc = BlendProfileDoc(
            docId = "FR1234",
            ownerId = "friend_uid",
            shareCode = "FR1234",
            displayName = "Rohan",
            topMoods = listOf(MusicMood.ROMANTIC_LOVE.name, MusicMood.PUNJABI.name),
            topArtists = listOf("Arijit Singh", "Diljit Dosanjh"),
            seedTracks = listOf(sampleTrack("f1", "Lover", "Diljit Dosanjh", MusicMood.PUNJABI).toFirestoreMap()),
            totalMinutes = 140L
        )

        val blend = MusicTasteLogic.computeFriendBlend(summary, listOf(t1, t2), friendDoc)
        assertTrue(blend.matchPercent in 65..99)
        assertTrue("Arijit Singh" in blend.sharedArtists)
        assertTrue(MusicMood.ROMANTIC_LOVE in blend.sharedMoods)
        assertTrue(blend.blendedTracks.any { it.id == "f1" })
    }

    @Test
    fun playlistLogic_serializesReordersAndMergesCloudPlaylists() {
        val t1 = sampleTrack("t1", "Song One", "Artist A", MusicMood.BOLLYWOOD)
        val t2 = sampleTrack("t2", "Song Two", "Artist B", MusicMood.PUNJABI)
        val pl = MusicPlaylist(
            id = "pl_1",
            name = "Drive Vibes",
            description = "Night ride",
            coverColorHex = 0xFF24E38BL,
            tracks = listOf(t1, t2),
            updatedAtMs = 5000L
        )

        val json = MusicPlaylistLogic.serializePlaylists(listOf(pl))
        val parsed = MusicPlaylistLogic.deserializePlaylists(json)
        assertEquals(1, parsed.size)
        assertEquals("Drive Vibes", parsed.first().name)
        assertEquals(listOf("t1", "t2"), parsed.first().tracks.map { it.id })

        val reordered = MusicPlaylistLogic.reorderTrack(listOf(t1, t2), 0, 1)
        assertEquals(listOf("t2", "t1"), reordered.map { it.id })

        val cloudOlder = pl.copy(name = "Old Name", updatedAtMs = 3000L)
        val cloudOnly = pl.copy(id = "pl_cloud", name = "Cloud Mix", updatedAtMs = 9000L)
        val merged = MusicPlaylistLogic.mergeLocalAndCloud(listOf(pl), listOf(cloudOlder, cloudOnly))
        assertEquals(2, merged.size)
        assertEquals("Drive Vibes", merged.first { it.id == "pl_1" }.name)
    }

    @Test
    fun podcastParser_parsesItunesShowsAndRssEpisodes() {
        val itunesJson = """
            {
              "resultCount": 1,
              "results": [
                {
                  "collectionId": 98765,
                  "collectionName": "Desi Tech Stories",
                  "artistName": "Naxora Studio",
                  "primaryGenreName": "Technology",
                  "artworkUrl600": "https://example.com/pod.jpg",
                  "feedUrl": "https://example.com/feed.xml"
                }
              ]
            }
        """.trimIndent()
        val shows = PodcastRssParser.parseItunesPodcastJson(itunesJson)
        assertEquals(1, shows.size)
        assertEquals("pod_98765", shows.first().showId)

        val rssXml = """
            <rss><channel>
              <item>
                <title><![CDATA[Episode 1: Future of Sound]]></title>
                <enclosure url="https://cdn.example.com/ep1.mp3" type="audio/mpeg" />
                <itunes:duration>1845</itunes:duration>
              </item>
            </channel></rss>
        """.trimIndent()
        val episodes = PodcastRssParser.parseRssEpisodesXml(rssXml, shows.first())
        assertEquals(1, episodes.size)
        assertEquals("https://cdn.example.com/ep1.mp3", episodes.first().previewAudioUrl)
        assertEquals("30:45", episodes.first().durationLabel)
    }

    @Test
    fun cloudModels_toFirestoreMapOmitsIdKeyAndStripsNulls() {
        val track = sampleTrack("track_99", "Midnight City", "M83", MusicMood.ENGLISH_POP)
            .copy(artworkUrl = null)
        val map = track.toFirestoreMap()
        assertFalse(map.containsKey("id"))
        assertFalse(map.containsKey("artworkUrl"))
        assertEquals("track_99", map["trackId"])

        val restored = trackFromFirestoreMap(map)
        assertNotNull(restored)
        assertEquals("track_99", restored!!.id)
        assertEquals("Midnight City", restored.title)
    }

    @Test
    fun lrcLyricsParser_parsesSyncedTimestampsActiveLineAndNormalizesTitles() {
        assertEquals(
            "Apna Bana Le",
            LrcLyricsParser.cleanTrackTitleForLyrics("Apna Bana Le (From \"Bhediya\") [Official Video]")
        )
        assertEquals(
            "Tum Hi Ho",
            LrcLyricsParser.cleanTrackTitleForLyrics("Tum Hi Ho - Slowed & Reverb")
        )
        assertEquals(
            "Arijit Singh",
            LrcLyricsParser.cleanArtistForLyrics("Arijit Singh, Sachin-Jigar")
        )

        val rawLrc = """
            [00:12.50]First chorus line
            [00:05.20][00:25.00]Repeated hook
            [01:02.125]Bridge line
            [00:09.00]
        """.trimIndent()

        val lines = LrcLyricsParser.parseLrc(rawLrc)
        assertEquals(4, lines.size)
        assertEquals(5_200L, lines[0].timestampMs)
        assertEquals("Repeated hook", lines[0].text)
        assertEquals(12_500L, lines[1].timestampMs)
        assertEquals("First chorus line", lines[1].text)
        assertEquals(25_000L, lines[2].timestampMs)
        assertEquals(62_125L, lines[3].timestampMs)

        assertEquals(0, LrcLyricsParser.activeLineIndex(lines, 5_100L))
        assertEquals(1, LrcLyricsParser.activeLineIndex(lines, 13_000L))
        assertEquals(3, LrcLyricsParser.activeLineIndex(lines, 75_000L))
        assertEquals(-1, LrcLyricsParser.activeLineIndex(emptyList<LrcLine>(), 1_000L))

        assertEquals(2, LrcLyricsParser.activeLineIndex(lines, 24_500L, offsetMs = 500L))
        assertEquals(1, LrcLyricsParser.activeLineIndex(lines, 25_000L, offsetMs = -5_000L))

        val exactScore = LrcLyricsParser.scoreLyricsCandidate(
            candidateTitle = "Kesariya",
            candidateArtist = "Arijit Singh",
            candidateDurationSec = 268.0,
            isSynced = true,
            targetTitle = "Kesariya",
            targetArtist = "Arijit Singh, Pritam",
            targetDurationMs = 269_000L
        )
        val spedUpWrongScore = LrcLyricsParser.scoreLyricsCandidate(
            candidateTitle = "Kesariya (Sped Up)",
            candidateArtist = "Unknown",
            candidateDurationSec = 210.0,
            isSynced = true,
            targetTitle = "Kesariya",
            targetArtist = "Arijit Singh, Pritam",
            targetDurationMs = 269_000L
        )
        assertTrue(exactScore > spedUpWrongScore + 800)
    }

    @Test
    fun musicAudioFxLogic_clampsCrossfadeScalesMillibelsAndFormatsFrequencies() {
        assertEquals(0, MusicAudioFxLogic.clampCrossfadeSeconds(-2))
        assertEquals(3, MusicAudioFxLogic.clampCrossfadeSeconds(2))
        assertEquals(5, MusicAudioFxLogic.clampCrossfadeSeconds(6))
        assertEquals(8, MusicAudioFxLogic.clampCrossfadeSeconds(15))

        assertEquals(0.toShort(), MusicAudioFxLogic.permilleToMillibel(0, (-1500).toShort(), 1500.toShort()))
        assertEquals(1500.toShort(), MusicAudioFxLogic.permilleToMillibel(1000, (-1500).toShort(), 1500.toShort()))
        assertEquals((-1500).toShort(), MusicAudioFxLogic.permilleToMillibel(-1000, (-1500).toShort(), 1500.toShort()))
        assertEquals(750.toShort(), MusicAudioFxLogic.permilleToMillibel(500, (-1500).toShort(), 1500.toShort()))

        assertEquals("60Hz", MusicAudioFxLogic.formatBandFreqLabel(60_000))
        assertEquals("910Hz", MusicAudioFxLogic.formatBandFreqLabel(910_000))
        assertEquals("3.6kHz", MusicAudioFxLogic.formatBandFreqLabel(3_600_000))
        assertEquals("14kHz", MusicAudioFxLogic.formatBandFreqLabel(14_000_000))

        assertTrue(MusicAudioFxLogic.presets.size >= 5)
        assertTrue(MusicAudioFxLogic.presets.all { it.bandPermille.size == 5 })
        val studio = MusicAudioFxLogic.defaultStudioPreset()
        assertEquals("a1_studio", studio.id)
        assertEquals(5, studio.bandPermille.size)
        assertTrue(studio.bassBoostStrength > 0)
    }

    @Test
    fun rgbPowerPolicy_optimizesFpsBrightnessAndWakeLockAcrossStates() {
        // 1. Paused state freezes continuous animation and releases keepScreenOn after 90s when unplugged
        val pausedRecent = RgbPowerPolicy.resolveEffectiveProfile(
            mode = RgbPowerMode.SMART_AUTO,
            isPlaying = false,
            ultraDimMode = false,
            batteryPercent = 70,
            isCharging = false,
            isSystemPowerSave = false,
            pausedDurationMs = 15_000L
        )
        assertFalse(pausedRecent.enableAnimating)
        assertFalse(pausedRecent.enableAmbientWash)
        assertTrue(pausedRecent.keepScreenOn)

        val pausedExpired = RgbPowerPolicy.resolveEffectiveProfile(
            mode = RgbPowerMode.SMART_AUTO,
            isPlaying = false,
            ultraDimMode = false,
            batteryPercent = 70,
            isCharging = false,
            isSystemPowerSave = false,
            pausedDurationMs = 120_000L
        )
        assertFalse(pausedExpired.enableAnimating)
        assertFalse(pausedExpired.keepScreenOn)

        // 2. Normal playing on battery in Smart Auto runs 30fps (~33ms) and moderate OLED brightness
        val smartBattery = RgbPowerPolicy.resolveEffectiveProfile(
            mode = RgbPowerMode.SMART_AUTO,
            isPlaying = true,
            ultraDimMode = false,
            batteryPercent = 65,
            isCharging = false,
            isSystemPowerSave = false,
            pausedDurationMs = 0L
        )
        assertTrue(smartBattery.enableAnimating)
        assertEquals(33L, smartBattery.frameIntervalMs)
        assertTrue(smartBattery.brightness <= 0.35f)
        assertTrue(smartBattery.enableAmbientWash)

        // 3. Low battery (<=20%) or system battery saver throttles Smart Auto to Eco 20fps (50ms) and drops wash
        val lowBattery = RgbPowerPolicy.resolveEffectiveProfile(
            mode = RgbPowerMode.SMART_AUTO,
            isPlaying = true,
            ultraDimMode = false,
            batteryPercent = 18,
            isCharging = false,
            isSystemPowerSave = false,
            pausedDurationMs = 0L
        )
        assertEquals(50L, lowBattery.frameIntervalMs)
        assertFalse(lowBattery.enableAmbientWash)
        assertFalse(lowBattery.enableCometTrails)
        assertTrue(lowBattery.brightness <= 0.25f)

        // 4. Charging unlocks smoother frame pacing & Ultra-Dim overrides brightness to 0.06f
        val chargingProfile = RgbPowerPolicy.resolveEffectiveProfile(
            mode = RgbPowerMode.SMART_AUTO,
            isPlaying = true,
            ultraDimMode = true,
            batteryPercent = 40,
            isCharging = true,
            isSystemPowerSave = false,
            pausedDurationMs = 0L
        )
        assertEquals(22L, chargingProfile.frameIntervalMs)
        assertEquals(0.06f, chargingProfile.brightness)
        assertTrue(chargingProfile.keepScreenOn)

        // 5. Mode cycling works cleanly
        assertEquals(RgbPowerMode.ECO_SAVER, RgbPowerMode.SMART_AUTO.next())
        assertEquals(RgbPowerMode.MAX_GLOW, RgbPowerMode.ECO_SAVER.next())
        assertEquals(RgbPowerMode.SMART_AUTO, RgbPowerMode.MAX_GLOW.next())
    }
}
