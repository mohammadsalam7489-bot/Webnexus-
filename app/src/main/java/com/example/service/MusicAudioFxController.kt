package com.example.service

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import androidx.media3.common.C
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

data class AudioEqPreset(
    val id: String,
    val label: String,
    /** 5 normalized levels in -1000..1000 permille (scaled cleanly to device min/max mB) */
    val bandPermille: List<Int>,
    /** 0..1000 BassBoost strength */
    val bassBoostStrength: Int
)

data class AudioFxUiState(
    val eqEnabled: Boolean = true,
    val selectedPresetId: String = "flat",
    /** Always 5 normalized band values in -1000..1000 */
    val bandPermille: List<Int> = listOf(0, 0, 0, 0, 0),
    val bandLabelsHz: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"),
    val bassBoostStrength: Int = 0,
    val crossfadeSeconds: Int = 0,
    val hardwareAttached: Boolean = false
)

/**
 * Pure JVM-testable helper functions for Equalizer & Crossfade normalization.
 */
object MusicAudioFxLogic {
    val allowedCrossfades = listOf(0, 3, 5, 8)

    val presets: List<AudioEqPreset> = listOf(
        AudioEqPreset("flat", "Flat", listOf(0, 0, 0, 0, 0), 0),
        AudioEqPreset("bass_boost", "Bass Boost", listOf(560, 360, 60, 120, 180), 680),
        AudioEqPreset("bollywood", "Bollywood Studio", listOf(260, 140, 280, 200, 300), 340),
        AudioEqPreset("pop", "Pop", listOf(-120, 220, 380, 240, -100), 220),
        AudioEqPreset("edm", "EDM / Club", listOf(480, 280, -80, 260, 440), 560),
        AudioEqPreset("vocal", "Vocal / Acoustic", listOf(-180, 120, 400, 340, 160), 80)
    )

    fun clampCrossfadeSeconds(seconds: Int): Int =
        allowedCrossfades.minByOrNull { kotlin.math.abs(it - seconds) } ?: 0

    fun permilleToMillibel(permille: Int, minMb: Short, maxMb: Short): Short {
        val clamped = permille.coerceIn(-1000, 1000)
        val result = if (clamped >= 0) {
            (clamped / 1000f) * maxMb.toFloat()
        } else {
            (-clamped / 1000f) * minMb.toFloat()
        }
        return result.roundToInt().coerceIn(minMb.toInt(), maxMb.toInt()).toShort()
    }

    fun formatBandFreqLabel(milliHz: Int): String {
        val hz = (milliHz / 1000).coerceAtLeast(20)
        return if (hz >= 1000) {
            val khz = hz / 1000.0
            if (khz % 1.0 == 0.0) "${khz.toInt()}kHz" else String.format("%.1fkHz", khz)
        } else {
            "${hz}Hz"
        }
    }
}

/**
 * Real Android audio DSP controller attaching [Equalizer] and [BassBoost] to ExoPlayer's
 * active audio session ID, plus crossfade and DJ voice ducking coordination.
 */
object MusicAudioFxController {

    private const val PREFS_NAME = "naxora_audio_fx_prefs"
    private const val KEY_EQ_ENABLED = "eq_enabled"
    private const val KEY_PRESET_ID = "preset_id"
    private const val KEY_BASS = "bass_boost"
    private const val KEY_CROSSFADE = "crossfade_sec"
    private const val KEY_BANDS = "bands_csv"

    private val _state = MutableStateFlow(AudioFxUiState())
    val state: StateFlow<AudioFxUiState> = _state.asStateFlow()

    private val _djDuckFactor = MutableStateFlow(1.0f)
    val djDuckFactor: StateFlow<Float> = _djDuckFactor.asStateFlow()

    @Volatile
    private var isDjSpeakingFlag = false

    @Volatile
    private var isVoiceAssistantActiveFlag = false

