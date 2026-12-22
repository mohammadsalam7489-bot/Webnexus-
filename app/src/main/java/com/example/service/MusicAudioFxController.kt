package com.example.service

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.os.Build
import androidx.annotation.RequiresApi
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
    val studioMasterEnabled: Boolean = true,
    val selectedPresetId: String = "a1_studio",
    /** Always 5 normalized band values in -1000..1000 */
    val bandPermille: List<Int> = listOf(220, 40, -60, 240, 320),
    val bandLabelsHz: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"),
    val bassBoostStrength: Int = 280,
    val crossfadeSeconds: Int = 0,
    val hardwareAttached: Boolean = false
)

/**
 * Pure JVM-testable helper functions for Equalizer, A1 Studio Master, & Crossfade normalization.
 */
object MusicAudioFxLogic {
    val allowedCrossfades = listOf(0, 3, 5, 8)
    const val DEFAULT_STUDIO_PRESET_ID = "a1_studio"

    val presets: List<AudioEqPreset> = listOf(
        AudioEqPreset("a1_studio", "A1 Studio Master", listOf(220, 40, -60, 240, 320), 280),
        AudioEqPreset("flat", "Flat", listOf(0, 0, 0, 0, 0), 0),
        AudioEqPreset("bass_boost", "Bass Boost", listOf(580, 360, 60, 140, 200), 680),
        AudioEqPreset("bollywood", "Bollywood Studio", listOf(280, 140, 260, 240, 320), 360),
        AudioEqPreset("pop", "Pop", listOf(-100, 220, 380, 260, -80), 220),
        AudioEqPreset("edm", "EDM / Club", listOf(480, 280, -80, 280, 440), 560),
        AudioEqPreset("vocal", "Vocal / Acoustic", listOf(-160, 120, 420, 360, 180), 80)
    )

    fun defaultStudioPreset(): AudioEqPreset = presets.first { it.id == DEFAULT_STUDIO_PRESET_ID }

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
 * Real Android audio DSP controller attaching [DynamicsProcessing] (A1 Studio Mastering time-domain
 * multiband compressor + de-mud pre-EQ + unified 5-band post-EQ + brickwall limiter on API 28+),
 * or hardware [Equalizer] + [BassBoost] fallback, automatically to ExoPlayer's audio session ID.
 * Uses a single native effect graph on API 28+ to prevent multi-effect AudioFlinger frame glitches.
 */
object MusicAudioFxController {

    private const val PREFS_NAME = "naxora_audio_fx_prefs"
    private const val KEY_EQ_ENABLED = "eq_enabled"
    private const val KEY_STUDIO_MASTER = "studio_master_enabled"
    private const val KEY_STUDIO_MIGRATED_V3 = "studio_master_migrated_v3"
    private const val KEY_PRESET_ID = "preset_id"
    private const val KEY_BASS = "bass_boost"
    private const val KEY_CROSSFADE = "crossfade_sec"
    private const val KEY_BANDS = "bands_csv"

    private val POST_EQ_CUTOFF_HZ = floatArrayOf(120f, 420f, 1600f, 5200f, 20000f)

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
    private var dynamicsProcessing: Any? = null
    private var attachedSessionId: Int = C.AUDIO_SESSION_ID_UNSET
    private var lastAppliedHardwareSignature: String? = null

    fun init(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp

        val studioDefault = MusicAudioFxLogic.defaultStudioPreset()
        if (!sp.getBoolean(KEY_STUDIO_MIGRATED_V3, false)) {
            val prevPreset = sp.getString(KEY_PRESET_ID, null)
            if (prevPreset == null || prevPreset == "flat" || prevPreset == studioDefault.id) {
                sp.edit()
                    .putBoolean(KEY_EQ_ENABLED, true)
                    .putBoolean(KEY_STUDIO_MASTER, true)
                    .putString(KEY_PRESET_ID, studioDefault.id)
                    .putString(KEY_BANDS, studioDefault.bandPermille.joinToString(","))
                    .putInt(KEY_BASS, studioDefault.bassBoostStrength)
                    .putBoolean(KEY_STUDIO_MIGRATED_V3, true)
                    .apply()
            } else {
                sp.edit()
                    .putBoolean(KEY_STUDIO_MASTER, true)
                    .putBoolean(KEY_STUDIO_MIGRATED_V3, true)
                    .apply()
            }
        }

        val bandsCsv = sp.getString(KEY_BANDS, null)
        val parsedBands = bandsCsv?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull()?.coerceIn(-1000, 1000) }
            ?.take(5)
            ?.takeIf { it.size == 5 }
            ?: studioDefault.bandPermille

