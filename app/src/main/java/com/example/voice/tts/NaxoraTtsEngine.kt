package com.example.voice.tts

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.service.MusicAudioFxController
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Pure-Kotlin helper supplying Naxora's warm Alexa-inspired personality lines
 * when local fallbacks or wake greetings are needed across Indian languages.
 */
object NaxoraPersonalityPhrases {

    private val trackErrorPhrasesEn = listOf(
        "I couldn't start playback for %s right now. Want me to try another song?",
        "That stream isn't responding at the moment. Shall I search a different version of %s?"
    )

    private val trackErrorPhrasesHi = listOf(
        "%s अभी प्ले नहीं हो पा रहा है। क्या कोई और गाना चलाऊँ?",
        "यह गाना अभी लोड नहीं हुआ। क्या मैं %s का दूसरा वर्ज़न सर्च करूँ?"
    )

    fun wakeGreeting(languageTag: String): String {
        val code = languageTag.lowercase()
        return when {
            code.startsWith("hi") -> "Hi! What's the mood today?"
            else -> "Hi! What's the mood today?"
        }
    }

    fun noMatchPrompt(languageTag: String): String {
        val code = languageTag.lowercase()
        return if (code.startsWith("hi") || code.startsWith("pa") || code.startsWith("ur")) {
            "माफ़ करना, साफ सुनाई नहीं दिया। एक बार फिर बोलिए कौन सा गाना सुनना है?"
        } else {
            "Sorry, I didn't catch that clearly. What song or mood would you like?"
        }
    }

    fun playbackFailedPrompt(trackName: String, languageTag: String): String {
        val clean = trackName.ifBlank { "that song" }
        val code = languageTag.lowercase()
        val pool = if (code.startsWith("hi") || code.startsWith("pa") || code.startsWith("ur")) {
            trackErrorPhrasesHi
        } else {
            trackErrorPhrasesEn
        }
        val picked = pool[(System.currentTimeMillis() / 1000L).toInt().mod(pool.size)]
        return picked.format(clean)
    }

    fun suggestSomethingPrompt(languageTag: String): String {
        val code = languageTag.lowercase()
        return if (code.startsWith("hi")) {
            "Bollywood party, Punjabi hits या lo-fi chill — क्या सुनना चाहोगे?"
        } else {
            "Would you like Bollywood party hits, soulful lo-fi, or Punjabi beats?"
        }
    }
}

/**
 * Module 7: Multilingual Text-to-Speech Engine.
 * Speaks short, friendly Naxora responses across 13 Indian languages + Hinglish/English,
 * automatically ducks background music via [MusicAudioFxController.setDjSpeakingDuck],
 * and provides awaiting suspend playback so the wake-word loop never triggers on itself.
 */
class NaxoraTtsEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val utteranceCounter = AtomicInteger(0)

    private var tts: TextToSpeech? = null
    private var initialized = false
    private val pendingCallbacks = mutableMapOf<String, () -> Unit>()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        initTtsIfNeeded()
    }

    private fun initTtsIfNeeded() {
        if (tts != null) return
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                initialized = status == TextToSpeech.SUCCESS
                if (initialized) {
                    tts?.setSpeechRate(1.04f)
                    tts?.setPitch(1.04f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                            MusicAudioFxController.setDjSpeakingDuck(true)
                        }

                        override fun onDone(utteranceId: String?) {
                            finishUtterance(utteranceId)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            finishUtterance(utteranceId)
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            finishUtterance(utteranceId)
                        }
                    })
                }
            }
        }
    }

    private fun finishUtterance(utteranceId: String?) {
        _isSpeaking.value = false
        MusicAudioFxController.setDjSpeakingDuck(false)
        val callback = if (utteranceId != null) {
            synchronized(pendingCallbacks) { pendingCallbacks.remove(utteranceId) }
        } else null
        callback?.let { scope.launch { it.invoke() } }
    }

    suspend fun speakAndAwait(text: String, languageTag: String = "en-IN") {
        val clean = text.trim()
        if (clean.isBlank()) return
        val deferred = CompletableDeferred<Unit>()
        speak(clean, languageTag) {
            if (!deferred.isCompleted) deferred.complete(Unit)
        }
        // Watchdog ensures coroutine never hangs even if TTS engine omits a done callback
        withTimeoutOrNull(9_000L) {
            deferred.await()
        }
        _isSpeaking.value = false
        MusicAudioFxController.setDjSpeakingDuck(false)
    }

    fun speak(
        text: String,
        languageTag: String = "en-IN",
        onComplete: () -> Unit = {}
    ) {
        val clean = text.trim()
        if (clean.isBlank()) {
            onComplete()
            return
        }
        initTtsIfNeeded()
        val engine = tts
        if (!initialized || engine == null) {
            MusicAudioFxController.setDjSpeakingDuck(false)
            onComplete()
            return
        }

        val targetLocale = selectBestLocale(engine, languageTag)
        runCatching { engine.language = targetLocale }

        val uttId = "nx_utt_${utteranceCounter.incrementAndGet()}"
        synchronized(pendingCallbacks) {
            pendingCallbacks.clear()
            pendingCallbacks[uttId] = onComplete
        }

        _isSpeaking.value = true
        MusicAudioFxController.setDjSpeakingDuck(true)

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val queued = runCatching {
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, params, uttId)
        }.getOrDefault(TextToSpeech.ERROR)

        if (queued != TextToSpeech.SUCCESS) {
            finishUtterance(uttId)
            return
        }

        // Safety fallback timer matching approximate speech length
        scope.launch {
            val estimatedMs = (clean.length * 75L).coerceIn(2_500L, 9_500L)
            delay(estimatedMs)
            val leftover = synchronized(pendingCallbacks) { pendingCallbacks.remove(uttId) }
            if (leftover != null) {
                _isSpeaking.value = false
                MusicAudioFxController.setDjSpeakingDuck(false)
                leftover.invoke()
            }
        }
    }

    fun stop() {
        synchronized(pendingCallbacks) { pendingCallbacks.clear() }
        _isSpeaking.value = false
        MusicAudioFxController.setDjSpeakingDuck(false)
        runCatching { tts?.stop() }
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        initialized = false
    }

    private fun selectBestLocale(engine: TextToSpeech, rawTag: String): Locale {
        val candidates = buildList {
            val parts = rawTag.split("-", "_")
            if (parts.size >= 2) {
                add(Locale(parts[0], parts[1]))
            }
            if (parts.isNotEmpty() && parts[0].isNotBlank()) {
                add(Locale(parts[0], "IN"))
                add(Locale(parts[0]))
            }
            add(Locale("hi", "IN"))
            add(Locale("en", "IN"))
            add(Locale.ENGLISH)
        }
        for (loc in candidates) {
            val availability = runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                return loc
            }
        }
        return Locale("en", "IN")
    }
}