    private var prefs: SharedPreferences? = null
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var attachedSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val bandsCsv = sp.getString(KEY_BANDS, null)
        val parsedBands = bandsCsv?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull()?.coerceIn(-1000, 1000) }
            ?.take(5)
            ?.takeIf { it.size == 5 }
            ?: listOf(0, 0, 0, 0, 0)

        _state.value = _state.value.copy(
            eqEnabled = sp.getBoolean(KEY_EQ_ENABLED, true),
            selectedPresetId = sp.getString(KEY_PRESET_ID, "flat") ?: "flat",
            bandPermille = parsedBands,
            bassBoostStrength = sp.getInt(KEY_BASS, 0).coerceIn(0, 1000),
            crossfadeSeconds = MusicAudioFxLogic.clampCrossfadeSeconds(sp.getInt(KEY_CROSSFADE, 0))
        )
    }

    @Synchronized
    fun attachToAudioSession(context: Context, audioSessionId: Int) {
        init(context)
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        if (attachedSessionId == audioSessionId && equalizer != null) {
            applyHardwareParams()
            return
        }
        releaseHardwareOnly()
        attachedSessionId = audioSessionId

        runCatching {
            val eq = Equalizer(0, audioSessionId)
            equalizer = eq
            val bandsCount = eq.numberOfBands.toInt().coerceAtLeast(1)
            val labels = (0 until minOf(bandsCount, 5)).map { idx ->
                MusicAudioFxLogic.formatBandFreqLabel(eq.getCenterFreq(idx.toShort()))
            }
            if (labels.isNotEmpty()) {
                _state.value = _state.value.copy(
                    bandLabelsHz = labels,
                    hardwareAttached = true
                )
            }
        }
        runCatching {
            bassBoost = BassBoost(0, audioSessionId)
        }
        applyHardwareParams()
    }

    fun setDjSpeakingDuck(isSpeaking: Boolean) {
        isDjSpeakingFlag = isSpeaking
        recomputeDuckFactor()
    }

    fun setVoiceAssistantDuck(isActive: Boolean) {
        isVoiceAssistantActiveFlag = isActive
        recomputeDuckFactor()
    }

    private fun recomputeDuckFactor() {
        _djDuckFactor.value = when {
            isVoiceAssistantActiveFlag -> 0.06f
            isDjSpeakingFlag -> 0.24f
            else -> 1.0f
        }
    }

    fun setEqEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(eqEnabled = enabled)
        prefs?.edit()?.putBoolean(KEY_EQ_ENABLED, enabled)?.apply()
        applyHardwareParams()
    }

    fun selectPreset(preset: AudioEqPreset) {
        val next = _state.value.copy(
            eqEnabled = true,
            selectedPresetId = preset.id,
            bandPermille = preset.bandPermille,
            bassBoostStrength = preset.bassBoostStrength
        )
        _state.value = next
        saveState(next)
        applyHardwareParams()
    }

    fun setBandPermille(bandIndex: Int, permille: Int) {
        val current = _state.value.bandPermille.toMutableList()
        if (bandIndex !in current.indices) return
        current[bandIndex] = permille.coerceIn(-1000, 1000)
        val next = _state.value.copy(
            eqEnabled = true,
            selectedPresetId = "custom",
            bandPermille = current
        )
        _state.value = next
        saveState(next)
        applyHardwareParams()
    }

    fun setBassBoost(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        val next = _state.value.copy(
            eqEnabled = true,
            bassBoostStrength = clamped
        )
        _state.value = next
        saveState(next)
        applyHardwareParams()
    }

    fun setCrossfadeSeconds(seconds: Int) {
        val normalized = MusicAudioFxLogic.clampCrossfadeSeconds(seconds)
        val next = _state.value.copy(crossfadeSeconds = normalized)
        _state.value = next
        prefs?.edit()?.putInt(KEY_CROSSFADE, normalized)?.apply()
    }

    fun resetToFlat() {
        val flat = MusicAudioFxLogic.presets.first()
        selectPreset(flat)
    }

    private fun saveState(st: AudioFxUiState) {
        prefs?.edit()
            ?.putBoolean(KEY_EQ_ENABLED, st.eqEnabled)
            ?.putString(KEY_PRESET_ID, st.selectedPresetId)
            ?.putString(KEY_BANDS, st.bandPermille.joinToString(","))
            ?.putInt(KEY_BASS, st.bassBoostStrength)
            ?.putInt(KEY_CROSSFADE, st.crossfadeSeconds)
            ?.apply()
    }

    @Synchronized
    private fun applyHardwareParams() {
        val st = _state.value
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = st.eqEnabled
                val range = eq.bandLevelRange
                val minMb = range.getOrElse(0) { (-1500).toShort() }
                val maxMb = range.getOrElse(1) { 1500.toShort() }
                val numBands = eq.numberOfBands.toInt()
                for (i in 0 until minOf(numBands, st.bandPermille.size)) {
                    val mb = MusicAudioFxLogic.permilleToMillibel(st.bandPermille[i], minMb, maxMb)
                    eq.setBandLevel(i.toShort(), mb)
                }
            }
        }
        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = st.eqEnabled && st.bassBoostStrength > 0
                if (bb.strengthSupported) {
                    bb.setStrength(st.bassBoostStrength.toShort())
                }
            }
        }
    }

    @Synchronized
    private fun releaseHardwareOnly() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
        attachedSessionId = C.AUDIO_SESSION_ID_UNSET
        _state.value = _state.value.copy(hardwareAttached = false)
    }

    @Synchronized
    fun release() {
        releaseHardwareOnly()
    }
}