        _state.value = _state.value.copy(
            eqEnabled = sp.getBoolean(KEY_EQ_ENABLED, true),
            studioMasterEnabled = sp.getBoolean(KEY_STUDIO_MASTER, true),
            selectedPresetId = sp.getString(KEY_PRESET_ID, studioDefault.id) ?: studioDefault.id,
            bandPermille = parsedBands,
            bassBoostStrength = sp.getInt(KEY_BASS, studioDefault.bassBoostStrength).coerceIn(0, 1000),
            crossfadeSeconds = MusicAudioFxLogic.clampCrossfadeSeconds(sp.getInt(KEY_CROSSFADE, 0))
        )
    }

    @Synchronized
    fun attachToAudioSession(context: Context, audioSessionId: Int) {
        init(context)
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        val alreadyAttached = attachedSessionId == audioSessionId &&
            (dynamicsProcessing != null || equalizer != null)
        if (alreadyAttached) {
            return
        }
        releaseHardwareOnly()
        attachedSessionId = audioSessionId

        var dpAttached = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            dpAttached = runCatching {
                attachDynamicsProcessingP(audioSessionId)
                true
            }.getOrDefault(false)
        }

        // Only attach standalone Equalizer/BassBoost when DynamicsProcessing is unavailable (< API 28 or OEM reject)
        // so AudioFlinger never double-stacks overlapping effects that introduce jitter/latency.
        if (!dpAttached) {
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
        }
        applyHardwareParams()
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun attachDynamicsProcessingP(audioSessionId: Int) {
        val st = _state.value
        val studioOn = st.studioMasterEnabled
        val preEq = DynamicsProcessing.Eq(true, studioOn, 4).apply {
            // Warm punchy sub-bass (+3.2 dB @ <=95Hz)
            setBand(0, DynamicsProcessing.EqBand(studioOn, 95f, 3.2f))
            // Cut boxy phone-speaker muddiness (-1.8 dB @ 280Hz)
            setBand(1, DynamicsProcessing.EqBand(studioOn, 280f, -1.8f))
            // Crisp forward vocals (+2.6 dB @ 2800Hz)
            setBand(2, DynamicsProcessing.EqBand(studioOn, 2800f, 2.6f))
            // Hi-Fi studio air & shimmer (+3.4 dB @ 16kHz)
            setBand(3, DynamicsProcessing.EqBand(studioOn, 16000f, 3.4f))
        }

        val mbc = DynamicsProcessing.Mbc(true, studioOn, 3).apply {
            setBand(0, DynamicsProcessing.MbcBand(studioOn, 220f, 10f, 90f, 1.8f, -16f, 4f, -80f, 1f, 0f, 1.8f))
            setBand(1, DynamicsProcessing.MbcBand(studioOn, 3200f, 8f, 80f, 1.6f, -15f, 4f, -80f, 1f, 0f, 1.5f))
            setBand(2, DynamicsProcessing.MbcBand(studioOn, 20000f, 6f, 70f, 1.7f, -17f, 4f, -80f, 1f, 0f, 1.6f))
        }

        val postEq = buildPostEqP(st)

        val limiter = DynamicsProcessing.Limiter(
            /* inUse = */ true,
            /* enabled = */ studioOn,
            /* linkGroup = */ 0,
            /* attackTime = */ 1.5f,
            /* releaseTime = */ 50f,
            /* ratio = */ 12f,
            /* threshold = */ -0.8f,
            /* postGain = */ 0.0f
        )

        val config = DynamicsProcessing.Config.Builder(
            /* variant = */ DynamicsProcessing.VARIANT_FAVOR_TIME_RESOLUTION,
            /* channelCount = */ 2,
            /* preEqInUse = */ true,
            /* preEqBandCount = */ 4,
            /* mbcInUse = */ true,
            /* mbcBandCount = */ 3,
            /* postEqInUse = */ true,
            /* postEqBandCount = */ 5,
            /* limiterInUse = */ true
        )
            .setInputGainAllChannelsTo(0.0f)
            .setPreEqAllChannelsTo(preEq)
            .setMbcAllChannelsTo(mbc)
            .setPostEqAllChannelsTo(postEq)
            .setLimiterAllChannelsTo(limiter)
            .build()

        dynamicsProcessing = DynamicsProcessing(0, audioSessionId, config).apply {
            enabled = st.studioMasterEnabled || st.eqEnabled
        }
        _state.value = _state.value.copy(
            bandLabelsHz = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"),
            hardwareAttached = true
        )
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun buildPostEqP(st: AudioFxUiState): DynamicsProcessing.Eq {
        val active = st.eqEnabled
        return DynamicsProcessing.Eq(true, active, 5).apply {
            for (i in 0 until 5) {
                val baseGainDb = (st.bandPermille.getOrElse(i) { 0 } / 1000f) * 9.0f
                val bassExtraDb = if (i == 0 && active) (st.bassBoostStrength / 1000f) * 4.5f else 0f
                val clampedDb = (baseGainDb + bassExtraDb).coerceIn(-12f, 12f)
                setBand(i, DynamicsProcessing.EqBand(active, POST_EQ_CUTOFF_HZ[i], clampedDb))
            }
        }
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
            isVoiceAssistantActiveFlag -> 0.20f
            isDjSpeakingFlag -> 0.26f
            else -> 1.0f
        }
    }

