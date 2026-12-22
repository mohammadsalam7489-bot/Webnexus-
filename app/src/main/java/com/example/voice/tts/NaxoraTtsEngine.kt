package com.example.voice.tts

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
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
 * Pure-Kotlin helper supplying Naxora's poised, Siri-inspired personality lines
 * when local fallbacks or wake greetings are needed across Indian languages.
 */
object NaxoraPersonalityPhrases {

    private val trackErrorPhrasesEn = listOf(
        "Couldn't play %s right now. Try another song?",
        "%s isn't responding at the moment. Want another version?"
    )

    private val trackErrorPhrasesHi = listOf(
        "%s abhi play nahi ho pa raha. Koi aur gaana lagaoon?",
        "%s load nahi hua. Iska doosra version try karoon?"
    )

    fun wakeGreeting(languageTag: String): String {
        val code = languageTag.lowercase()
        return when {
            code.startsWith("hi") -> "Haan, boliye?"
            else -> "Hi! What's the mood today?"
        }
    }

    fun noMatchPrompt(languageTag: String): String {
        val code = languageTag.lowercase()
        return if (code.startsWith("hi") || code.startsWith("pa") || code.startsWith("ur")) {
            "Phir se bolna, saaf suna nahi."
        } else {
            "Didn't quite catch that. Say it again?"
        }
    }

    fun playbackFailedPrompt(trackName: String, languageTag: String): String {
        val clean = trackName.ifBlank { "that track" }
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
            "Bollywood, Punjabi beats, ya lo-fi — kya sunna hai?"
        } else {
            "Bollywood, Punjabi hits, or lo-fi — what sounds good?"
        }
    }
}

data class TtsVoiceDescriptor(
    val name: String,
    val language: String,
    val country: String,
    val quality: Int,
    val isNetworkRequired: Boolean,
    val hasMissingFeatures: Boolean
)

/**
 * Pure-Kotlin voice scorer selecting the clearest, lowest-latency local neural voice
 * available on the user's device for a natural Siri-like timbre.
 */
object NaxoraTtsVoiceSelector {
    private val smoothNeuralHints = listOf(
        "neural", "natural", "local", "sfg", "tpf", "enc", "end", "hie", "hid", "gba", "ind"
    )

    fun selectBestVoiceName(
        voices: List<TtsVoiceDescriptor>,
        targetLocale: Locale
    ): String? {
        val targetLang = targetLocale.language.lowercase()
        val targetCountry = targetLocale.country.uppercase()
        return voices
            .asSequence()
            .filter { !it.hasMissingFeatures && it.language.equals(targetLang, ignoreCase = true) }
            .maxByOrNull { v ->
                var score = 0
                if (targetCountry.isNotBlank() && v.country.equals(targetCountry, ignoreCase = true)) {
                    score += 2_000
                } else if (v.country.equals("IN", ignoreCase = true) || v.country.equals("US", ignoreCase = true)) {
                    score += 900
                }
                if (!v.isNetworkRequired) {
                    score += 1_500
                }
                score += v.quality.coerceIn(0, 600)
                val lowerName = v.name.lowercase()
                if (smoothNeuralHints.any { it in lowerName }) {
                    score += 180
                }
                if ("-network" in lowerName && v.isNetworkRequired) {
                    score -= 400
                }
                score
            }
            ?.name
    }
}

/**
 * Module 7: Multilingual Text-to-Speech Engine.
 * Picks the highest-quality local neural voice, uses a natural Siri-style cadence (`0.98f` rate,
 * `1.01f` pitch), ducks background music cleanly, and awaits utterance completion.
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
                    tts?.setSpeechRate(0.98f)
                    tts?.setPitch(1.01f)
                    runCatching {
                        tts?.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                    }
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
        withTimeoutOrNull(8_500L) {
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
        applyBestVoiceForLocale(engine, targetLocale)
        engine.setSpeechRate(0.98f)
        engine.setPitch(1.01f)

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

        scope.launch {
            val estimatedMs = (clean.length * 72L).coerceIn(2_200L, 9_000L)
            delay(estimatedMs)
            val leftover = synchronized(pendingCallbacks) { pendingCallbacks.remove(uttId) }
            if (leftover != null) {
                _isSpeaking.value = false
                MusicAudioFxController.setDjSpeakingDuck(false)
                leftover.invoke()
            }
        }
    }

    private fun applyBestVoiceForLocale(engine: TextToSpeech, targetLocale: Locale) {
        runCatching { engine.language = targetLocale }
        val availableVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        if (availableVoices.isEmpty()) return

        val descriptors = availableVoices.map { voice ->
            TtsVoiceDescriptor(
                name = voice.name,
                language = voice.locale?.language.orEmpty(),
                country = voice.locale?.country.orEmpty(),
                quality = voice.quality,
                isNetworkRequired = voice.isNetworkConnectionRequired,
                hasMissingFeatures = voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true
            )
        }
        val bestName = NaxoraTtsVoiceSelector.selectBestVoiceName(descriptors, targetLocale) ?: return
        val match = availableVoices.firstOrNull { it.name == bestName }
        if (match != null) {
            runCatching { engine.voice = match }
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
            add(Locale("en", "IN"))
            add(Locale("hi", "IN"))
            add(Locale.US)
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
