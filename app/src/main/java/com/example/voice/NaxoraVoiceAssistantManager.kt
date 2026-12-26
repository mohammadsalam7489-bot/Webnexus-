package com.example.voice

import android.content.Context
import android.util.Log
import androidx.media3.common.Player
import com.example.analytics.AnalyticsTracker
import com.example.model.MusicTrack
import com.example.service.MusicAudioFxController
import com.example.voice.context.ConversationalContextManager
import com.example.voice.context.VoiceConversationState
import com.example.voice.nlu.MultilingualNluEngine
import com.example.voice.nlu.NaxoraNluDecision
import com.example.voice.nlu.NaxoraVoiceIntent
import com.example.voice.nlu.NluResult
import com.example.voice.playback.PlaybackExecutionResult
import com.example.voice.playback.VoicePlaybackBridge
import com.example.voice.playback.VoicePlaybackController
import com.example.voice.search.VoiceMusicSearchEngine
import com.example.voice.stt.SpeechErrorKind
import com.example.voice.stt.SpeechToTextEngine
import com.example.voice.stt.VoiceLanguageOption
import com.example.voice.tts.NaxoraPersonalityPhrases
import com.example.voice.tts.NaxoraTtsEngine
import com.example.voice.wakeword.WakeWordDetectionEngine
import com.example.voice.wakeword.WakeWordMatch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AssistantPhase {
    IDLE,
    WAKE_LISTENING,
    GREETING_SPEAKING,
    LISTENING_COMMAND,
    THINKING,
    EXECUTING_MUSIC,
    SPEAKING_RESPONSE,
    ERROR
}

data class VoiceAssistantUiState(
    val phase: AssistantPhase = AssistantPhase.IDLE,
    val isWakeWordActive: Boolean = false,
    val isGamingModeActive: Boolean = false,
    val selectedLanguage: VoiceLanguageOption = VoiceLanguageOption.AUTO,
    val partialTranscript: String = "",
    val micRmsLevel: Float = 0f,
    val lastError: String? = null,
    val statusHeadline: String = "Tap the orb or say \"Hey Naxora\"",
    val wakeStatusNote: String = "Wake word standby",
    val conversationState: VoiceConversationState = VoiceConversationState()
)

/**
 * Central Voice Assistant Coordinator uniting all 7 modules:
 * 1. [WakeWordDetectionEngine]
 * 2. [SpeechToTextEngine]
 * 3. [MultilingualNluEngine]
 * 4. [ConversationalContextManager]
 * 5. [VoiceMusicSearchEngine]
 * 6. [VoicePlaybackController]
 * 7. [NaxoraTtsEngine]
 *
 * Shared process-wide so both the in-app UI and background [com.example.voice.service.NaxoraVoiceService]
 * share live state seamlessly without duplicating audio/STT listeners.
 */
class NaxoraVoiceAssistantManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val sttEngine = SpeechToTextEngine(appContext)
    private val wakeSttEngine = SpeechToTextEngine(appContext)
    val wakeWordEngine = WakeWordDetectionEngine(appContext, wakeSttEngine)
    val contextManager = ConversationalContextManager()
    val playbackController = VoicePlaybackController(appContext)
    val ttsEngine = NaxoraTtsEngine(appContext)

    private val _uiState = MutableStateFlow(VoiceAssistantUiState())
    val uiState: StateFlow<VoiceAssistantUiState> = _uiState.asStateFlow()

    private var activeTurnJob: Job? = null

    init {
        scope.launch {
            contextManager.state.collect { conv ->
                _uiState.value = _uiState.value.copy(
                    conversationState = conv,
                    selectedLanguage = conv.preferredLanguage
                )
            }
        }
        scope.launch {
            sttEngine.rmsLevel.collect { rms ->
                if (_uiState.value.phase == AssistantPhase.LISTENING_COMMAND) {
                    _uiState.value = _uiState.value.copy(micRmsLevel = rms)
                }
            }
        }
        scope.launch {
            wakeWordEngine.micRmsLevel.collect { rms ->
                if (_uiState.value.phase == AssistantPhase.WAKE_LISTENING) {
                    _uiState.value = _uiState.value.copy(micRmsLevel = rms)
                }
            }
        }
        scope.launch {
            sttEngine.partialText.collect { partial ->
                if (_uiState.value.phase == AssistantPhase.LISTENING_COMMAND && partial.isNotBlank()) {
                    _uiState.value = _uiState.value.copy(partialTranscript = partial)
                }
            }
        }
        scope.launch {
            wakeWordEngine.statusNote.collect { note ->
                _uiState.value = _uiState.value.copy(wakeStatusNote = note)
            }
        }
    }

    fun attachPlaybackBridge(bridge: VoicePlaybackBridge) {
        playbackController.attachBridge(bridge)
    }

    fun detachPlaybackBridge(bridge: VoicePlaybackBridge) {
        playbackController.detachBridge(bridge)
    }

    fun setLanguage(option: VoiceLanguageOption) {
        contextManager.setPreferredLanguage(option)
        wakeWordEngine.updateLanguage(option)
        _uiState.value = _uiState.value.copy(selectedLanguage = option)
    }

    fun setGamingModeActive(active: Boolean) {
        _uiState.value = _uiState.value.copy(isGamingModeActive = active)
    }

    fun clearConversation() {
        contextManager.clearConversation()
    }

    fun startWakeWordLoop(gamingMode: Boolean = _uiState.value.isGamingModeActive) {
        setGamingModeActive(gamingMode)
        wakeWordEngine.start(
            language = _uiState.value.selectedLanguage,
            ecoMode = !gamingMode,
            listener = object : WakeWordDetectionEngine.Listener {
                override fun onWakeDetected(match: WakeWordMatch) {
                    handleWakeWordTriggered(match)
                }

                override fun onWakeEngineUnavailable(reason: String) {
                    val safeReason = MultilingualNluEngine.sanitizeUserErrorMessage(reason)
                    _uiState.value = _uiState.value.copy(
                        isWakeWordActive = false,
                        phase = AssistantPhase.ERROR,
                        lastError = safeReason,
                        statusHeadline = safeReason
                    )
                }
            }
        )
        if (wakeWordEngine.isEnabled.value) {
            _uiState.value = _uiState.value.copy(
                isWakeWordActive = true,
                phase = AssistantPhase.WAKE_LISTENING,
                lastError = null,
                statusHeadline = if (gamingMode) {
                    "Hands-Free Voice ON • Say \"Hey Naxora\""
                } else {
                    "Listening for \"Hey Naxora\""
                }
            )
        }
    }

    fun stopWakeWordLoop() {
        wakeWordEngine.stop()
        MusicAudioFxController.setVoiceAssistantDuck(false)
        _uiState.value = _uiState.value.copy(
            isWakeWordActive = false,
            phase = if (activeTurnJob?.isActive == true) _uiState.value.phase else AssistantPhase.IDLE,
            statusHeadline = "Tap the orb to talk to Naxora"
        )
    }

    fun triggerPushToTalk() {
        activeTurnJob?.cancel()
        ttsEngine.stop()
        wakeWordEngine.pauseForActiveTurn()
        activeTurnJob = scope.launch {
            listenAndProcessCommand(speakGreetingFirst = false, allowClarificationFollowUp = true)
        }
    }

    fun stopCurrentListeningOrSpeech() {
        activeTurnJob?.cancel()
        sttEngine.cancel()
        ttsEngine.stop()
        MusicAudioFxController.setVoiceAssistantDuck(false)
        resumeWakeIfEnabled()
    }

    fun submitTextUtterance(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        activeTurnJob?.cancel()
        ttsEngine.stop()
        sttEngine.cancel()
        wakeWordEngine.pauseForActiveTurn()
        activeTurnJob = scope.launch {
            processUtterance(clean, allowClarificationFollowUp = true)
        }
    }

    private fun handleWakeWordTriggered(match: WakeWordMatch) {
        Log.d(TAG, "Wake word triggered: ${match.wakePhrase}, trailing=${match.trailingCommand}")
        activeTurnJob?.cancel()
        ttsEngine.stop()
        wakeWordEngine.pauseForActiveTurn()

        activeTurnJob = scope.launch {
            val inlineCommand = match.trailingCommand
            if (!inlineCommand.isNullOrBlank()) {
                processUtterance("${match.wakePhrase}, $inlineCommand", allowClarificationFollowUp = true)
            } else {
                listenAndProcessCommand(speakGreetingFirst = true, allowClarificationFollowUp = true)
            }
        }
    }

    private suspend fun listenAndProcessCommand(
        speakGreetingFirst: Boolean,
        allowClarificationFollowUp: Boolean = true
    ) {
        val lang = _uiState.value.selectedLanguage
        val activeLangTag = _uiState.value.conversationState.activeLanguageTag
        var handingOffToProcess = false
        MusicAudioFxController.setVoiceAssistantDuck(true)
        try {
            if (speakGreetingFirst) {
                val greeting = NaxoraPersonalityPhrases.wakeGreeting(activeLangTag)
                _uiState.value = _uiState.value.copy(
                    phase = AssistantPhase.GREETING_SPEAKING,
                    partialTranscript = "",
                    lastError = null,
                    statusHeadline = greeting
                )
                contextManager.appendAssistantTurn(greeting, languageTag = activeLangTag, statusBadge = "Wake Ready")
                ttsEngine.speakAndAwait(greeting, activeLangTag)
                delay(180L)
            }

            _uiState.value = _uiState.value.copy(
                phase = AssistantPhase.LISTENING_COMMAND,
                partialTranscript = "",
                lastError = null,
                statusHeadline = "Listening... speak naturally"
            )

            val captured = kotlinx.coroutines.CompletableDeferred<Result<String>>()
            sttEngine.startListening(
                language = lang,
                silenceCompleteMs = 3_200L,
                preferShortWakePhrase = false,
                onPartial = { partial ->
                    _uiState.value = _uiState.value.copy(partialTranscript = partial)
                },
                onFinal = { finalText ->
                    if (!captured.isCompleted) captured.complete(Result.success(finalText))
                },
                onError = { kind, message ->
                    if (!captured.isCompleted) {
                        captured.complete(Result.failure(SpeechCaptureException(kind, message)))
                    }
                }
            )

            val captureOutcome = captured.await()
            captureOutcome.fold(
                onSuccess = { spoken ->
                    handingOffToProcess = true
                    processUtterance(spoken, allowClarificationFollowUp = allowClarificationFollowUp)
                },
                onFailure = { err ->
                    val ex = err as? SpeechCaptureException
                    val kind = ex?.kind ?: SpeechErrorKind.UNKNOWN
                    val message = ex?.message ?: "Couldn't hear clearly right now."
                    if (kind == SpeechErrorKind.NO_SPEECH) {
                        // Return quietly to standby instead of shouting an error over the user's music
                        _uiState.value = _uiState.value.copy(
                            lastError = null,
                            micRmsLevel = 0f
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            phase = AssistantPhase.ERROR,
                            lastError = message,
                            micRmsLevel = 0f,
                            statusHeadline = message
                        )
                    }
                    resumeWakeIfEnabled()
                }
            )
        } finally {
            if (!handingOffToProcess) {
                MusicAudioFxController.setVoiceAssistantDuck(false)
            }
        }
    }

    private suspend fun processUtterance(
        utterance: String,
        allowClarificationFollowUp: Boolean = true
    ) {
        val currentState = _uiState.value
        val activeLangTag = currentState.conversationState.activeLanguageTag
        val tasteProfile = currentState.conversationState.tasteProfile

        try {
            contextManager.appendUserTurn(utterance, languageTag = activeLangTag)
            val snapshot = playbackController.getNowPlayingSnapshot()
            contextManager.updateNowPlaying(
                track = playbackController.getCurrentTrack(),
                isPlaying = snapshot.isPlaying,
                isFavorite = snapshot.isFavorite,
                volumePercent = snapshot.volumePercent
            )

            _uiState.value = _uiState.value.copy(
                phase = AssistantPhase.THINKING,
                partialTranscript = utterance,
                lastError = null,
                statusHeadline = "Thinking..."
            )

            val playlists = playbackController.getAvailablePlaylists()
            val promptCtx = contextManager.buildPromptContext(
                availablePlaylistNames = playlists.map { it.name },
                isGamingModeActive = currentState.isGamingModeActive
            )

            when (val nluResult = MultilingualNluEngine.understandUtterance(
                userUtterance = utterance,
                conversationContext = promptCtx,
                preferredLanguage = currentState.selectedLanguage,
                tasteProfile = tasteProfile
            )) {
                is NluResult.Error -> {
                    val safeMsg = MultilingualNluEngine.sanitizeUserErrorMessage(nluResult.message)
                    _uiState.value = _uiState.value.copy(
                        phase = AssistantPhase.ERROR,
                        lastError = safeMsg,
                        statusHeadline = safeMsg
                    )
                    ttsEngine.speakAndAwait(safeMsg, activeLangTag)
                    MusicAudioFxController.setVoiceAssistantDuck(false)
                    resumeWakeIfEnabled()
                }

                is NluResult.Success -> {
                    executeNluDecision(nluResult.decision, allowClarificationFollowUp = allowClarificationFollowUp)
                }
            }
        } finally {
            if (_uiState.value.phase != AssistantPhase.LISTENING_COMMAND &&
                _uiState.value.phase != AssistantPhase.GREETING_SPEAKING &&
                _uiState.value.phase != AssistantPhase.SPEAKING_RESPONSE
            ) {
                MusicAudioFxController.setVoiceAssistantDuck(false)
            }
        }
    }

    private suspend fun executeNluDecision(
        decision: NaxoraNluDecision,
        allowClarificationFollowUp: Boolean = true
    ) {
        val langTag = decision.detectedLanguageTag.ifBlank { "en-IN" }
        AnalyticsTracker.logVoiceCommand(appContext, decision.intent.name, langTag)
        var finalReply = decision.spokenResponse
        var statusBadge: String? = null
        var attachedTrack: MusicTrack? = null
        var shouldOpenFollowUpMic = decision.expectsFollowUpMic

        _uiState.value = _uiState.value.copy(
            phase = AssistantPhase.EXECUTING_MUSIC,
            statusHeadline = "On it..."
        )

        when (decision.intent) {
            NaxoraVoiceIntent.GREET -> {
                finalReply = finalReply.ifBlank { NaxoraPersonalityPhrases.wakeGreeting(langTag) }
                statusBadge = "Naxora Ready"
                shouldOpenFollowUpMic = true
            }

            NaxoraVoiceIntent.ASK_CLARIFICATION,
            NaxoraVoiceIntent.UNKNOWN -> {
                val topic = decision.pendingClarificationTopic.ifBlank { decision.searchQuery }
                if (topic.isNotBlank() || decision.clarificationOptions.isNotEmpty()) {
                    contextManager.setPendingClarification(
                        topic = topic.ifBlank { "music preference" },
                        options = decision.clarificationOptions,
                        detectedLanguageTag = langTag
                    )
                }
                finalReply = finalReply.ifBlank { NaxoraPersonalityPhrases.suggestSomethingPrompt(langTag) }
                statusBadge = if (decision.intent == NaxoraVoiceIntent.ASK_CLARIFICATION) "Clarifying" else "Suggestion"
                shouldOpenFollowUpMic = true
            }

            NaxoraVoiceIntent.PAUSE,
            NaxoraVoiceIntent.STOP -> {
                val ok = playbackController.pause()
                finalReply = if (ok) {
                    finalReply.ifBlank { "Paused." }
                } else {
                    "Nothing's playing."
                }
                statusBadge = if (ok) "Paused" else "Idle"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.RESUME -> {
                when (val res = playbackController.resume()) {
                    is PlaybackExecutionResult.Success -> {
                        attachedTrack = res.track
                        finalReply = finalReply.ifBlank { "Resuming ${res.track.title}." }
                        statusBadge = "Playing"
                    }
                    is PlaybackExecutionResult.Failure -> {
                        finalReply = res.reason
                        statusBadge = "No Track"
                        shouldOpenFollowUpMic = true
                    }
                }
            }

            NaxoraVoiceIntent.REPLAY -> {
                when (val res = playbackController.replayCurrent()) {
                    is PlaybackExecutionResult.Success -> {
                        attachedTrack = res.track
                        finalReply = finalReply.ifBlank { "From the top." }
                        statusBadge = "Replaying"
                    }
                    is PlaybackExecutionResult.Failure -> {
                        finalReply = res.reason
                        statusBadge = "Error"
                    }
                }
            }

            NaxoraVoiceIntent.NEXT_TRACK -> {
                when (val res = playbackController.nextTrack()) {
                    is PlaybackExecutionResult.Success -> {
                        attachedTrack = res.track
                        finalReply = finalReply.ifBlank { "Next up, ${res.track.title}." }
                        statusBadge = "Next Track"
                    }
                    is PlaybackExecutionResult.Failure -> {
                        finalReply = res.reason
                        statusBadge = "End of Queue"
                    }
                }
            }

            NaxoraVoiceIntent.PREVIOUS_TRACK -> {
                when (val res = playbackController.previousTrack()) {
                    is PlaybackExecutionResult.Success -> {
                        attachedTrack = res.track
                        finalReply = finalReply.ifBlank { "Back to ${res.track.title}." }
                        statusBadge = "Previous Track"
                    }
                    is PlaybackExecutionResult.Failure -> {
                        finalReply = res.reason
                        statusBadge = "Start of Queue"
                    }
                }
            }

            NaxoraVoiceIntent.VOLUME_UP -> {
                val pct = playbackController.adjustVolume(up = true, steps = decision.volumeDeltaSteps)
                finalReply = finalReply.ifBlank { "Volume at $pct%." }
                statusBadge = "Vol $pct%"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.VOLUME_DOWN -> {
                val pct = playbackController.adjustVolume(up = false, steps = decision.volumeDeltaSteps)
                finalReply = finalReply.ifBlank { "Volume at $pct%." }
                statusBadge = "Vol $pct%"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.VOLUME_SET -> {
                val target = decision.targetVolumePercent.takeIf { it in 0..100 } ?: 50
                val pct = playbackController.setVolumePercent(target)
                finalReply = finalReply.ifBlank { "Volume at $pct%." }
                statusBadge = "Vol $pct%"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.SHUFFLE_ON -> {
                playbackController.setShuffle(true)
                finalReply = finalReply.ifBlank { "Shuffle on." }
                statusBadge = "Shuffle On"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.SHUFFLE_OFF -> {
                playbackController.setShuffle(false)
                finalReply = finalReply.ifBlank { "Shuffle off." }
                statusBadge = "Shuffle Off"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.REPEAT_ONE -> {
                playbackController.setRepeatMode(Player.REPEAT_MODE_ONE)
                finalReply = finalReply.ifBlank { "Repeat one on." }
                statusBadge = "Repeat 1"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.REPEAT_ALL -> {
                playbackController.setRepeatMode(Player.REPEAT_MODE_ALL)
                finalReply = finalReply.ifBlank { "Repeat all on." }
                statusBadge = "Repeat All"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.REPEAT_OFF -> {
                playbackController.setRepeatMode(Player.REPEAT_MODE_OFF)
                finalReply = finalReply.ifBlank { "Repeat off." }
                statusBadge = "Repeat Off"
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.ADD_TO_FAVORITES -> {
                val (added, track) = playbackController.addCurrentToFavorites()
                if (added && track != null) {
                    attachedTrack = track
                    finalReply = finalReply.ifBlank { "Saved ${track.title}." }
                    statusBadge = "Liked"
                } else {
                    finalReply = "Play a song first to save it."
                    statusBadge = "No Song"
                }
                shouldOpenFollowUpMic = false
            }

            NaxoraVoiceIntent.NOW_PLAYING_INFO -> {
                val track = playbackController.getCurrentTrack()
                if (track != null) {
                    attachedTrack = track
                    finalReply = "${track.title}, by ${track.artist}."
                    statusBadge = "Now Playing"
                } else {
                    finalReply = "Nothing's playing right now."
                    statusBadge = "Idle"
                    shouldOpenFollowUpMic = true
                }
            }

            NaxoraVoiceIntent.PLAY_SONG,
            NaxoraVoiceIntent.PLAY_ARTIST,
            NaxoraVoiceIntent.PLAY_ALBUM_OR_MOVIE,
            NaxoraVoiceIntent.PLAY_GENRE,
            NaxoraVoiceIntent.PLAY_MOOD,
            NaxoraVoiceIntent.DISCOVER_NEW,
            NaxoraVoiceIntent.PLAY_PLAYLIST,
            NaxoraVoiceIntent.PLAY_FAVORITES,
            NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE -> {
                if (decision.intent == NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE) {
                    setGamingModeActive(true)
                    playbackController.openGamingModeTab()
                }
                val resolution = VoiceMusicSearchEngine.resolveMusicForDecision(
                    decision = decision,
                    customPlaylists = playbackController.getAvailablePlaylists(),
                    favoriteTracks = playbackController.getFavoriteTracks(),
                    cachedMoodTracks = playbackController.getCachedMoodTracks(),
                    tasteProfile = _uiState.value.conversationState.tasteProfile,
                    blockedIds = playbackController.getBlockedIds(),
                    blockedKeys = playbackController.getBlockedKeys()
                )
                if (resolution.tracks.isEmpty()) {
                    finalReply = NaxoraPersonalityPhrases.playbackFailedPrompt(
                        decision.songTitle.ifBlank { resolution.label },
                        langTag
                    )
                    statusBadge = "No Results"
                    shouldOpenFollowUpMic = true
                } else {
                    when (val exec = playbackController.playTracksVerified(
                        rawTracks = resolution.tracks,
                        shuffle = resolution.shuffleByDefault,
                        fillSpotifyRadioUpNext = resolution.isSingleSongRadio,
                        excludeTitleHints = resolution.excludeTitleHints
                    )) {
                        is PlaybackExecutionResult.Success -> {
                            attachedTrack = exec.track
                            contextManager.recordResolvedMusicFocus(
                                artist = decision.artistName.ifBlank { exec.track.artist },
                                mood = decision.mood,
                                genre = decision.genre,
                                query = decision.searchQuery.ifBlank { resolution.label },
                                detectedLanguageTag = langTag,
                                clearPendingClarification = true
                            )
                            // Short crisp confirmation immediately after playback starts so music un-ducks quickly
                            finalReply = if (finalReply.isNotBlank() && finalReply.length <= 48) {
                                finalReply
                            } else {
                                "Playing ${exec.track.title}."
                            }
                            statusBadge = if (decision.intent == NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE) {
                                "Energy Mix"
                            } else {
                                "Playing"
                            }
                            shouldOpenFollowUpMic = false
                        }
                        is PlaybackExecutionResult.Failure -> {
                            finalReply = NaxoraPersonalityPhrases.playbackFailedPrompt(
                                decision.songTitle.ifBlank { resolution.label },
                                langTag
                            )
                            statusBadge = "Stream Failed"
                            shouldOpenFollowUpMic = true
                        }
                    }
                }
            }
        }

        // Refresh latest snapshot after action
        val updatedSnap = playbackController.getNowPlayingSnapshot()
        contextManager.updateNowPlaying(
            track = playbackController.getCurrentTrack(),
            isPlaying = updatedSnap.isPlaying,
            isFavorite = updatedSnap.isFavorite,
            volumePercent = updatedSnap.volumePercent
        )

        contextManager.appendAssistantTurn(
            text = finalReply,
            languageTag = langTag,
            statusBadge = statusBadge,
            attachedTrack = attachedTrack
        )

        _uiState.value = _uiState.value.copy(
            phase = AssistantPhase.SPEAKING_RESPONSE,
            statusHeadline = finalReply,
            partialTranscript = ""
        )
        ttsEngine.speakAndAwait(finalReply, langTag)

        if (allowClarificationFollowUp && shouldOpenFollowUpMic && sttEngine.hasMicPermission()) {
            delay(180L)
            // Enforce strict Alexa single follow-up cap so microphone never loops automatically
            listenAndProcessCommand(speakGreetingFirst = false, allowClarificationFollowUp = false)
        } else {
            MusicAudioFxController.setVoiceAssistantDuck(false)
            resumeWakeIfEnabled()
        }
    }

    private fun resumeWakeIfEnabled() {
        MusicAudioFxController.setVoiceAssistantDuck(false)
        if (_uiState.value.isWakeWordActive) {
            wakeWordEngine.resumeAfterTurn()
            _uiState.value = _uiState.value.copy(
                phase = AssistantPhase.WAKE_LISTENING,
                micRmsLevel = 0f,
                statusHeadline = if (_uiState.value.isGamingModeActive) {
                    "Hands-Free Voice ON • Say \"Hey Naxora\""
                } else {
                    "Listening for \"Hey Naxora\""
                }
            )
        } else {
            _uiState.value = _uiState.value.copy(
                phase = AssistantPhase.IDLE,
                micRmsLevel = 0f,
                statusHeadline = "Tap the orb or say \"Hey Naxora\""
            )
        }
    }

    private class SpeechCaptureException(
        val kind: SpeechErrorKind,
        override val message: String
    ) : Exception(message)

    companion object {
        private const val TAG = "NaxoraVoiceManager"

        @Volatile
        private var instance: NaxoraVoiceAssistantManager? = null

        fun getInstance(context: Context): NaxoraVoiceAssistantManager {
            return instance ?: synchronized(this) {
                instance ?: NaxoraVoiceAssistantManager(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
