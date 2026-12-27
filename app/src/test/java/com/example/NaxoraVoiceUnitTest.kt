package com.example

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.music.BlockedTracksStore
import com.example.data.music.LrcLyricsParser
import com.example.data.music.LyricMatchLogic
import com.example.data.music.LyricSongHint
import com.example.data.music.MusicAiDjService
import com.example.data.music.MusicPlaylist
import com.example.data.music.TasteProfileSummary
import com.example.data.music.TrackFilterLogic
import com.example.data.music.MadeForYouMix
import com.example.data.music.MusicTasteLogic
import com.example.data.update.GitHubUpdateLogic
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.ui.components.WinterFrostIdleMath
import com.example.ui.components.music.VoiceVisualizerMath
import com.example.ui.components.music.assignUniqueMixArtworks
import com.example.voice.AssistantPhase
import com.example.voice.context.ConversationalContextManager
import com.example.voice.nlu.MultilingualNluEngine
import com.example.voice.nlu.NaxoraVoiceIntent
import com.example.voice.search.FreeFireGamingCatalog
import com.example.voice.search.VoiceMusicSearchEngine
import com.example.voice.service.NaxoraVoiceService
import com.example.voice.service.NaxoraVoiceTileService
import com.example.voice.stt.VoiceLanguageOption
import com.example.voice.tts.NaxoraPersonalityPhrases
import com.example.voice.tts.NaxoraTtsVoiceSelector
import com.example.voice.tts.TtsVoiceDescriptor
import com.example.voice.wakeword.WakeWordGuard
import com.example.voice.wakeword.WakeWordMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NaxoraVoiceUnitTest {

    @Test
    fun wakeWordMatcher_detectsHeyAndHelloNaxoraWithInlineCommands() {
        val bareHey = WakeWordMatcher.evaluate("Hey Naxora")
        assertTrue(bareHey.matched)
        assertEquals("Hey Naxora", bareHey.wakePhrase)
        assertNull(bareHey.trailingCommand)

        val bareHello = WakeWordMatcher.evaluate("Hello Naxora!")
        assertTrue(bareHello.matched)
        assertEquals("Hello Naxora", bareHello.wakePhrase)
        assertNull(bareHello.trailingCommand)

        val punctuatedHello = WakeWordMatcher.evaluate("Hello! Naxora")
        assertTrue(punctuatedHello.matched)
        assertEquals("Hello Naxora", punctuatedHello.wakePhrase)

        val inlineHoney = WakeWordMatcher.evaluate("Hey Naxora, please play a party song by Yo Yo Honey Singh.")
        assertTrue(inlineHoney.matched)
        assertTrue(inlineHoney.trailingCommand!!.contains("Yo Yo Honey Singh"))

        val hindiWake = WakeWordMatcher.evaluate("हे नक्सोरा अगला गाना चलाओ")
        assertTrue(hindiWake.matched)
        assertEquals("अगला गाना चलाओ", hindiWake.trailingCommand)

        val randomNoise = WakeWordMatcher.evaluate("play some background rain music please")
        assertFalse(randomNoise.matched)
    }

    @Test
    fun voiceVisualizerMath_reactsToRmsAndSpeakingPhases() {
        val quietListening = VoiceVisualizerMath.computeRadialSpokeAmplitude(
            spokeIndex = 0,
            totalSpokes = 32,
            phase = AssistantPhase.LISTENING_COMMAND,
            smoothedRms = 0.0f,
            waveTimeRad = 1.0f
        )
        val loudListening = VoiceVisualizerMath.computeRadialSpokeAmplitude(
            spokeIndex = 0,
            totalSpokes = 32,
            phase = AssistantPhase.LISTENING_COMMAND,
            smoothedRms = 0.9f,
            waveTimeRad = 1.0f
        )
        assertTrue(loudListening > quietListening)

        val barSpeaking = VoiceVisualizerMath.computeBarAmplitude(
            barIndex = 9,
            totalBars = 18,
            phase = AssistantPhase.SPEAKING_RESPONSE,
            smoothedRms = 0f,
            waveTimeRad = 0.8f
        )
        assertTrue(barSpeaking in 0.12f..1.0f)
    }

    @Test
    fun multilingualProfiles_coverAll13PriorityIndianLanguagesAndHinglish() {
        val tags = VoiceLanguageOption.entries.map { it.bcp47Tag }.toSet()
        val expected = setOf(
            "hi-IN", "pa-IN", "bn-IN", "ta-IN", "te-IN", "mr-IN",
            "gu-IN", "kn-IN", "ml-IN", "or-IN", "as-IN", "ur-IN", "en-IN"
        )
        assertTrue(tags.containsAll(expected))
        assertTrue(VoiceLanguageOption.entries.any { it == VoiceLanguageOption.HINGLISH })
        assertEquals(VoiceLanguageOption.PUNJABI, VoiceLanguageOption.fromBcp47("pa-IN"))
        assertEquals(VoiceLanguageOption.BENGALI, VoiceLanguageOption.fromBcp47("bn-IN"))
        assertEquals(VoiceLanguageOption.TAMIL, VoiceLanguageOption.fromBcp47("ta-IN"))
    }

    @Test
    fun conversationalContextManager_preservesPendingClarificationAndClearsOnPlay() {
        val manager = ConversationalContextManager()
        manager.setPreferredLanguage(VoiceLanguageOption.HINGLISH)
        manager.appendUserTurn("I want some party music.")
        manager.setPendingClarification(
            topic = "party music",
            options = listOf("Bollywood party songs", "Punjabi party songs"),
            detectedLanguageTag = "en-IN"
        )
        manager.appendAssistantTurn("Great! Do you want Bollywood party songs or Punjabi party songs?")

        val ctxBefore = manager.buildPromptContext(
            availablePlaylistNames = listOf("Gym Phonk", "Late Night Drive"),
            isGamingModeActive = false
        )
        assertTrue(ctxBefore.contains("PENDING CLARIFICATION"))
        assertTrue(ctxBefore.contains("Bollywood party songs OR Punjabi party songs"))
        assertTrue(ctxBefore.contains("Gym Phonk"))

        manager.recordResolvedMusicFocus(
            mood = MusicMood.PARTY_DJ,
            genre = "Punjabi",
            query = "Punjabi party songs",
            clearPendingClarification = true
        )
        val ctxAfter = manager.buildPromptContext(emptyList(), isGamingModeActive = true)
        assertFalse(ctxAfter.contains("PENDING CLARIFICATION"))
        assertTrue(ctxAfter.contains("Free Fire Gaming Mode Active: true"))
        assertEquals("Punjabi party songs", manager.state.value.lastQuery)
    }

    @Test
    fun nluParser_parsesMultilingualAndFollowUpJsonCleanly() {
        val punjabiFollowUpJson = """
            {
              "intent": "PLAY_MOOD",
              "searchQuery": "Punjabi party songs",
              "songTitle": "",
              "artistName": "",
              "albumOrMovie": "",
              "genre": "Punjabi",
              "mood": "PARTY_DJ",
              "playlistName": "",
              "detectedLanguageTag": "en-IN",
              "spokenResponse": "Got it! Playing Punjabi party music.",
              "pendingClarificationTopic": "",
              "clarificationOptions": [],
              "expectsFollowUpMic": false,
              "volumeDeltaSteps": 2,
              "targetVolumePercent": -1
            }
        """.trimIndent()

        val parsed = MultilingualNluEngine.parseNluDecisionJson(punjabiFollowUpJson, VoiceLanguageOption.AUTO)
        assertEquals(NaxoraVoiceIntent.PLAY_MOOD, parsed.intent)
        assertEquals("Punjabi party songs", parsed.searchQuery)
        assertEquals(MusicMood.PARTY_DJ, parsed.mood)
        assertFalse(parsed.expectsFollowUpMic)

        val ffJson = """
            {
              "intent": "PLAY_FREE_FIRE_MODE",
              "searchQuery": "Free Fire phonk mix",
              "songTitle": "",
              "artistName": "",
              "albumOrMovie": "",
              "genre": "Phonk",
              "mood": "WORKOUT_PHONK",
              "playlistName": "",
              "detectedLanguageTag": "hi-IN",
              "spokenResponse": "Free Fire gaming music chalu kar rahi hoon!",
              "pendingClarificationTopic": "",
              "clarificationOptions": [],
              "expectsFollowUpMic": false,
              "volumeDeltaSteps": 2,
              "targetVolumePercent": -1
            }
        """.trimIndent()
        val parsedFf = MultilingualNluEngine.parseNluDecisionJson(ffJson, VoiceLanguageOption.HINGLISH)
        assertEquals(NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE, parsedFf.intent)
        assertEquals(MusicMood.WORKOUT_PHONK, parsedFf.mood)
    }

    @Test
    fun freeFireCatalog_hasExactly50UniqueGamingTracks() {
        val specs = FreeFireGamingCatalog.curated50Specs
        assertEquals(50, specs.size)
        assertEquals(50, specs.map { it.id }.toSet().size)
        assertEquals(50, specs.map { it.index }.toSet().size)
        assertTrue(specs.all { it.searchQuery.isNotBlank() && it.bpm in 95..170 })

        val seeds = FreeFireGamingCatalog.buildSeedTracks()
        assertEquals(50, seeds.size)
        assertTrue(seeds.all { it.id.startsWith("ff_") && it.isFullStream })
    }

    @Test
    fun voiceSearchAndPersonality_workAccurately() {
        val pl = MusicPlaylist(
            id = "pl_1",
            name = "Late Night Punjabi",
            description = "Drive mix",
            coverColorHex = 0xFF24E38BL,
            tracks = listOf(
                MusicTrack(
                    id = "s1",
                    title = "295",
                    artist = "Sidhu Moose Wala",
                    album = "Moosetape",
                    mood = MusicMood.PUNJABI,
                    language = "Punjabi",
                    durationLabel = "4:30",
                    durationMillis = 270_000L,
                    bpm = 126,
                    artworkUrl = null,
                    previewAudioUrl = "https://example.com/295.mp3",
                    externalListenUrl = "",
                    accentHex = 0xFF24E38BL
                )
            )
        )
        assertEquals("pl_1", VoiceMusicSearchEngine.findBestPlaylist("late night", listOf(pl))?.id)
        assertEquals("Hi! What's the mood today?", NaxoraPersonalityPhrases.wakeGreeting("en-IN"))
    }

    @Test
    fun manifest_declaresMicrophoneServiceAndPermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES
        )
        val perms = pkgInfo.requestedPermissions.orEmpty().toSet()
        assertTrue(perms.contains(Manifest.permission.RECORD_AUDIO))
        assertTrue(perms.contains(Manifest.permission.FOREGROUND_SERVICE))
        assertTrue(perms.contains(Manifest.permission.FOREGROUND_SERVICE_MICROPHONE))
        assertTrue(perms.contains(Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK))

        val serviceInfo = runCatching {
            pm.getServiceInfo(ComponentName(context, NaxoraVoiceService::class.java), 0)
        }.getOrNull()
        assertNotNull(serviceInfo)
    }

    @Test
    fun fastLocalNlu_resolvesHindiHinglishAndEnglishPlaybackControls() {
        val nextTrack = MultilingualNluEngine.tryResolveFastLocalDecision(
            utterance = "Hey Naxora, agla gaana",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(nextTrack)
        assertEquals(NaxoraVoiceIntent.NEXT_TRACK, nextTrack?.intent)
        assertEquals("hi-IN", nextTrack?.detectedLanguageTag)

        val volDown = MultilingualNluEngine.tryResolveFastLocalDecision(
            utterance = "volume thoda kam karo",
            preferredLanguage = VoiceLanguageOption.HINGLISH
        )
        assertNotNull(volDown)
        assertEquals(NaxoraVoiceIntent.VOLUME_DOWN, volDown?.intent)
        assertEquals(1, volDown?.volumeDeltaSteps)

        val pauseCmd = MultilingualNluEngine.tryResolveFastLocalDecision(
            utterance = "roko",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(pauseCmd)
        assertEquals(NaxoraVoiceIntent.PAUSE, pauseCmd?.intent)

        val shuffleOn = MultilingualNluEngine.tryResolveFastLocalDecision(
            utterance = "shuffle on",
            preferredLanguage = VoiceLanguageOption.ENGLISH
        )
        assertNotNull(shuffleOn)
        assertEquals(NaxoraVoiceIntent.SHUFFLE_ON, shuffleOn?.intent)

        val complexQuery = MultilingualNluEngine.tryResolveFastLocalDecision(
            utterance = "Arijit Singh ke sad songs sunne hain",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNull(complexQuery)
    }

    @Test
    fun streamUpgradeAndSyncedLrcParser_workCleanly() {
        val preview = "https://audio-ssl.itunes.apple.com/preview_123.m4a"
        val full = "https://aac.saavncdn.com/full_song_320.mp4"
        MusicOnlineSearchService.registerStreamUpgrade(preview, full)
        assertEquals(full, MusicOnlineSearchService.lookupUpgradedStreamUrl(preview))
        assertNull(MusicOnlineSearchService.lookupUpgradedStreamUrl("https://unknown.example.com/1.mp3"))

        val lrc = """
            [00:12.50]Tum hi ho ab tum hi ho
            [00:18.20]Zindagi ab tum hi ho
        """.trimIndent()
        val lines = LrcLyricsParser.parseLrc(lrc)
        assertEquals(2, lines.size)
        assertEquals(0, LrcLyricsParser.activeLineIndex(lines, 13_000L))
        assertEquals(1, LrcLyricsParser.activeLineIndex(lines, 19_000L))

        val variantWake = WakeWordMatcher.evaluate("Are naksara play Kesariya")
        assertTrue(variantWake.matched)
        assertEquals("play Kesariya", variantWake.trailingCommand)
    }

    @Test
    fun directMusicFallback_handlesPlayArtistMoodAndAppCheckErrors() {
        assertTrue(MultilingualNluEngine.isAppCheckFailure("Firebase App Check token is invalid."))
        assertFalse(MultilingualNluEngine.isAppCheckFailure("Network timeout"))

        val kesariya = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "Hey Naxora, Kesariya chalao",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(kesariya)
        assertEquals(NaxoraVoiceIntent.PLAY_SONG, kesariya?.intent)
        assertEquals("Kesariya", kesariya?.searchQuery)

        val punjabi = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "Punjabi songs",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(punjabi)
        assertEquals(MusicMood.PUNJABI, punjabi?.mood)

        val volSet = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "volume 40",
            preferredLanguage = VoiceLanguageOption.ENGLISH
        )
        assertNotNull(volSet)
        assertEquals(NaxoraVoiceIntent.VOLUME_SET, volSet?.intent)
        assertEquals(40, volSet?.targetVolumePercent)

        val ff = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "free fire phonk music",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(ff)
        assertEquals(NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE, ff?.intent)
    }

    @Test
    fun wakeWordGuard_preventsOwnSttTeardownSelfBlockAndDetectsPhoneCalls() {
        val sttEnd = 10_000L
        assertFalse(
            WakeWordGuard.shouldTreatAsExternalMicBusy(
                ourMicActive = false,
                activeRecordingCount = 1,
                audioMode = AudioManager.MODE_NORMAL,
                nowMs = sttEnd + 600L,
                lastOurSttEndedMs = sttEnd
            )
        )
        assertTrue(
            WakeWordGuard.shouldTreatAsExternalMicBusy(
                ourMicActive = false,
                activeRecordingCount = 1,
                audioMode = AudioManager.MODE_NORMAL,
                nowMs = sttEnd + WakeWordGuard.OWN_STT_TEARDOWN_GRACE_MS + 100L,
                lastOurSttEndedMs = sttEnd
            )
        )
        assertTrue(
            WakeWordGuard.shouldTreatAsExternalMicBusy(
                ourMicActive = false,
                activeRecordingCount = 0,
                audioMode = AudioManager.MODE_IN_CALL,
                nowMs = sttEnd + 100L,
                lastOurSttEndedMs = sttEnd
            )
        )
        assertTrue(WakeWordGuard.shouldPauseWakeForActiveMusic(isMusicActive = true))
        assertFalse(WakeWordGuard.shouldPauseWakeForActiveMusic(isMusicActive = false))
    }

    @Test
    fun expandedFallbackAndAiDjFallback_workWithoutPlayVerbsOrAppCheckErrors() {
        val bareSong = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "Hass Hass",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(bareSong)
        assertEquals(NaxoraVoiceIntent.PLAY_SONG, bareSong?.intent)
        assertEquals("Hass Hass", bareSong?.searchQuery)

        val discover = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "kuch naya sunao",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(discover)
        assertEquals(NaxoraVoiceIntent.DISCOVER_NEW, discover?.intent)

        val greetOnly = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "Hey Naxora",
            preferredLanguage = VoiceLanguageOption.AUTO
        )
        assertNotNull(greetOnly)
        assertEquals(NaxoraVoiceIntent.GREET, greetOnly?.intent)
        assertTrue(greetOnly?.expectsFollowUpMic == true)

        val safeErr = MultilingualNluEngine.sanitizeUserErrorMessage("Firebase App Check token is invalid.")
        assertFalse(safeErr.contains("App Check", ignoreCase = true))
        assertFalse(safeErr.contains("token is invalid", ignoreCase = true))

        val djFallback = MusicAiDjService.buildTasteDrivenFallbackScript(
            summary = TasteProfileSummary(
                topArtists = listOf("Diljit Dosanjh", "Arijit Singh"),
                topMoods = listOf(MusicMood.PUNJABI, MusicMood.ROMANTIC_LOVE)
            ),
            moodPromptOverride = null
        )
        assertTrue(djFallback.segments.size >= 4)
        assertTrue(djFallback.discoverWeeklyQueries.size >= 4)
    }

    @Test
    fun manifest_registersQuickSettingsTileAndMigratedHandsFreeDefaultOff() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tileInfo = runCatching {
            context.packageManager.getServiceInfo(ComponentName(context, NaxoraVoiceTileService::class.java), 0)
        }.getOrNull()
        assertNotNull(tileInfo)

        val prefs = context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
        assertFalse(prefs.getBoolean("naxora_wake_handsfree_v2", false))
    }

    @Test
    fun ttsVoiceSelector_prefersLocalHighQualityNeuralVoiceAndTempoFilterRejectsSpedUp() {
        val voices = listOf(
            TtsVoiceDescriptor("en-in-x-ahp-network", "en", "IN", 500, isNetworkRequired = true, hasMissingFeatures = false),
            TtsVoiceDescriptor("en-in-x-enc-local", "en", "IN", 400, isNetworkRequired = false, hasMissingFeatures = false),
            TtsVoiceDescriptor("en-in-x-low-local", "en", "IN", 200, isNetworkRequired = false, hasMissingFeatures = false)
        )
        assertEquals(
            "en-in-x-enc-local",
            NaxoraTtsVoiceSelector.selectBestVoiceName(voices, java.util.Locale("en", "IN"))
        )

        val spedUp = MusicTrack(
            id = "webyt_sped1",
            title = "Hass Hass (Sped Up)",
            artist = "Diljit Dosanjh",
            album = "YT",
            mood = MusicMood.PUNJABI,
            language = "Punjabi",
            durationLabel = "2:10",
            durationMillis = 130_000L,
            bpm = 140,
            artworkUrl = null,
            previewAudioUrl = "webyt://sped1",
            externalListenUrl = "",
            accentHex = 0xFF24E38BL,
            isOnlineLive = true,
            isFullStream = true
        )
        assertFalse(MusicOnlineSearchService.isOriginalFullVocalSong(spedUp))
        assertTrue(MusicOnlineSearchService.isOriginalFullVocalSong(spedUp, allowTempoVariants = true))
    }

    @Test
    fun alexaTasteAwareConversation_picksFavoriteArtistAndInjectsPromptContext() {
        val ctx = ConversationalContextManager()
        val taste = TasteProfileSummary(
            topArtists = listOf("Karan Aujla", "Arijit Singh"),
            topMoods = listOf(MusicMood.PUNJABI, MusicMood.ROMANTIC_LOVE),
            preferredBpm = 114,
            auraTitle = "Punjabi Pulse"
        )
        ctx.updateTasteProfile(taste)

        val promptContext = ctx.buildPromptContext(
            availablePlaylistNames = listOf("Late Night Drive"),
            isGamingModeActive = false
        )
        assertTrue(promptContext.contains("Karan Aujla"))
        assertTrue(promptContext.contains("114 BPM"))
        assertTrue(promptContext.contains("Punjabi Pulse"))

        val personalHit = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "meri pasand ka kuch bajao",
            preferredLanguage = VoiceLanguageOption.AUTO,
            tasteProfile = taste
        )
        assertNotNull(personalHit)
        assertEquals(NaxoraVoiceIntent.PLAY_ARTIST, personalHit?.intent)
        assertEquals("Karan Aujla", personalHit?.artistName)
        assertTrue(personalHit?.spokenResponse?.contains("Karan Aujla") == true)
        assertFalse(personalHit?.expectsFollowUpMic == true)

        val coldTasteMix = MultilingualNluEngine.tryResolveDirectMusicFallback(
            utterance = "mood fresh kar do",
            preferredLanguage = VoiceLanguageOption.AUTO,
            tasteProfile = null
        )
        assertNotNull(coldTasteMix)
        assertEquals(NaxoraVoiceIntent.DISCOVER_NEW, coldTasteMix?.intent)
        assertFalse(coldTasteMix?.expectsFollowUpMic == true)
    }

    @Test
    fun winterFrostIdleMath_rampsAfterIdleAndMeltsOnTouch() {
        assertEquals(0f, WinterFrostIdleMath.computeTargetFreezeFraction(0L, enabled = true), 0.001f)
        assertEquals(0f, WinterFrostIdleMath.computeTargetFreezeFraction(WinterFrostIdleMath.IDLE_DELAY_MS - 100L, enabled = true), 0.001f)

        val midRamp = WinterFrostIdleMath.computeTargetFreezeFraction(
            elapsedIdleMs = WinterFrostIdleMath.IDLE_DELAY_MS + (WinterFrostIdleMath.FREEZE_RAMP_MS / 2L),
            enabled = true
        )
        assertTrue(midRamp in 0.45f..0.55f)

        val fullFrost = WinterFrostIdleMath.computeTargetFreezeFraction(
            elapsedIdleMs = WinterFrostIdleMath.IDLE_DELAY_MS + WinterFrostIdleMath.FREEZE_RAMP_MS + 2_000L,
            enabled = true
        )
        assertEquals(1f, fullFrost, 0.001f)
        assertEquals(0f, WinterFrostIdleMath.computeTargetFreezeFraction(50_000L, enabled = false), 0.001f)

        assertTrue(WinterFrostIdleMath.computeHouseStageProgress(0.6f) >= 0.99f)
        assertTrue(WinterFrostIdleMath.computeHouseStageProgress(0.2f) in 0.2f..0.5f)
        assertTrue(WinterFrostIdleMath.shouldAcceptMeltRipple(0.25f))
        assertFalse(WinterFrostIdleMath.shouldAcceptMeltRipple(0f))
    }

    private fun testTrack(
        id: String,
        title: String,
        artist: String = "Arijit Singh",
        language: String = "Hindi",
        mood: MusicMood = MusicMood.ROMANTIC_LOVE
    ) = MusicTrack(
        id = id,
        title = title,
        artist = artist,
        album = "Single",
        mood = mood,
        language = language,
        durationLabel = "3:40",
        durationMillis = 220_000L,
        bpm = 96,
        artworkUrl = null,
        previewAudioUrl = "https://example.com/$id.mp3",
        externalListenUrl = "",
        accentHex = 0xFF24E38BL,
        isOnlineLive = true,
        isFullStream = true
    )

    @Test
    fun canonicalTitleKey_collapsesSameSongVariantsAndRemixes() {
        val k1 = TrackFilterLogic.canonicalTitleKey("Kesariya (From \"Brahmastra\")")
        val k2 = TrackFilterLogic.canonicalTitleKey("Kesariya - Lofi Slowed Reverb")
        val k3 = TrackFilterLogic.canonicalTitleKey("Kesariya (Official Video) ft. Pritam")
        val k4 = TrackFilterLogic.canonicalTitleKey("Kesariya")
        assertEquals(k4, k1)
        assertEquals(k4, k2)
        assertEquals(k4, k3)
    }

    @Test
    fun sameLanguageMoodQueue_deduplicatesAndPrioritizesMatchingLanguageAndMood() {
        val lead = testTrack("lead", "Kesariya", "Arijit Singh", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)
        val duplicateCover = testTrack("dup1", "Kesariya (Acoustic Cover)", "Other Singer", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)
        val duplicateRemix = testTrack("dup2", "Kesariya - DJ Remix", "Club DJ", language = "Hindi", mood = MusicMood.PARTY_DJ)
        val englishPop = testTrack("en1", "Blinding Lights", "The Weeknd", language = "English", mood = MusicMood.PARTY_DJ)
        val punjabiParty = testTrack("pa1", "Softly", "Karan Aujla", language = "Punjabi", mood = MusicMood.PUNJABI)
        val hindiSad = testTrack("hi_sad", "Channa Mereya", "Arijit Singh", language = "Hindi", mood = MusicMood.SAD_HEARTBREAK)
        val hindiRomantic = testTrack("hi_rom", "Tum Hi Ho", "Arijit Singh", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)

        val queue = TrackFilterLogic.buildSameLanguageMoodQueue(
            leadTrack = lead,
            candidatePool = listOf(duplicateCover, englishPop, punjabiParty, duplicateRemix, hindiSad, hindiRomantic)
        )

        // Lead track stays first and NO duplicate Kesariya variants appear anywhere
        assertEquals("lead", queue.first().id)
        assertEquals(1, queue.count { TrackFilterLogic.canonicalTitleKey(it.title) == "kesariya" })

        // Same language + same mood ranks first after lead, then same language, then other languages
        assertEquals("hi_rom", queue[1].id)
        assertEquals("hi_sad", queue[2].id)
    }

    @Test
    fun blockedTracksStore_blocksByIdAndCanonicalKeyAndRestoresOnUnblock() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = BlockedTracksStore(context)
        store.unblockAll()

        val blockedSong = testTrack("saavn_123", "Bad Song (Official Video)", "Some Artist", language = "Hindi")
        val sameSongOtherMirror = testTrack("webyt_999", "Bad Song - Lofi Mix", "Some Artist", language = "Hindi")
        val allowedSong = testTrack("saavn_456", "Good Song", "Good Artist", language = "Hindi")

        store.block(blockedSong)
        val ids = store.loadBlockedIds()
        val keys = store.loadBlockedKeys()

        assertTrue(store.isBlocked(blockedSong))
        assertTrue(store.isBlocked(sameSongOtherMirror))
        assertFalse(store.isBlocked(allowedSong))

        val filtered = TrackFilterLogic.filterOutBlocked(
            listOf(blockedSong, sameSongOtherMirror, allowedSong),
            ids,
            keys
        )
        assertEquals(listOf("saavn_456"), filtered.map { it.id })

        store.unblock(blockedSong.id)
        assertFalse(store.isBlocked(blockedSong))
        assertFalse(store.isBlocked(sameSongOtherMirror))
        assertEquals(3, TrackFilterLogic.filterOutBlocked(
            listOf(blockedSong, sameSongOtherMirror, allowedSong),
            store.loadBlockedIds(),
            store.loadBlockedKeys()
        ).size)
    }

    @Test
    fun titlesAreTooSimilar_blocksSahibaVariantsWhileAllowingDifferentSongs() {
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Sahiba (Phillauri)"))
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "O Sahiba"))
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Sahiba Aye Ghar"))
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Mere Sahiba"))
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Saahiba"))
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Sahiba Reprise"))
        assertTrue(TrackFilterLogic.titlesAreTooSimilar("Tum Hi Ho", "Tum Hi Ho (Sad Version)"))

        assertFalse(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Faasle"))
        assertFalse(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Samjho Na"))
        assertFalse(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Jo Tum Mere Ho"))
        assertFalse(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Husn"))
        assertFalse(TrackFilterLogic.titlesAreTooSimilar("Sahiba", "Channa Mereya"))

        val lead = testTrack("s1", "Sahiba", "Aditya Rikhari", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)
        val queue = TrackFilterLogic.buildSameLanguageMoodQueue(
            leadTrack = lead,
            candidatePool = listOf(
                testTrack("s2", "O Sahiba", "Other Singer", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE),
                testTrack("s3", "Sahiba Aye Ghar", "Phillauri Cast", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE),
                testTrack("s4", "Saahiba", "Indie Artist", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE),
                testTrack("s5", "Mere Sahiba", "Unknown", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE),
                testTrack("d1", "Jo Tum Mere Ho", "Anuv Jain", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE),
                testTrack("d2", "Faasle", "Aditya Rikhari", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE),
                testTrack("d3", "Husn", "Anuv Jain", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)
            ),
            extraBlockedTitleHints = setOf("Sahiba")
        )
        assertEquals(listOf("s1", "d1", "d2", "d3"), queue.map { it.id })
    }

    @Test
    fun lyricMatchLogic_triggersForLyricLinesAndSkipsExactTitles() {
        val exactSahiba = listOf(testTrack("1", "Sahiba", "Aditya Rikhari", language = "Hindi"))
        assertFalse(LyricMatchLogic.needsLyricResolution("Sahiba", exactSahiba))

        val weakHitForLyric = listOf(testTrack("2", "Pal", "Other Singer", language = "Hindi"))
        assertTrue(LyricMatchLogic.needsLyricResolution("pal pal jeena muhal", weakHitForLyric))
        assertTrue(LyricMatchLogic.needsLyricResolution("jo tu mera humdard hai", emptyList()))
        assertTrue(LyricMatchLogic.needsLyricResolution("woh lamhe woh baatein", weakHitForLyric))
        assertTrue(LyricMatchLogic.looksLikeLyricPhrase("jo tu mera humdard hai"))
        assertFalse(LyricMatchLogic.looksLikeLyricPhrase("Sahiba"))
    }

    @Test
    fun lyricMatchLogic_scoresLrclibLyricsAndParsesAiJsonAndBoostsConsensus() {
        val lyrics = """
            Pal pal jeena muhal mera tere bina
            Yeh saare nashe bekaar teri aankhon ke siwa
        """.trimIndent()
        val exactScore = LyricMatchLogic.scoreLrclibLyricHit(
            query = "pal pal jeena muhal",
            trackName = "Pal Pal",
            artistName = "Afusic",
            lyricsText = lyrics
        )
        val unrelatedScore = LyricMatchLogic.scoreLrclibLyricHit(
            query = "pal pal jeena muhal",
            trackName = "Blinding Lights",
            artistName = "The Weeknd",
            lyricsText = "I been tryna call I been on my own for long enough"
        )
        assertTrue(exactScore > 500)
        assertEquals(0, unrelatedScore)

        val aiJson = """
            ```json
            {"matches":[{"title":"Pal Pal","artist":"Afusic","confidence":92},{"title":"Low Conf","artist":"X","confidence":25}]}
            ```
        """.trimIndent()
        val parsed = LyricMatchLogic.parseAiHintsJson(aiJson)
        assertEquals(1, parsed.size)
        assertEquals("Pal Pal", parsed[0].title)
        assertEquals("Afusic", parsed[0].artist)

        val merged = LyricMatchLogic.mergeAndDedupeHints(
            aiHints = parsed,
            lrclibHints = listOf(
                LyricSongHint(title = "Pal Pal", artist = "Afusic", source = "lrclib", confidence = 90),
                LyricSongHint(title = "Different Song", artist = "Other", source = "lrclib", confidence = 85)
            )
        )
        assertEquals("Pal Pal", merged.first().title)
        assertEquals("both", merged.first().source)
        assertTrue(merged.first().confidence > 95)
    }

    @Test
    fun gitHubUpdateLogic_comparesCiTagsAndAvoidsSelfPromptingInstalledBuild() {
        assertTrue(GitHubUpdateLogic.isNewerRelease("1.0.0", "v1.0.14-20261226153012"))
        assertTrue(GitHubUpdateLogic.isNewerRelease("1.0.14", "v1.0.15-20261226160000"))
        assertTrue(GitHubUpdateLogic.isNewerRelease("1.0.14", "v1.1.0"))
        assertTrue(
            GitHubUpdateLogic.isNewerRelease("v1.0.14-20261226100000", "v1.0.14-20261226153012")
        )
        // Freshly installed CI APK has versionName "1.0.14" (without timestamp suffix)
        assertFalse(GitHubUpdateLogic.isNewerRelease("1.0.14", "v1.0.14-20261226153012"))
        assertFalse(GitHubUpdateLogic.isNewerRelease("1.0.16", "v1.0.15-20261226153012"))
        assertEquals("v1.0.14", GitHubUpdateLogic.formatDisplayVersion("v1.0.14-20261226153012"))
        assertEquals("v1.0.0", GitHubUpdateLogic.formatDisplayVersion("1.0.0"))
    }

    @Test
    fun gitHubUpdateLogic_parsesReleaseJsonAndValidatesGitHubUrls() {
        val sampleJson = """
            {
              "tag_name": "v1.0.21-20261226153012",
              "name": "Naxora Music v1.0.21-20261226153012",
              "body": "## Fixes\nAdded lyric-to-song search and update checker.",
              "html_url": "https://github.com/mohammadsalam7489-bot/Naxora-Music/releases/tag/v1.0.21-20261226153012",
              "published_at": "2026-12-26T15:30:12Z",
              "draft": false,
              "assets": [
                {
                  "name": "NaxoraMusic-v1.0.21-20261226153012.apk",
                  "browser_download_url": "https://github.com/mohammadsalam7489-bot/Naxora-Music/releases/download/v1.0.21-20261226153012/NaxoraMusic-v1.0.21-20261226153012.apk"
                }
              ]
            }
        """.trimIndent()

        val release = GitHubUpdateLogic.parseReleaseJson(
            sampleJson,
            "https://github.com/mohammadsalam7489-bot/Naxora-Music/releases/latest"
        )
        assertNotNull(release)
        assertEquals("v1.0.21-20261226153012", release!!.tagName)
        assertEquals("2026-12-26", release.publishedAt)
        assertTrue(release.apkDownloadUrl!!.endsWith(".apk"))
        assertEquals(release.apkDownloadUrl, release.preferredOpenUrl)
        assertFalse(release.notes.startsWith("##"))

        assertTrue(GitHubUpdateLogic.isSafeGitHubUrl("https://github.com/mohammadsalam7489-bot/Naxora-Music/releases/latest"))
        assertFalse(GitHubUpdateLogic.isSafeGitHubUrl("http://github.com/evil/repo"))
        assertFalse(GitHubUpdateLogic.isSafeGitHubUrl("https://evil.example.com/fake.apk"))

        val draftJson = """{"tag_name":"v1.0.99","draft":true}"""
        assertNull(
            GitHubUpdateLogic.parseReleaseJson(
                draftJson,
                "https://github.com/mohammadsalam7489-bot/Naxora-Music/releases/latest"
            )
        )
    }

    @Test
    fun madeForYouStations_neverRepeatSameArtworkAcrossCards() {
        val teriOre = testTrack("t1", "Teri Ore", "Shreya Ghoshal", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)
            .copy(artworkUrl = "https://img.example.com/teri_ore.jpg")
        val kesariya = testTrack("t2", "Kesariya", "Arijit Singh", language = "Hindi", mood = MusicMood.ROMANTIC_LOVE)
            .copy(artworkUrl = "https://img.example.com/kesariya.jpg")
        val softly = testTrack("t3", "Softly", "Karan Aujla", language = "Punjabi", mood = MusicMood.PUNJABI)
            .copy(artworkUrl = "https://img.example.com/softly.jpg")
        val husn = testTrack("t4", "Husn", "Anuv Jain", language = "Hindi", mood = MusicMood.LOFI_CHILL)
            .copy(artworkUrl = "https://img.example.com/husn.jpg")

        val summary = MusicTasteLogic.computeTasteProfile(emptyList(), emptyList(), emptySet())
        val mixes = MusicTasteLogic.generateMadeForYouMixes(summary, listOf(teriOre, kesariya, softly, husn))

        val assigned = assignUniqueMixArtworks(
            mixes = mixes,
            reservedArtworks = setOf("https://img.example.com/teri_ore.jpg"),
            fallbackArtworks = listOf(
                "https://img.example.com/kesariya.jpg",
                "https://img.example.com/softly.jpg",
                "https://img.example.com/husn.jpg"
            )
        )
        val nonNullArts = assigned.values.filterNotNull()
        assertFalse(nonNullArts.contains("https://img.example.com/teri_ore.jpg"))
        assertEquals(nonNullArts.size, nonNullArts.distinct().size)

        // When only a single song exists in the entire pool, do NOT duplicate its image onto every card
        val singleSongMixes = listOf(
            MadeForYouMix("m1", "Mix 1", "", MusicMood.BOLLYWOOD, emptyList(), 0xFF24E38BL, listOf(teriOre)),
            MadeForYouMix("m2", "Mix 2", "", MusicMood.BOLLYWOOD, emptyList(), 0xFF2CE6FFL, listOf(teriOre))
        )
        val singleAssigned = assignUniqueMixArtworks(singleSongMixes)
        assertEquals("https://img.example.com/teri_ore.jpg", singleAssigned["m1"])
        assertNull(singleAssigned["m2"])
    }

    @Test
    fun buildFallbackStreamQueries_stripsYoutubeAndMovieNoiseForRecovery() {
        val ytQueries = MusicOnlineSearchService.buildFallbackStreamQueries(
            title = "Dilwa Le Ja Rumaal Mein | Full Song (Official Video)",
            artist = "Pawan Singh • YT Music Full Audio"
        )
        assertTrue(ytQueries.any { it.equals("Dilwa Le Ja Rumaal Mein Pawan Singh", ignoreCase = true) })
        assertTrue(ytQueries.any { it.equals("Dilwa Le Ja Rumaal Mein", ignoreCase = true) })
        assertFalse(ytQueries.any { it.contains("YT Music", ignoreCase = true) })
        assertFalse(ytQueries.any { it.contains("Official Video", ignoreCase = true) })

        val movieQueries = MusicOnlineSearchService.buildFallbackStreamQueries(
            title = "Shararat (From \"Dhurandhar\")",
            artist = "Shashwat Sachdev, Madhubanti Bagchi"
        )
        assertTrue(movieQueries.any { it.equals("Shararat Shashwat Sachdev", ignoreCase = true) })
        assertTrue(movieQueries.any { it.equals("Shararat", ignoreCase = true) })
    }

    @Test
    fun directJioSaavn_decryptsAndParsesPlayable320kbpsTrack() {
        val sampleEnc = "ID2ieOjCrwfgWvL5sXl4B1ImC5QfbsDy+6XJTDVgBbvpa+c5FBH77Q9qxNNThW6A1KmsAyTZm08fySaaCB9ZZhw7tS9a8Gtq"
        val decrypted = MusicOnlineSearchService.decryptJioSaavnMediaUrl(sampleEnc, has320kbps = true)
        assertNotNull(decrypted)
        assertEquals(
            "https://aac.saavncdn.com/475/e41aa39fdc4b484d5dd3c976a59c72fb_320.mp4",
            decrypted!!.first
        )
        assertEquals("320kbps", decrypted.second)

        val normalized = MusicOnlineSearchService.normalizeSaavnStreamUrl(
            "https://web.saavncdn.com/475/e41aa39fdc4b484d5dd3c976a59c72fb_320.mp4?Expires=123&Signature=abc"
        )
        assertEquals(
            "https://aac.saavncdn.com/475/e41aa39fdc4b484d5dd3c976a59c72fb_320.mp4",
            normalized
        )

        val directJson = """
            {
              "results": [
                {
                  "id": "KPUyEuLS",
                  "title": "Shararat",
                  "subtitle": "Jasmine Sandlas, Shashwat Sachdev - Dhurandhar",
                  "type": "song",
                  "language": "hindi",
                  "year": "2025",
                  "image": "https://c.saavncdn.com/475/Dhurandhar-Hindi-2025-150x150.jpg",
                  "more_info": {
                    "album": "Dhurandhar",
                    "duration": "224",
                    "320kbps": "true",
                    "encrypted_media_url": "$sampleEnc",
                    "artistMap": {
                      "primary_artists": [
                        {"name": "Jasmine Sandlas"},
                        {"name": "Shashwat Sachdev"}
                      ]
                    }
                  }
                }
              ]
            }
        """.trimIndent()
        val parsed = MusicOnlineSearchService.parseDirectJioSaavnJson(directJson)
        assertEquals(1, parsed.size)
        assertEquals("saavn_KPUyEuLS", parsed[0].id)
        assertEquals("Shararat", parsed[0].title)
        assertEquals("Jasmine Sandlas, Shashwat Sachdev", parsed[0].artist)
        assertEquals("https://aac.saavncdn.com/475/e41aa39fdc4b484d5dd3c976a59c72fb_320.mp4", parsed[0].previewAudioUrl)
        assertEquals("https://c.saavncdn.com/475/Dhurandhar-Hindi-2025-500x500.jpg", parsed[0].artworkUrl)
        assertTrue(parsed[0].isFullStream)
    }
}
