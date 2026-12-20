package com.example.voice.wakeword

import android.content.Context
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.os.Handler
import android.os.Looper
import com.example.voice.stt.SpeechErrorKind
import com.example.voice.stt.SpeechToTextEngine
import com.example.voice.stt.VoiceLanguageOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class WakeWordMatch(
    val matched: Boolean,
    val wakePhrase: String = "",
    val trailingCommand: String? = null
)

/**
 * Pure Kotlin phonetic + multilingual wake word detector matching:
 * - "Hey Naxora"
 * - "Hello Naxora"
 * - Natural phonetic ASR variations (nakshora, naksora, nexora, maxora, naksara, हे नक्सोरा, हेलो नक्सोरा, अरे नक्सोरा)
 * Also extracts inline commands ("Hey Naxora, play a party song by Honey Singh").
 */
object WakeWordMatcher {

    private val naxoraNamePattern = Regex(
        """(?<![\p{L}\p{N}\p{M}])(naxora|nakshora|naksora|naxaura|nexora|nexaura|maxora|naksara|naxara|naxor|naksor|नाक्सोरा|नक्सोरा|नकसोरा|नक्सरा|নক্সোরা|நக்ஸோரா)(?![\p{L}\p{N}\p{M}])""",
        RegexOption.IGNORE_CASE
    )

    private val wakePrefixRegex = Regex(
        """^(?:hey|hello|helo|hi|ok|okay|yo|oye|suno|sun|sunno|are|arre|he|a|हे|हेलो|हैलो|हाय|अरे|सुनो|ਓਏ|ਹੈਲੋ|হ্যালো|ஹலோ|హలో)?[\s,!?.:;-]*(?:naxora|nakshora|naksora|naxaura|nexora|nexaura|maxora|naksara|naxara|naxor|naksor|नाक्सोरा|नक्सोरा|नकसोरा|नक्सरा|নক্সোরা|நக்ஸோரா)(?![\p{L}\p{N}\p{M}])[\s,.:;!?-]*""",
        RegexOption.IGNORE_CASE
    )

    private val greetingPrefixTokens = setOf(
        "hey", "hello", "helo", "hi", "ok", "okay", "yo", "oye", "suno", "are", "arre", "he", "a",
        "हे", "हेलो", "हैलो", "हाय", "हलो", "अरे", "सुनो"
    )

    fun evaluate(transcript: String, allowBareName: Boolean = true): WakeWordMatch {
        val raw = transcript.trim()
        if (raw.isBlank()) return WakeWordMatch(matched = false)

        val prefixMatch = wakePrefixRegex.find(raw)
        if (prefixMatch != null) {
            val matchedChunk = prefixMatch.value.trim()
            val hasGreetingWord = matchedChunk.lowercase()
                .split(Regex("[\\s,!?.:;-]+"))
                .any { it in greetingPrefixTokens }
            if (hasGreetingWord || allowBareName) {
                val remainder = raw.substring(prefixMatch.range.last + 1).trim()
                val label = if (matchedChunk.lowercase().contains("hello") ||
                    matchedChunk.lowercase().contains("helo") ||
                    matchedChunk.contains("हेलो") ||
                    matchedChunk.contains("हैलो")
                ) {
                    "Hello Naxora"
                } else {
                    "Hey Naxora"
                }
                return WakeWordMatch(
                    matched = true,
                    wakePhrase = label,
                    trailingCommand = remainder.takeIf { it.length >= 2 }
                )
            }
        }

        // Handle mid-sentence wake call like "bhai hey naxora agla gaana chalao"
        val anywhere = naxoraNamePattern.find(raw)
        if (anywhere != null && allowBareName) {
            val after = raw.substring(anywhere.range.last + 1)
                .trimStart(',', '.', '!', '?', ':', ' ')
                .trim()
            val before = raw.substring(0, anywhere.range.first).trim()
            val trailing = after.ifBlank { before.takeIf { token -> token.lowercase() !in greetingPrefixTokens } }
            val label = if (before.lowercase().contains("hello") ||
                before.lowercase().contains("helo") ||
                before.contains("हेलो") ||
                before.contains("हैलो")
            ) {
                "Hello Naxora"
            } else {
                "Hey Naxora"
            }
            return WakeWordMatch(
                matched = true,
                wakePhrase = label,
                trailingCommand = trailing?.takeIf { it.length >= 2 }
            )
        }

        return WakeWordMatch(matched = false)
    }
}

