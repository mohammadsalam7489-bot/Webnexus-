package com.example.voice.stt

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import com.example.voice.wakeword.WakeWordMatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Priority Indian & Hinglish language profiles supported by Naxora Speech-to-Text,
 * NLU, and TTS response synthesis.
 */
enum class VoiceLanguageOption(
    val displayName: String,
    val shortLabel: String,
    val bcp47Tag: String,
    val ttsLanguageCode: String
) {
    AUTO("Auto (All Indian + Hinglish)", "Auto", "en-IN", "en-IN"),
    HINGLISH("Hinglish", "Hinglish", "en-IN", "hi-IN"),
    HINDI("Hindi (हिन्दी)", "हिन्दी", "hi-IN", "hi-IN"),
    PUNJABI("Punjabi (ਪੰਜਾਬੀ)", "ਪੰਜਾਬੀ", "pa-IN", "pa-IN"),
    BENGALI("Bengali (বাংলা)", "বাংলা", "bn-IN", "bn-IN"),
    TAMIL("Tamil (தமிழ்)", "தமிழ்", "ta-IN", "ta-IN"),
    TELUGU("Telugu (తెలుగు)", "తెలుగు", "te-IN", "te-IN"),
    MARATHI("Marathi (मराठी)", "मराठी", "mr-IN", "mr-IN"),
    GUJARATI("Gujarati (ગુજરાતી)", "ગુજરાતી", "gu-IN", "gu-IN"),
    KANNADA("Kannada (ಕನ್ನಡ)", "ಕನ್ನಡ", "kn-IN", "kn-IN"),
    MALAYALAM("Malayalam (മലയാളം)", "മലയാളം", "ml-IN", "ml-IN"),
    ODIA("Odia (ଓଡ଼ିଆ)", "ଓଡ଼ିଆ", "or-IN", "or-IN"),
    ASSAMESE("Assamese (অসমীয়া)", "অসমীয়া", "as-IN", "as-IN"),
    URDU("Urdu (اردو)", "اردو", "ur-IN", "ur-IN"),
    ENGLISH("English (India)", "English", "en-IN", "en-IN");

    companion object {
        fun fromBcp47(tag: String?): VoiceLanguageOption {
            val clean = tag?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull {
                it != AUTO && it != HINGLISH && it.bcp47Tag.lowercase() == clean
            } ?: when {
                clean.startsWith("hi") -> HINDI
                clean.startsWith("pa") -> PUNJABI
                clean.startsWith("bn") -> BENGALI
                clean.startsWith("ta") -> TAMIL
                clean.startsWith("te") -> TELUGU
                clean.startsWith("mr") -> MARATHI
                clean.startsWith("gu") -> GUJARATI
                clean.startsWith("kn") -> KANNADA
                clean.startsWith("ml") -> MALAYALAM
                clean.startsWith("or") -> ODIA
                clean.startsWith("as") -> ASSAMESE
                clean.startsWith("ur") -> URDU
                else -> HINGLISH
            }
        }
    }
}

enum class SpeechErrorKind {
    PERMISSION_DENIED,
    UNAVAILABLE,
    NO_SPEECH,
    NO_MATCH,
    MIC_BUSY,
    NETWORK_OR_RECOGNIZER,
    UNKNOWN
}

/**
 * Module 2: Speech-to-Text Engine.
 * Captures live speech using Android's [SpeechRecognizer] across 13 Indian languages + Hinglish,
 * exposes real RMS microphone intensity for visualizer orbs, and reports clean error categories.
 */
