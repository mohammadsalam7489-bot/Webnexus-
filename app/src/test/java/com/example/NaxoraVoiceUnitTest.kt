package com.example

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.music.LrcLyricsParser
import com.example.data.music.MusicPlaylist
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.ui.components.music.VoiceVisualizerMath
import com.example.voice.AssistantPhase
import com.example.voice.context.ConversationalContextManager
import com.example.voice.nlu.MultilingualNluEngine
import com.example.voice.nlu.NaxoraVoiceIntent
import com.example.voice.search.FreeFireGamingCatalog
import com.example.voice.search.VoiceMusicSearchEngine
import com.example.voice.service.NaxoraVoiceService
import com.example.voice.stt.VoiceLanguageOption
import com.example.voice.tts.NaxoraPersonalityPhrases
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
}