    fun setEqEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(eqEnabled = enabled)
        prefs?.edit()?.putBoolean(KEY_EQ_ENABLED, enabled)?.apply()
        applyHardwareParams()
    }

    fun setStudioMasterEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(studioMasterEnabled = enabled)
        prefs?.edit()?.putBoolean(KEY_STUDIO_MASTER, enabled)?.apply()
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
        val flat = MusicAudioFxLogic.presets.firstOrNull { it.id == "flat" } ?: MusicAudioFxLogic.presets.first()
        selectPreset(flat)
    }

    private fun saveState(st: AudioFxUiState) {
        prefs?.edit()
            ?.putBoolean(KEY_EQ_ENABLED, st.eqEnabled)
            ?.putBoolean(KEY_STUDIO_MASTER, st.studioMasterEnabled)
            ?.putString(KEY_PRESET_ID, st.selectedPresetId)
            ?.putString(KEY_BANDS, st.bandPermille.joinToString(","))
            ?.putInt(KEY_BASS, st.bassBoostStrength)
            ?.putInt(KEY_CROSSFADE, st.crossfadeSeconds)
            ?.apply()
    }

    @Synchronized
    private fun applyHardwareParams() {
        val st = _state.value
        val hasCustomBands = st.bandPermille.any { it != 0 }
        val shouldEnableEq = st.eqEnabled && (st.selectedPresetId != "flat" || hasCustomBands || st.bassBoostStrength > 0)
        val shouldEnableBass = st.eqEnabled && st.bassBoostStrength > 0
        val sig = "$attachedSessionId|${st.studioMasterEnabled}|$shouldEnableEq|${st.bandPermille}|$shouldEnableBass|${st.bassBoostStrength}"
        if (sig == lastAppliedHardwareSignature) return
        lastAppliedHardwareSignature = sig

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            (dynamicsProcessing as? DynamicsProcessing)?.let { dp ->
                runCatching {
                    val anyActive = st.studioMasterEnabled || shouldEnableEq
                    dp.enabled = anyActive
                    val studioOn = st.studioMasterEnabled
                    dp.setPreEqAllChannelsTo(
                        DynamicsProcessing.Eq(true, studioOn, 4).apply {
                            setBand(0, DynamicsProcessing.EqBand(studioOn, 95f, 3.2f))
                            setBand(1, DynamicsProcessing.EqBand(studioOn, 280f, -1.8f))
                            setBand(2, DynamicsProcessing.EqBand(studioOn, 2800f, 2.6f))
                            setBand(3, DynamicsProcessing.EqBand(studioOn, 16000f, 3.4f))
                        }
                    )
                    dp.setMbcAllChannelsTo(
                        DynamicsProcessing.Mbc(true, studioOn, 3).apply {
                            setBand(0, DynamicsProcessing.MbcBand(studioOn, 220f, 10f, 90f, 1.8f, -16f, 4f, -80f, 1f, 0f, 1.8f))
                            setBand(1, DynamicsProcessing.MbcBand(studioOn, 3200f, 8f, 80f, 1.6f, -15f, 4f, -80f, 1f, 0f, 1.5f))
                            setBand(2, DynamicsProcessing.MbcBand(studioOn, 20000f, 6f, 70f, 1.7f, -17f, 4f, -80f, 1f, 0f, 1.6f))
                        }
                    )
                    dp.setPostEqAllChannelsTo(buildPostEqP(st))
                }
            }
        }

        runCatching {
            equalizer?.let { eq ->
                eq.enabled = shouldEnableEq
                if (shouldEnableEq) {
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
        }
        runCatching {
            bassBoost?.let { bb ->
                bb.enabled = shouldEnableBass
                if (shouldEnableBass && bb.strengthSupported) {
                    bb.setStrength(st.bassBoostStrength.toShort())
                }
            }
        }
    }

    @Synchronized
    private fun releaseHardwareOnly() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching { (dynamicsProcessing as? DynamicsProcessing)?.release() }
        }
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        dynamicsProcessing = null
        equalizer = null
        bassBoost = null
        attachedSessionId = C.AUDIO_SESSION_ID_UNSET
        lastAppliedHardwareSignature = null
        _state.value = _state.value.copy(hardwareAttached = false)
    }

    @Synchronized
    fun release() {
        releaseHardwareOnly()
    }
}