class SpeechToTextEngine(private val context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    @Volatile
    var lastListeningEndedMs: Long = 0L
        private set

    @Volatile
    var lastListeningStartedMs: Long = 0L
        private set

    fun hasMicPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(appContext) ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext))
    }

    fun startListening(
        language: VoiceLanguageOption,
        silenceCompleteMs: Long = 2400L,
        preferShortWakePhrase: Boolean = false,
        onPartial: (String) -> Unit = {},
        onFinal: (String) -> Unit,
        onError: (SpeechErrorKind, String) -> Unit
    ) {
        if (!hasMicPermission()) {
            onError(SpeechErrorKind.PERMISSION_DENIED, "Microphone permission is required for voice control.")
            return
        }
        if (!isRecognitionAvailable()) {
            onError(SpeechErrorKind.UNAVAILABLE, "Speech recognition service is unavailable on this device.")
            return
        }

        mainHandler.post {
            val instance = recognizer ?: runCatching {
                SpeechRecognizer.createSpeechRecognizer(appContext)
            }.getOrNull()

            if (instance == null) {
                onError(SpeechErrorKind.UNAVAILABLE, "Could not initialize speech recognizer.")
                return@post
            }

            recognizer = instance
            _partialText.value = ""
            var settled = false

            instance.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                    lastListeningStartedMs = System.currentTimeMillis()
                }

                override fun onBeginningOfSpeech() {
                    _isListening.value = true
                    lastListeningStartedMs = System.currentTimeMillis()
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _rmsLevel.value = normalized
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _isListening.value = false
                    lastListeningEndedMs = System.currentTimeMillis()
                    _rmsLevel.value = 0f
                }

                override fun onError(error: Int) {
                    if (settled) return
                    settled = true
                    _isListening.value = false
                    lastListeningEndedMs = System.currentTimeMillis()
                    _rmsLevel.value = 0f
                    val salvagedPartial = _partialText.value.trim()
                    if (shouldRecreateRecognizer(error)) {
                        destroyInternal()
                    }
                    if (!preferShortWakePhrase &&
                        salvagedPartial.length >= 3 &&
                        (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || error == SpeechRecognizer.ERROR_NO_MATCH)
                    ) {
                        onFinal(salvagedPartial)
                        return
                    }
                    val (kind, message) = mapSpeechError(error)
                    onError(kind, message)
                }

                override fun onResults(results: Bundle?) {
                    if (settled) return
                    settled = true
                    _isListening.value = false
                    lastListeningEndedMs = System.currentTimeMillis()
                    _rmsLevel.value = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                    val best = if (preferShortWakePhrase) {
                        matches.firstOrNull { candidate ->
                            WakeWordMatcher.evaluate(candidate, allowBareName = true).matched
                        } ?: matches.firstOrNull().orEmpty()
                    } else {
                        matches.firstOrNull().orEmpty()
                    }
                    if (best.isBlank()) {
                        val fallbackPartial = _partialText.value.trim()
                        if (!preferShortWakePhrase && fallbackPartial.length >= 3) {
                            onFinal(fallbackPartial)
                        } else {
                            onError(SpeechErrorKind.NO_MATCH, "I didn't quite catch that.")
                        }
                    } else {
                        _partialText.value = best
                        onFinal(best)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull { it.isNotBlank() }
                        ?.trim()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _partialText.value = partial
                        onPartial(partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47Tag)
                // Never force offline-only recognition: most Indian Oppo/Realme devices lack
                // downloaded offline voice packs, which caused normal-volume speech rejection.
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS,
                    if (preferShortWakePhrase) 2200L else 3500L
                )
                putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
                    silenceCompleteMs
                )
                putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                    if (preferShortWakePhrase) 1600L else 2400L
                )
                if (language == VoiceLanguageOption.AUTO || language == VoiceLanguageOption.HINGLISH) {
                    putExtra(
                        "android.speech.extra.EXTRA_ADDITIONAL_LANGUAGES",
                        arrayOf("hi-IN", "en-IN", "pa-IN", "bn-IN", "ta-IN", "te-IN", "mr-IN")
                    )
                }
            }

            runCatching {
                if (_isListening.value) {
                    runCatching { instance.cancel() }
                }
                _isListening.value = true
                lastListeningStartedMs = System.currentTimeMillis()
                instance.startListening(intent)
            }.onFailure { err ->
                _isListening.value = false
                lastListeningEndedMs = System.currentTimeMillis()
                _rmsLevel.value = 0f
                destroyInternal()
                onError(
                    SpeechErrorKind.UNAVAILABLE,
                    err.localizedMessage ?: "Failed to start voice recognition."
                )
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            _isListening.value = false
            _rmsLevel.value = 0f
            runCatching { recognizer?.stopListening() }
        }
    }

    fun cancel() {
        mainHandler.post {
            _isListening.value = false
            lastListeningEndedMs = System.currentTimeMillis()
            _rmsLevel.value = 0f
            _partialText.value = ""
            runCatching { recognizer?.cancel() }
        }
    }

    fun destroy() {
        mainHandler.post {
            _isListening.value = false
            lastListeningEndedMs = System.currentTimeMillis()
            _rmsLevel.value = 0f
            destroyInternal()
        }
    }

    private fun destroyInternal() {
        lastListeningEndedMs = System.currentTimeMillis()
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    private fun shouldRecreateRecognizer(errorCode: Int): Boolean {
        return errorCode == SpeechRecognizer.ERROR_CLIENT ||
            errorCode == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
            errorCode == SpeechRecognizer.ERROR_AUDIO ||
            errorCode == SpeechRecognizer.ERROR_SERVER
    }

    companion object {
        fun mapSpeechError(errorCode: Int): Pair<SpeechErrorKind, String> {
            return when (errorCode) {
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    SpeechErrorKind.PERMISSION_DENIED to "Please allow microphone permission to talk to Naxora."
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                    SpeechErrorKind.NO_SPEECH to "I didn't hear anything. Tap the orb or say \"Hey Naxora\"."
                SpeechRecognizer.ERROR_NO_MATCH ->
                    SpeechErrorKind.NO_MATCH to "Sorry, that song or command wasn't clear. Could you say it again?"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                SpeechRecognizer.ERROR_AUDIO ->
                    SpeechErrorKind.MIC_BUSY to "Microphone is currently busy with another app or game chat."
                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
                SpeechRecognizer.ERROR_SERVER ->
                    SpeechErrorKind.NETWORK_OR_RECOGNIZER to "Speech service had a brief connection hiccup. Retrying cleanly."
                else ->
                    SpeechErrorKind.UNKNOWN to "Couldn't hear clearly right now."
            }
        }
    }
}