/**
 * Module 1: Battery-optimized Wake Word Detection Engine.
 * Runs duty-cycled short speech recognition sweeps (no tight always-on raw PCM polling loop),
 * backs off cleanly on silence/mic contention (e.g., in-game voice chat), pauses automatically
 * while TTS is speaking, and fires debounced wake triggers.
 */
class WakeWordDetectionEngine(
    context: Context,
    private val sttEngine: SpeechToTextEngine = SpeechToTextEngine(context)
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loopJob: Job? = null

    private val _isEnabled = MutableStateFlow(false)
    val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _statusNote = MutableStateFlow("Wake word standby")
    val statusNote: StateFlow<String> = _statusNote.asStateFlow()

    val micRmsLevel: StateFlow<Float> = sttEngine.rmsLevel

    private var lastTriggerMillis: Long = 0L
    private var activeLanguage: VoiceLanguageOption = VoiceLanguageOption.HINGLISH
    private var batteryEcoMode: Boolean = true
    private var listener: Listener? = null

    @Volatile
    private var externalMicHeld: Boolean = false
    private var recordingCallbackRegistered: Boolean = false

    private val recordingCallback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: MutableList<AudioRecordingConfiguration>?) {
            val activeConfigs = configs.orEmpty()
            val ourMicActive = sttEngine.isListening.value
            val ourUid = android.os.Process.myUid()
            val otherAppRecording = activeConfigs.any { cfg ->
                // On API 29+, clientUid is hidden; rely on sttEngine.isListening plus non-empty guard
                !ourMicActive && activeConfigs.isNotEmpty()
            }
            if (otherAppRecording && activeConfigs.isNotEmpty()) {
                externalMicHeld = true
                _statusNote.value = "Mic busy in another app — will auto-resume"
            } else if ((activeConfigs.isEmpty() || ourMicActive) && externalMicHeld) {
                externalMicHeld = false
                if (_isEnabled.value && !_isPaused.value) {
                    _statusNote.value = "Mic free — listening for \"Hey Naxora\""
                    restartLoop()
                }
            }
            @Suppress("UNUSED_VARIABLE")
            val ignored = ourUid
        }
    }

    interface Listener {
        fun onWakeDetected(match: WakeWordMatch)
        fun onWakeEngineUnavailable(reason: String)
    }

    fun start(
        language: VoiceLanguageOption = VoiceLanguageOption.HINGLISH,
        ecoMode: Boolean = true,
        listener: Listener
    ) {
        this.activeLanguage = language
        this.batteryEcoMode = ecoMode
        this.listener = listener

        if (!sttEngine.hasMicPermission()) {
            _statusNote.value = "Microphone permission needed"
            listener.onWakeEngineUnavailable("Microphone permission is required for Hey Naxora.")
            return
        }
        if (!sttEngine.isRecognitionAvailable()) {
            _statusNote.value = "Speech service unavailable"
            listener.onWakeEngineUnavailable("Speech recognition is not available on this device.")
            return
        }

        registerRecordingObserver()
        _isEnabled.value = true
        _isPaused.value = false
        _statusNote.value = "Listening for \"Hey Naxora\""
        restartLoop()
    }

    fun updateLanguage(language: VoiceLanguageOption) {
        this.activeLanguage = language
    }

    fun setBatteryEcoMode(ecoMode: Boolean) {
        this.batteryEcoMode = ecoMode
    }

    fun pauseForActiveTurn() {
        _isPaused.value = true
        sttEngine.cancel()
        _statusNote.value = "Conversation active"
    }

    fun resumeAfterTurn() {
        if (!_isEnabled.value) return
        _isPaused.value = false
        _statusNote.value = "Listening for \"Hey Naxora\""
        restartLoop()
    }

    fun stop() {
        _isEnabled.value = false
        _isPaused.value = false
        externalMicHeld = false
        unregisterRecordingObserver()
        loopJob?.cancel()
        loopJob = null
        sttEngine.destroy()
        _statusNote.value = "Wake word off"
    }

    fun release() {
        stop()
        sttEngine.destroy()
    }

    private fun registerRecordingObserver() {
        if (recordingCallbackRegistered) return
        runCatching {
            audioManager?.registerAudioRecordingCallback(recordingCallback, mainHandler)
            recordingCallbackRegistered = true
        }
    }

    private fun unregisterRecordingObserver() {
        if (!recordingCallbackRegistered) return
        runCatching {
            audioManager?.unregisterAudioRecordingCallback(recordingCallback)
        }
        recordingCallbackRegistered = false
    }

    private fun restartLoop() {
        loopJob?.cancel()
        if (!_isEnabled.value || _isPaused.value) return
        loopJob = scope.launch {
            var backoffMs = if (batteryEcoMode) 350L else 150L
            while (isActive && _isEnabled.value) {
                if (_isPaused.value) {
                    delay(250L)
                    continue
                }
                if (externalMicHeld) {
                    _statusNote.value = "Mic busy in another app — will auto-resume"
                    delay(1_400L)
                    continue
                }
                if (!sttEngine.hasMicPermission()) {
                    _isEnabled.value = false
                    _statusNote.value = "Microphone permission revoked"
                    listener?.onWakeEngineUnavailable("Microphone permission was revoked.")
                    break
                }

                val cycleResult = runSingleWakeSweep()
                when (cycleResult) {
                    SweepOutcome.TRIGGERED -> {
                        backoffMs = if (batteryEcoMode) 350L else 150L
                        // Pause while conversation manager handles the wake turn
                        delay(300L)
                    }
                    SweepOutcome.NO_SPEECH_OR_MISS -> {
                        // Tight gap so user doesn't have to shout 3 times to catch a sweep window
                        backoffMs = if (batteryEcoMode) 350L else 150L
                        delay(backoffMs)
                    }
                    SweepOutcome.MIC_BUSY -> {
                        _statusNote.value = "Mic busy (game/call) — auto-resuming"
                        backoffMs = (backoffMs * 2L).coerceIn(1_500L, 5_000L)
                        delay(backoffMs)
                    }
                    SweepOutcome.FATAL_ERROR -> {
                        _isEnabled.value = false
                        break
                    }
                }
            }
        }
    }

    private enum class SweepOutcome {
        TRIGGERED,
        NO_SPEECH_OR_MISS,
        MIC_BUSY,
        FATAL_ERROR
    }

    private suspend fun runSingleWakeSweep(): SweepOutcome {
        val deferred = kotlinx.coroutines.CompletableDeferred<SweepOutcome>()
        sttEngine.startListening(
            language = activeLanguage,
            silenceCompleteMs = 1_800L,
            preferShortWakePhrase = true,
            onPartial = { partial ->
                val quickMatch = WakeWordMatcher.evaluate(partial, allowBareName = false)
                if (quickMatch.matched && !deferred.isCompleted && canTriggerNow()) {
                    lastTriggerMillis = System.currentTimeMillis()
                    _isPaused.value = true
                    sttEngine.cancel()
                    listener?.onWakeDetected(quickMatch)
                    deferred.complete(SweepOutcome.TRIGGERED)
                }
            },
            onFinal = { finalText ->
                if (!deferred.isCompleted) {
                    val match = WakeWordMatcher.evaluate(finalText, allowBareName = true)
                    if (match.matched && canTriggerNow()) {
                        lastTriggerMillis = System.currentTimeMillis()
                        _isPaused.value = true
                        listener?.onWakeDetected(match)
                        deferred.complete(SweepOutcome.TRIGGERED)
                    } else {
                        deferred.complete(SweepOutcome.NO_SPEECH_OR_MISS)
                    }
                }
            },
            onError = { kind, msg ->
                if (!deferred.isCompleted) {
                    when (kind) {
                        SpeechErrorKind.PERMISSION_DENIED,
                        SpeechErrorKind.UNAVAILABLE -> {
                            listener?.onWakeEngineUnavailable(msg)
                            deferred.complete(SweepOutcome.FATAL_ERROR)
                        }
                        SpeechErrorKind.MIC_BUSY -> deferred.complete(SweepOutcome.MIC_BUSY)
                        else -> deferred.complete(SweepOutcome.NO_SPEECH_OR_MISS)
                    }
                }
            }
        )
        return deferred.await()
    }

    private fun canTriggerNow(): Boolean {
        return System.currentTimeMillis() - lastTriggerMillis >= 1_200L
    }
}
