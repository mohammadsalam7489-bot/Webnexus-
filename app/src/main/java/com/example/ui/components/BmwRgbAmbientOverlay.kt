package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.compose.AsyncImage
import com.example.model.MusicMood
import com.example.model.MusicTrack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Customizable Luxury & Supercar Editions with authentic high-vibrancy neon RGB palettes.
 */
enum class CarEdition(
    val id: String,
    val title: String,
    val subtitle: String,
    val badgeLabel: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val edgeColors: List<Color>,
    val cornerTopLeft: List<Color>,
    val cornerTopRight: List<Color>,
    val cornerBottomLeft: List<Color>,
    val cornerBottomRight: List<Color>
) {
    BMW_M(
        id = "bmw_m",
        title = "BMW ///M",
        subtitle = "Motorsport Edition",
        badgeLabel = "BMW ///M MOTORSPORT",
        primaryColor = Color(0xFF00F7FF),
        secondaryColor = Color(0xFF1C69D4),
        accentColor = Color(0xFFFF003C),
        edgeColors = listOf(
            Color(0xFF00F7FF),
            Color(0xFF1C69D4),
            Color(0xFF9333EA),
            Color(0xFFFF003C),
            Color(0xFF00F7FF)
        ),
        cornerTopLeft = listOf(Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFF9333EA)),
        cornerTopRight = listOf(Color(0xFFFF003C), Color(0xFFFF1493), Color(0xFFFFD700)),
        cornerBottomLeft = listOf(Color(0xFF00E5FF), Color(0xFF1C69D4), Color(0xFF00F5A0)),
        cornerBottomRight = listOf(Color(0xFFFF003C), Color(0xFF9333EA), Color(0xFF00F7FF))
    ),
    MERCEDES_AMG(
        id = "mercedes_amg",
        title = "Mercedes-AMG",
        subtitle = "Affalterbach Performance",
        badgeLabel = "MERCEDES-AMG AFFALTERBACH",
        primaryColor = Color(0xFF00FFE0),
        secondaryColor = Color(0xFFF8FAFC),
        accentColor = Color(0xFFFF0040),
        edgeColors = listOf(
            Color(0xFF00FFE0),
            Color(0xFFFFFFFF),
            Color(0xFFFF0040),
            Color(0xFF00B4D8),
            Color(0xFF00FFE0)
        ),
        cornerTopLeft = listOf(Color(0xFF00FFE0), Color(0xFFFFFFFF), Color(0xFF00B4D8)),
        cornerTopRight = listOf(Color(0xFFFF0040), Color(0xFFFF5252), Color(0xFFFFD700)),
        cornerBottomLeft = listOf(Color(0xFF00FFE0), Color(0xFF00E676), Color(0xFFFFFFFF)),
        cornerBottomRight = listOf(Color(0xFFFF0040), Color(0xFF7C3AED), Color(0xFF00FFE0))
    ),
    PORSCHE_GT(
        id = "porsche_gt",
        title = "Porsche GT",
        subtitle = "Weissach Package",
        badgeLabel = "PORSCHE GT3 RS",
        primaryColor = Color(0xFFFFD700),
        secondaryColor = Color(0xFFFF1133),
        accentColor = Color(0xFFFFEA00),
        edgeColors = listOf(
            Color(0xFFFF1133),
            Color(0xFFFFD700),
            Color(0xFFFFEA00),
            Color(0xFFFF6D00),
            Color(0xFFFF1133)
        ),
        cornerTopLeft = listOf(Color(0xFFFF1133), Color(0xFFFF6D00), Color(0xFFFFEA00)),
        cornerTopRight = listOf(Color(0xFFFFD700), Color(0xFFFF1133), Color(0xFFFF007F)),
        cornerBottomLeft = listOf(Color(0xFFFFEA00), Color(0xFF00E676), Color(0xFFFF1133)),
        cornerBottomRight = listOf(Color(0xFFFF6D00), Color(0xFFFFD700), Color(0xFFFF0055))
    ),
    FERRARI_SCUDERIA(
        id = "ferrari_scuderia",
        title = "Ferrari",
        subtitle = "Scuderia Maranello",
        badgeLabel = "SCUDERIA FERRARI",
        primaryColor = Color(0xFFFF1800),
        secondaryColor = Color(0xFFFFEB3B),
        accentColor = Color(0xFF00E676),
        edgeColors = listOf(
            Color(0xFFFF1800),
            Color(0xFFFFEB3B),
            Color(0xFF00E676),
            Color(0xFFFFFFFF),
            Color(0xFFFF1800)
        ),
        cornerTopLeft = listOf(Color(0xFF00E676), Color(0xFFFFFFFF), Color(0xFF00FFAA)),
        cornerTopRight = listOf(Color(0xFFFF1800), Color(0xFFFFEB3B), Color(0xFFFF007F)),
        cornerBottomLeft = listOf(Color(0xFFFFEB3B), Color(0xFF00E676), Color(0xFFFFFFFF)),
        cornerBottomRight = listOf(Color(0xFFFF1800), Color(0xFFFF9100), Color(0xFF8B5CF6))
    ),
    LAMBORGHINI_SQUADRA(
        id = "lamborghini_squadra",
        title = "Lamborghini",
        subtitle = "Squadra Corse",
        badgeLabel = "LAMBORGHINI SQUADRA CORSE",
        primaryColor = Color(0xFFFFD600),
        secondaryColor = Color(0xFFFF3D00),
        accentColor = Color(0xFF00E676),
        edgeColors = listOf(
            Color(0xFFFFD600),
            Color(0xFFFF3D00),
            Color(0xFF00E676),
            Color(0xFF00F0FF),
            Color(0xFFFFD600)
        ),
        cornerTopLeft = listOf(Color(0xFFFFD600), Color(0xFF00E676), Color(0xFF00F0FF)),
        cornerTopRight = listOf(Color(0xFFFF3D00), Color(0xFFFFD600), Color(0xFFFF0055)),
        cornerBottomLeft = listOf(Color(0xFF00E676), Color(0xFFFFFF00), Color(0xFFFF9100)),
        cornerBottomRight = listOf(Color(0xFFFF3D00), Color(0xFFE91E63), Color(0xFFFFD600))
    ),
    AUDI_RS(
        id = "audi_rs",
        title = "Audi Sport RS",
        subtitle = "Ingolstadt Performance",
        badgeLabel = "AUDI SPORT RS PERFORMANCE",
        primaryColor = Color(0xFFFF0044),
        secondaryColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFF00F5FF),
        edgeColors = listOf(
            Color(0xFFFF0044),
            Color(0xFFFFFFFF),
            Color(0xFF00F5FF),
            Color(0xFF7C3AED),
            Color(0xFFFF0044)
        ),
        cornerTopLeft = listOf(Color(0xFFFF0044), Color(0xFFFFFFFF), Color(0xFF00F5FF)),
        cornerTopRight = listOf(Color(0xFF00F5FF), Color(0xFF7C3AED), Color(0xFFFF0044)),
        cornerBottomLeft = listOf(Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFFFF0044)),
        cornerBottomRight = listOf(Color(0xFFFF007F), Color(0xFFFF0044), Color(0xFF00F5FF))
    );

    val label: String get() = title

    companion object {
        fun fromId(id: String?): CarEdition {
            return entries.firstOrNull {
                it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true)
            } ?: BMW_M
        }
    }
}

/**
 * Backward compatibility alias for legacy imports
 */
typealias BmwRgbEditionStyle = CarEdition

/**
 * Supercar Dashboard & Cockpit Skin Themes rendered over pure OLED black (#000000).
 */
enum class CarSkinTheme(
    val id: String,
    val title: String,
    val subtitle: String
) {
    HYPER_TACH(
        id = "hyper_tach",
        title = "Hyper Tach",
        subtitle = "Live RPM & Redline Telemetry"
    ),
    GT_CARBON(
        id = "gt_carbon",
        title = "Carbon GT",
        subtitle = "Motorsport Weave Wings"
    ),
    STEALTH_HEX(
        id = "stealth_hex",
        title = "Stealth Hex",
        subtitle = "Fighter Honeycomb HUD"
    ),
    CYBER_GRID(
        id = "cyber_grid",
        title = "Cyber Horizon",
        subtitle = "Le Mans Laser Grid"
    ),
    PURE_OLED(
        id = "pure_oled",
        title = "Pure OLED",
        subtitle = "Minimal Stealth Lasers"
    );

    companion object {
        fun fromId(id: String?): CarSkinTheme {
            return entries.firstOrNull {
                it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true)
            } ?: HYPER_TACH
        }
    }
}

/**
 * Mood-Adaptive RGB Light & Screen Theme Profile.
 * Shifts corner laser color stops, ambient horizon sheen, pulse cadence, and HUD vibe tags
 * automatically whenever the active track's mood changes.
 */
data class MoodRgbProfile(
    val mood: MusicMood,
    val tagLabel: String,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val accentGlow: Color,
    val shimmerDurationMs: Int,
    val intensityBoost: Float,
    val moodBlendWeight: Float
)

fun resolveMoodRgbProfile(mood: MusicMood): MoodRgbProfile = when (mood) {
    MusicMood.PARTY_DJ -> MoodRgbProfile(
        mood = mood,
        tagLabel = "PARTY DJ • STROBE LASER",
        primaryGlow = Color(0xFFFF007F),
        secondaryGlow = Color(0xFF00F5FF),
        accentGlow = Color(0xFFB4FF00),
        shimmerDurationMs = 1_850,
        intensityBoost = 1.15f,
        moodBlendWeight = 0.72f
    )
    MusicMood.WORKOUT_PHONK -> MoodRgbProfile(
        mood = mood,
        tagLabel = "PHONK • REDLINE NITRO",
        primaryGlow = Color(0xFFFF1744),
        secondaryGlow = Color(0xFFAA00FF),
        accentGlow = Color(0xFFFF9100),
        shimmerDurationMs = 1_650,
        intensityBoost = 1.18f,
        moodBlendWeight = 0.76f
    )
    MusicMood.ROMANTIC_LOVE -> MoodRgbProfile(
        mood = mood,
        tagLabel = "ROMANTIC • VELVET AURORA",
        primaryGlow = Color(0xFFFF3D8B),
        secondaryGlow = Color(0xFFC084FC),
        accentGlow = Color(0xFFFF9EBB),
        shimmerDurationMs = 3_900,
        intensityBoost = 0.94f,
        moodBlendWeight = 0.72f
    )
    MusicMood.SAD_HEARTBREAK -> MoodRgbProfile(
        mood = mood,
        tagLabel = "SAD SOUL • DEEP INDIGO RAIN",
        primaryGlow = Color(0xFF38BDF8),
        secondaryGlow = Color(0xFF6366F1),
        accentGlow = Color(0xFF1D4ED8),
        shimmerDurationMs = 4_400,
        intensityBoost = 0.86f,
        moodBlendWeight = 0.74f
    )
    MusicMood.LOFI_CHILL -> MoodRgbProfile(
        mood = mood,
        tagLabel = "LO-FI • MIDNIGHT HAZE",
        primaryGlow = Color(0xFFA855F7),
        secondaryGlow = Color(0xFF2DD4BF),
        accentGlow = Color(0xFFF472B6),
        shimmerDurationMs = 4_200,
        intensityBoost = 0.88f,
        moodBlendWeight = 0.70f
    )
    MusicMood.BHOJPURI -> MoodRgbProfile(
        mood = mood,
        tagLabel = "BHOJPURI • NEON DHAMAKA",
        primaryGlow = Color(0xFFFFEA00),
        secondaryGlow = Color(0xFFFF3D00),
        accentGlow = Color(0xFF00E676),
        shimmerDurationMs = 2_050,
        intensityBoost = 1.14f,
        moodBlendWeight = 0.72f
    )
    MusicMood.WEDDING_SHAADI -> MoodRgbProfile(
        mood = mood,
        tagLabel = "SHAADI • ROYAL GOLD LASER",
        primaryGlow = Color(0xFFFFD700),
        secondaryGlow = Color(0xFFFF1744),
        accentGlow = Color(0xFFFFAB00),
        shimmerDurationMs = 2_250,
        intensityBoost = 1.10f,
        moodBlendWeight = 0.70f
    )
    MusicMood.PUNJABI -> MoodRgbProfile(
        mood = mood,
        tagLabel = "PUNJABI • TURBO BASS",
        primaryGlow = Color(0xFFFF6D00),
        secondaryGlow = Color(0xFFFFD600),
        accentGlow = Color(0xFF00E5FF),
        shimmerDurationMs = 2_100,
        intensityBoost = 1.12f,
        moodBlendWeight = 0.68f
    )
    MusicMood.SOUTH -> MoodRgbProfile(
        mood = mood,
        tagLabel = "SOUTH MASS • THUNDER STRIKE",
        primaryGlow = Color(0xFFFF5722),
        secondaryGlow = Color(0xFFFFC107),
        accentGlow = Color(0xFF00E5FF),
        shimmerDurationMs = 2_150,
        intensityBoost = 1.12f,
        moodBlendWeight = 0.68f
    )
    MusicMood.RETRO_90S -> MoodRgbProfile(
        mood = mood,
        tagLabel = "90S RETRO • SYNTHWAVE",
        primaryGlow = Color(0xFF00E5FF),
        secondaryGlow = Color(0xFFFF2A85),
        accentGlow = Color(0xFFFFC400),
        shimmerDurationMs = 3_200,
        intensityBoost = 0.98f,
        moodBlendWeight = 0.68f
    )
    MusicMood.SUFI_BHAKTI -> MoodRgbProfile(
        mood = mood,
        tagLabel = "SUFI • SACRED AMBER GLOW",
        primaryGlow = Color(0xFFFFB300),
        secondaryGlow = Color(0xFF26A69A),
        accentGlow = Color(0xFFFFF59D),
        shimmerDurationMs = 4_000,
        intensityBoost = 0.90f,
        moodBlendWeight = 0.68f
    )
    MusicMood.META_REELS -> MoodRgbProfile(
        mood = mood,
        tagLabel = "VIRAL REELS • HYPER PRISM",
        primaryGlow = Color(0xFFE040FB),
        secondaryGlow = Color(0xFF00E5FF),
        accentGlow = Color(0xFFFF4081),
        shimmerDurationMs = 2_200,
        intensityBoost = 1.10f,
        moodBlendWeight = 0.68f
    )
    MusicMood.BOLLYWOOD -> MoodRgbProfile(
        mood = mood,
        tagLabel = "BOLLYWOOD • CINEMA NEON",
        primaryGlow = Color(0xFF00E5FF),
        secondaryGlow = Color(0xFFFF4081),
        accentGlow = Color(0xFFFFD740),
        shimmerDurationMs = 2_800,
        intensityBoost = 1.00f,
        moodBlendWeight = 0.58f
    )
    MusicMood.ENGLISH_POP -> MoodRgbProfile(
        mood = mood,
        tagLabel = "GLOBAL POP • CHROMA PULSE",
        primaryGlow = Color(0xFF38BDF8),
        secondaryGlow = Color(0xFFC084FC),
        accentGlow = Color(0xFF34D399),
        shimmerDurationMs = 2_600,
        intensityBoost = 1.02f,
        moodBlendWeight = 0.60f
    )
    MusicMood.ALL -> MoodRgbProfile(
        mood = mood,
        tagLabel = "CAR COCKPIT • PURE RGB",
        primaryGlow = Color(0xFF00F7FF),
        secondaryGlow = Color(0xFF1C69D4),
        accentGlow = Color(0xFFFF003C),
        shimmerDurationMs = 3_200,
        intensityBoost = 1.00f,
        moodBlendWeight = 0f
    )
}

private fun Context.findHostActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Full-screen OLED pitch-black Always-On Supercar Cockpit & Mood-Adaptive Music Light Show:
 * - 4-CORNER STATIONARY NEON RGB LASER LIGHTS (anchored firmly at corners, zero spinning)
 * - MOOD-ADAPTIVE DYNAMIC LIGHTING: automatically adapts corner lasers, horizon ambient aura,
 *   tachometer sweeps & equalizer bars to the current track's MusicMood + BPM
 * - 5 SELECTABLE CAR COCKPIT SKINS: Hyper Tach, Carbon GT, Stealth Hex, Cyber Horizon, Pure OLED
 * - 6 UPGRADED 3D BEZIER-SCULPTED LUXURY CAR EMBLEMS: BMW ///M, Mercedes-AMG, Porsche GT, Ferrari, Lamborghini, Audi RS
 * - 100% Pure OLED True Black (#000000) center background + anti-burn-in drift
 */
@Composable
fun BmwRgbAmbientOverlay(
    track: MusicTrack?,
    isPlaying: Boolean,
    style: CarEdition = CarEdition.BMW_M,
    autoIdleEnabled: Boolean = false,
    activeMood: MusicMood? = null,
    onSelectStyle: (CarEdition) -> Unit = {},
    onToggleAutoIdle: () -> Unit = {},
    onTogglePlayPause: () -> Unit = {},
    onPreviousTrack: () -> Unit = {},
    onNextTrack: () -> Unit = {},
    onClose: () -> Unit = {}
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember { context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE) }

    var selectedEdition by remember {
        val saved = prefs.getString("car_edge_edition", style.id)
        mutableStateOf(CarEdition.fromId(saved))
    }
    var selectedSkin by remember {
        val savedSkin = prefs.getString("car_rgb_skin", CarSkinTheme.HYPER_TACH.id)
        mutableStateOf(CarSkinTheme.fromId(savedSkin))
    }

    var showHudControls by remember { mutableStateOf(true) }
    var ultraDimMode by remember { mutableStateOf(false) }
    var clockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val liveMood = remember(activeMood, track?.mood) {
        val trackMood = track?.mood?.takeIf { it != MusicMood.ALL }
        trackMood ?: activeMood ?: MusicMood.ALL
    }
    val moodProfile = remember(liveMood) { resolveMoodRgbProfile(liveMood) }

    // Smooth color transitions between car brand DNA and the active song's mood
    val blendWeight = moodProfile.moodBlendWeight
    val livePrimary by animateColorAsState(
        targetValue = lerp(selectedEdition.primaryColor, moodProfile.primaryGlow, blendWeight),
        animationSpec = tween(durationMillis = 850),
        label = "rgb_live_primary"
    )
    val liveSecondary by animateColorAsState(
        targetValue = lerp(selectedEdition.secondaryColor, moodProfile.secondaryGlow, blendWeight),
        animationSpec = tween(durationMillis = 850),
        label = "rgb_live_secondary"
    )
    val liveAccent by animateColorAsState(
        targetValue = lerp(selectedEdition.accentColor, moodProfile.accentGlow, blendWeight),
        animationSpec = tween(durationMillis = 850),
        label = "rgb_live_accent"
    )

    val blendedCorners = remember(selectedEdition, livePrimary, liveSecondary, liveAccent, blendWeight) {
        if (blendWeight <= 0.01f) {
            listOf(
                selectedEdition.cornerTopLeft,
                selectedEdition.cornerTopRight,
                selectedEdition.cornerBottomLeft,
                selectedEdition.cornerBottomRight
            )
        } else {
            listOf(
                listOf(livePrimary, lerp(selectedEdition.cornerTopLeft[1], liveSecondary, blendWeight), liveAccent),
                listOf(liveAccent, lerp(selectedEdition.cornerTopRight[1], livePrimary, blendWeight), liveSecondary),
                listOf(liveSecondary, livePrimary, lerp(selectedEdition.cornerBottomLeft[2], liveAccent, blendWeight)),
                listOf(liveAccent, liveSecondary, livePrimary)
            )
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            clockMillis = System.currentTimeMillis()
        }
    }

    // Auto-hide HUD controls after 4s of inactivity so screen turns pure stealth cockpit
    LaunchedEffect(showHudControls, selectedEdition, selectedSkin, ultraDimMode) {
        if (showHudControls) {
            delay(4_000L)
            showHudControls = false
        }
    }

    // Manage Activity screen-keep-on, lock-screen show, immersive bars, and OLED brightness
    DisposableEffect(ultraDimMode) {
        val activity = context.findHostActivity()
        val window = activity?.window
        val controller = if (window != null) WindowCompat.getInsetsController(window, view) else null

        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            activity?.setShowWhenLocked(true)
        }
        window?.attributes = window?.attributes?.apply {
            screenBrightness = if (ultraDimMode) 0.08f else 0.58f
        }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                activity?.setShowWhenLocked(false)
            }
            window?.attributes = window?.attributes?.apply {
                screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val bpmValue = (track?.bpm ?: 118).coerceIn(68, 178)
    val bpmMs = remember(bpmValue) {
        ((60_000f / bpmValue) * 1.30f).roundToInt().coerceIn(420, 1_100)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "car_rgb_edge_transition")
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = moodProfile.shimmerDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_phase"
    )
    val beatPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = bpmMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beat_pulse"
    )
    val driftAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "oled_pixel_drift"
    )

    val effectivePulse = if (isPlaying) {
        (beatPulse * moodProfile.intensityBoost).coerceIn(0.45f, 1.15f)
    } else {
        0.42f
    }
    val driftX = (cos(driftAngle) * 4f).roundToInt()
    val driftY = (sin(driftAngle) * 4f).roundToInt()

    val timeLabel = remember(clockMillis / 1000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockMillis))
    }
    val dateLabel = remember(clockMillis / 60_000L) {
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(clockMillis)).uppercase()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black) // 100% Pure OLED True Black for battery savings
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showHudControls = !showHudControls
            }
            .testTag("bmw_rgb_ambient_overlay")
    ) {
        // Layer 1: Supercar Cockpit Theme Skin & Edge Mood Aura (keeps center pitch-black OLED)
        CarCockpitSkinCanvas(
            skin = selectedSkin,
            primaryColor = livePrimary,
            secondaryColor = liveSecondary,
            accentColor = liveAccent,
            shimmerPhase = shimmerPhase,
            beatPulse = effectivePulse,
            isPlaying = isPlaying,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 2: Stationary 4-Corner Vibrant Neon RGB Laser Show (mood-adaptive colors, NO SPINNING!)
        CarFourCornersRgbLaserCanvas(
            shimmerPhase = shimmerPhase,
            beatPulse = effectivePulse,
            cornerTopLeft = blendedCorners[0],
            cornerTopRight = blendedCorners[1],
            cornerBottomLeft = blendedCorners[2],
            cornerBottomRight = blendedCorners[3],
            modifier = Modifier.fillMaxSize()
        )

        // Layer 3: Centered Cockpit Telemetry, Emblem, Mood Tag, Track Card & Controls (Anti-Burn-In Drift)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 16.dp)
                .offset { IntOffset(driftX, driftY) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Minimal Digital Clock + Active Mood Glow Pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Thin,
                        fontSize = 52.sp,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White.copy(alpha = if (ultraDimMode) 0.68f else 0.95f)
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.2.sp
                    ),
                    color = livePrimary.copy(alpha = 0.92f)
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Mood RGB Status Pill showing exact active mood driving lighting & pulse
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = livePrimary.copy(alpha = 0.10f),
                    border = BorderStroke(0.6.dp, liveAccent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(liveAccent)
                        )
                        Text(
                            text = moodProfile.tagLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Centerpiece: Supercar Cockpit Gauge/Halo + Upgraded 3D Emblem + Badge + Track Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(182.dp)
                ) {
                    if (selectedSkin == CarSkinTheme.HYPER_TACH || selectedSkin == CarSkinTheme.GT_CARBON) {
                        CenterTachometerRingCanvas(
                            bpm = bpmValue,
                            beatPulse = effectivePulse,
                            shimmerPhase = shimmerPhase,
                            isPlaying = isPlaying,
                            isGtWing = selectedSkin == CarSkinTheme.GT_CARBON,
                            primaryColor = livePrimary,
                            secondaryColor = liveSecondary,
                            accentColor = liveAccent,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    CarEmblemDisplay(
                        edition = selectedEdition,
                        size = 112.dp,
                        beatPulse = effectivePulse,
                        shimmerPhase = shimmerPhase,
                        haloPrimary = livePrimary,
                        haloAccent = liveAccent
                    )
                }

                CarEditionBadge(
                    edition = selectedEdition,
                    primaryColor = livePrimary,
                    secondaryColor = liveSecondary,
                    accentColor = liveAccent,
                    beatPulse = effectivePulse,
                    skinLabel = if (selectedSkin == CarSkinTheme.PURE_OLED) "PURE OLED" else selectedSkin.title.uppercase()
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Active Music Track Card (Ultra-minimal OLED card with Mood + Car gradient border)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xB8000000),
                    border = BorderStroke(
                        0.85.dp,
                        Brush.horizontalGradient(
                            listOf(
                                livePrimary.copy(alpha = 0.85f),
                                liveSecondary.copy(alpha = 0.68f),
                                liveAccent.copy(alpha = 0.85f)
                            )
                        )
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0E1118)),
                            contentAlignment = Alignment.Center
                        ) {
                            val art = track?.artworkUrl
                            if (!art.isNullOrBlank()) {
                                AsyncImage(
                                    model = art,
                                    contentDescription = track.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = livePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = track?.title ?: "${selectedEdition.title} Ambient Audio",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track?.let { "${it.artist} • $bpmValue BPM • ${liveMood.label}" }
                                    ?: "${selectedEdition.subtitle} • Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA0AEC0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Mini Live Beat Equalizer Bars synced to mood + car colors
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(22.dp)
                        ) {
                            val eqColors = listOf(livePrimary, liveSecondary, liveAccent, livePrimary)
                            eqColors.forEachIndexed { idx, col ->
                                val barRatio = if (isPlaying) {
                                    0.26f + 0.74f * abs(
                                        sin((shimmerPhase * 2f * PI + idx * 1.15f).toDouble()).toFloat()
                                    ) * effectivePulse.coerceAtMost(1f)
                                } else {
                                    0.18f
                                }
                                Box(
                                    modifier = Modifier
                                        .width(3.4.dp)
                                        .height((22f * barRatio).dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(col)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Section: Car Skin + Car Brand + Playback HUD Controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !showHudControls,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(250))
                ) {
                    Text(
                        text = "Tap screen for Car Skins, Logos & Controls • Back to exit",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = Color.White.copy(alpha = 0.30f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showHudControls,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(250))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Row 1: Supercar Cockpit Skin Theme Selector
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp)
                        ) {
                            CarSkinTheme.entries.forEach { skin ->
                                val isSkinSelected = selectedSkin == skin
                                Surface(
                                    onClick = {
                                        selectedSkin = skin
                                        prefs.edit().putString("car_rgb_skin", skin.id).apply()
                                    },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isSkinSelected) liveAccent.copy(alpha = 0.22f) else Color(0xFF0A0D13),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isSkinSelected) liveAccent else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier.testTag("car_skin_${skin.id}")
                                ) {
                                    Text(
                                        text = skin.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSkinSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = 10.sp
                                        ),
                                        color = if (isSkinSelected) liveAccent else Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // Row 2: Luxury Car Brand Selector
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp)
                        ) {
                            CarEdition.entries.forEach { car ->
                                val isSelected = selectedEdition == car
                                Surface(
                                    onClick = {
                                        selectedEdition = car
                                        onSelectStyle(car)
                                        prefs.edit().putString("car_edge_edition", car.id).apply()
                                    },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isSelected) car.primaryColor else Color(0xFF10131A),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isSelected) car.accentColor else Color.White.copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier.testTag("car_style_${car.id}")
                                ) {
                                    Text(
                                        text = car.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                            fontSize = 10.5.sp
                                        ),
                                        color = if (isSelected) Color.Black else Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // Row 3: Playback, OLED Ultra-Dim, and Close Controls Strip
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0xEB0A0D14),
                            border = BorderStroke(0.75.dp, livePrimary.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { ultraDimMode = !ultraDimMode },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (ultraDimMode) Icons.Rounded.Brightness4 else Icons.Rounded.BrightnessHigh,
                                        contentDescription = "Toggle OLED Ultra-Dim",
                                        tint = if (ultraDimMode) livePrimary else Color.White
                                    )
                                }

                                IconButton(
                                    onClick = onPreviousTrack,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous Song", tint = Color.White)
                                }

                                Surface(
                                    onClick = onTogglePlayPause,
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) "Pause" else "Play",
                                            tint = Color.Black,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onNextTrack,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next Song", tint = Color.White)
                                }

                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("car_rgb_close_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Exit Ambient Show", tint = liveAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders the selected Supercar Cockpit Skin behind the UI while keeping the center pitch black (#000000).
 */
@Composable
private fun CarCockpitSkinCanvas(
    skin: CarSkinTheme,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    shimmerPhase: Float,
    beatPulse: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Ambient mood edge sheen along top & bottom periphery (keeps middle true #000000)
        val topWashAlpha = (0.14f * beatPulse).coerceIn(0.05f, 0.22f)
        val bottomWashAlpha = (0.16f * beatPulse).coerceIn(0.06f, 0.24f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = topWashAlpha), Color.Transparent),
                startY = 0f,
                endY = h * 0.26f
            ),
            size = Size(w, h * 0.26f)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = bottomWashAlpha)),
                startY = h * 0.74f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.74f),
            size = Size(w, h * 0.26f)
        )

        when (skin) {
            CarSkinTheme.PURE_OLED -> Unit
            CarSkinTheme.HYPER_TACH -> {
                // Sleek fighter-style side wing speed lines
                val cy = h * 0.48f
                val step = 12.dp.toPx()
                for (i in 0 until 4) {
                    val yOff = (i - 1.5f) * step
                    val alpha = (0.14f - i * 0.02f) * beatPulse
                    drawLine(
                        color = primaryColor.copy(alpha = alpha),
                        start = Offset(0f, cy + yOff),
                        end = Offset(w * 0.14f, cy + yOff - 10.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx()
                    )
                    drawLine(
                        color = accentColor.copy(alpha = alpha),
                        start = Offset(w, cy + yOff),
                        end = Offset(w * 0.86f, cy + yOff - 10.dp.toPx()),
                        strokeWidth = 1.4.dp.toPx()
                    )
                }
            }
            CarSkinTheme.GT_CARBON -> {
                // Forged Carbon diagonal weave bands along left and right margins
                val weaveStep = 14.dp.toPx()
                val wingW = w * 0.14f
                var y = h * 0.18f
                while (y < h * 0.78f) {
                    drawLine(
                        color = Color(0xFF1F2937).copy(alpha = 0.55f),
                        start = Offset(0f, y),
                        end = Offset(wingW, y + 16.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = primaryColor.copy(alpha = 0.16f * beatPulse),
                        start = Offset(0f, y + 3.dp.toPx()),
                        end = Offset(wingW * 0.7f, y + 14.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFF1F2937).copy(alpha = 0.55f),
                        start = Offset(w, y),
                        end = Offset(w - wingW, y + 16.dp.toPx()),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawLine(
                        color = accentColor.copy(alpha = 0.16f * beatPulse),
                        start = Offset(w, y + 3.dp.toPx()),
                        end = Offset(w - wingW * 0.7f, y + 14.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += weaveStep
                }
            }
            CarSkinTheme.STEALTH_HEX -> {
                // Lamborghini-inspired hexagonal honeycomb nodes near upper & lower flanks
                val hexR = 16.dp.toPx()
                val centers = listOf(
                    Offset(w * 0.10f, h * 0.25f),
                    Offset(w * 0.18f, h * 0.29f),
                    Offset(w * 0.90f, h * 0.25f),
                    Offset(w * 0.82f, h * 0.29f),
                    Offset(w * 0.11f, h * 0.68f),
                    Offset(w * 0.89f, h * 0.68f)
                )
                centers.forEachIndexed { idx, c ->
                    val hexPath = Path()
                    for (v in 0 until 6) {
                        val ang = Math.toRadians((60 * v + 30).toDouble())
                        val vx = c.x + (hexR * cos(ang)).toFloat()
                        val vy = c.y + (hexR * sin(ang)).toFloat()
                        if (v == 0) hexPath.moveTo(vx, vy) else hexPath.lineTo(vx, vy)
                    }
                    hexPath.close()
                    val strokeCol = if (idx % 2 == 0) primaryColor else accentColor
                    drawPath(
                        path = hexPath,
                        color = strokeCol.copy(alpha = 0.28f * beatPulse),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
            CarSkinTheme.CYBER_GRID -> {
                // Le Mans / Synthwave perspective laser horizon grid at bottom cockpit
                val horizonY = h * 0.66f
                val bottomY = h * 0.94f
                val gridAlpha = if (isPlaying) 0.30f * beatPulse else 0.14f

                for (row in 0..4) {
                    val t = row / 4f
                    val yPos = horizonY + (bottomY - horizonY) * (t * t)
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, primaryColor.copy(alpha = gridAlpha), accentColor.copy(alpha = gridAlpha), Color.Transparent)),
                        start = Offset(w * 0.05f, yPos),
                        end = Offset(w * 0.95f, yPos),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                val vanishX = w / 2f
                for (ray in -3..3) {
                    val endX = vanishX + ray * (w * 0.22f)
                    drawLine(
                        color = secondaryColor.copy(alpha = gridAlpha * 0.75f),
                        start = Offset(vanishX + ray * 18.dp.toPx(), horizonY),
                        end = Offset(endX, bottomY),
                        strokeWidth = 0.9.dp.toPx()
                    )
                }
            }
        }
    }
}

/**
 * Center Supercar RPM / BPM Telemetry Gauge surrounding the 3D Car Emblem.
 */
@Composable
private fun CenterTachometerRingCanvas(
    bpm: Int,
    beatPulse: Float,
    shimmerPhase: Float,
    isPlaying: Boolean,
    isGtWing: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val gaugeR = (minOf(size.width, size.height) / 2f) - 4.dp.toPx()

        // Outer Carbon Track Ring
        drawArc(
            color = Color(0xFF171B24),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(cx - gaugeR, cy - gaugeR),
            size = Size(gaugeR * 2f, gaugeR * 2f),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        // RPM / BPM Sweep Arc reacting smoothly to live beat pulse
        val baseFraction = ((bpm - 65f) / 115f).coerceIn(0.25f, 0.78f)
        val liveSweep = 270f * if (isPlaying) {
            (baseFraction + 0.22f * beatPulse).coerceIn(0.25f, 0.98f)
        } else {
            0.22f
        }
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(primaryColor, secondaryColor, accentColor, primaryColor),
                center = Offset(cx, cy)
            ),
            startAngle = 135f,
            sweepAngle = liveSweep,
            useCenter = false,
            topLeft = Offset(cx - gaugeR, cy - gaugeR),
            size = Size(gaugeR * 2f, gaugeR * 2f),
            style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Precision Gauge Tick Marks (with Redline Zone at high RPM)
        val totalTicks = 24
        for (i in 0..totalTicks) {
            val deg = 135f + (270f / totalTicks) * i
            val rad = Math.toRadians(deg.toDouble())
            val isMajor = i % 3 == 0
            val isRedline = i >= (totalTicks * 0.78f).toInt()
            val innerR = gaugeR - if (isMajor) 12.dp.toPx() else 7.dp.toPx()
            val outerR = gaugeR - 3.dp.toPx()

            val x1 = cx + (innerR * cos(rad)).toFloat()
            val y1 = cy + (innerR * sin(rad)).toFloat()
            val x2 = cx + (outerR * cos(rad)).toFloat()
            val y2 = cy + (outerR * sin(rad)).toFloat()

            drawLine(
                color = when {
                    isRedline -> accentColor.copy(alpha = 0.90f * beatPulse.coerceAtMost(1f))
                    isMajor -> primaryColor.copy(alpha = 0.85f)
                    else -> Color.White.copy(alpha = 0.30f)
                },
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = if (isMajor) 1.8.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Optional GT Twin Side Bracket Arcs
        if (isGtWing) {
            val outerR = gaugeR + 3.dp.toPx()
            drawArc(
                color = secondaryColor.copy(alpha = 0.45f * beatPulse.coerceAtMost(1f)),
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = primaryColor.copy(alpha = 0.45f * beatPulse.coerceAtMost(1f)),
                startAngle = 145f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * 4-Corner Stationary RGB Neon Laser System:
 * - Anchored firmly on the four corners of the screen (NO rotating/spinning!)
 * - Adaptive color stops blended live with song MusicMood
 * - 100% OLED true black (#000000) middle ground
 */
@Composable
private fun CarFourCornersRgbLaserCanvas(
    shimmerPhase: Float,
    beatPulse: Float,
    cornerTopLeft: List<Color>,
    cornerTopRight: List<Color>,
    cornerBottomLeft: List<Color>,
    cornerBottomRight: List<Color>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val cornerR = 36.dp.toPx().coerceIn(24f, 48.dp.toPx())
        val armX = minOf(w * 0.34f, 140.dp.toPx())
        val armY = minOf(h * 0.23f, 192.dp.toPx())

        val laserCoreW = 1.9.dp.toPx()
        val shimmerW = 3.8.dp.toPx()
        val auraW = 7.5.dp.toPx()

        // 1. Subtle perimeter hairline grounding full display edge
        drawRoundRect(
            color = Color(0x2B475569),
            topLeft = Offset(1.5f, 1.5f),
            size = Size(w - 3f, h - 3f),
            cornerRadius = CornerRadius(cornerR, cornerR),
            style = Stroke(width = 0.8.dp.toPx())
        )

        val pulseMod = 0.84f + 0.16f * sin(shimmerPhase * 2f * PI.toFloat())
        val clampedPulse = beatPulse.coerceIn(0.4f, 1.15f)

        // 2. Corner 1: TOP-LEFT
        val tlPath = Path().apply {
            moveTo(armX, laserCoreW / 2f)
            lineTo(cornerR, laserCoreW / 2f)
            quadraticTo(laserCoreW / 2f, laserCoreW / 2f, laserCoreW / 2f, cornerR)
            lineTo(laserCoreW / 2f, armY)
        }
        val tlBrush = Brush.linearGradient(colors = cornerTopLeft, start = Offset(armX, 0f), end = Offset(0f, armY))
        drawPath(tlPath, brush = tlBrush, alpha = (0.22f * clampedPulse).coerceAtMost(0.45f), style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(tlPath, brush = tlBrush, alpha = (0.48f * clampedPulse * pulseMod).coerceAtMost(0.78f), style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(tlPath, brush = tlBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // 3. Corner 2: TOP-RIGHT
        val trPath = Path().apply {
            moveTo(w - armX, laserCoreW / 2f)
            lineTo(w - cornerR, laserCoreW / 2f)
            quadraticTo(w - laserCoreW / 2f, laserCoreW / 2f, w - laserCoreW / 2f, cornerR)
            lineTo(w - laserCoreW / 2f, armY)
        }
        val trBrush = Brush.linearGradient(colors = cornerTopRight, start = Offset(w - armX, 0f), end = Offset(w, armY))
        drawPath(trPath, brush = trBrush, alpha = (0.22f * clampedPulse).coerceAtMost(0.45f), style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(trPath, brush = trBrush, alpha = (0.48f * clampedPulse * pulseMod).coerceAtMost(0.78f), style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(trPath, brush = trBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // 4. Corner 3: BOTTOM-LEFT
        val blPath = Path().apply {
            moveTo(armX, h - laserCoreW / 2f)
            lineTo(cornerR, h - laserCoreW / 2f)
            quadraticTo(laserCoreW / 2f, h - laserCoreW / 2f, laserCoreW / 2f, h - cornerR)
            lineTo(laserCoreW / 2f, h - armY)
        }
        val blBrush = Brush.linearGradient(colors = cornerBottomLeft, start = Offset(armX, h), end = Offset(0f, h - armY))
        drawPath(blPath, brush = blBrush, alpha = (0.22f * clampedPulse).coerceAtMost(0.45f), style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(blPath, brush = blBrush, alpha = (0.48f * clampedPulse * pulseMod).coerceAtMost(0.78f), style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(blPath, brush = blBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // 5. Corner 4: BOTTOM-RIGHT
        val brPath = Path().apply {
            moveTo(w - armX, h - laserCoreW / 2f)
            lineTo(w - cornerR, h - laserCoreW / 2f)
            quadraticTo(w - laserCoreW / 2f, h - laserCoreW / 2f, w - laserCoreW / 2f, h - cornerR)
            lineTo(w - laserCoreW / 2f, h - armY)
        }
        val brBrush = Brush.linearGradient(colors = cornerBottomRight, start = Offset(w - armX, h), end = Offset(w, h - armY))
        drawPath(brPath, brush = brBrush, alpha = (0.22f * clampedPulse).coerceAtMost(0.45f), style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(brPath, brush = brBrush, alpha = (0.48f * clampedPulse * pulseMod).coerceAtMost(0.78f), style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(brPath, brush = brBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // Luminous laser corner sparks
        val sparkR = 2.6.dp.toPx() * (0.8f + 0.3f * clampedPulse)
        drawCircle(color = cornerTopLeft.first(), radius = sparkR, center = Offset(cornerR * 0.7f, cornerR * 0.7f), alpha = 0.85f)
        drawCircle(color = cornerTopRight.first(), radius = sparkR, center = Offset(w - cornerR * 0.7f, cornerR * 0.7f), alpha = 0.85f)
        drawCircle(color = cornerBottomLeft.first(), radius = sparkR, center = Offset(cornerR * 0.7f, h - cornerR * 0.7f), alpha = 0.85f)
        drawCircle(color = cornerBottomRight.first(), radius = sparkR, center = Offset(w - cornerR * 0.7f, h - cornerR * 0.7f), alpha = 0.85f)
    }
}

/**
 * Ultra-attractive, sculpted 3D metallic luxury supercar emblems.
 */
@Composable
private fun CarEmblemDisplay(
    edition: CarEdition,
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(
        modifier = Modifier.size(size + 22.dp),
        contentAlignment = Alignment.Center
    ) {
        when (edition) {
            CarEdition.BMW_M -> BmwEmblemCanvas(size, beatPulse, shimmerPhase, haloPrimary, haloAccent)
            CarEdition.MERCEDES_AMG -> MercedesAmgEmblemCanvas(size, beatPulse, shimmerPhase, haloPrimary, haloAccent)
            CarEdition.PORSCHE_GT -> PorscheGtEmblemCanvas(size, beatPulse, shimmerPhase, haloPrimary, haloAccent)
            CarEdition.FERRARI_SCUDERIA -> FerrariScuderiaEmblemCanvas(size, beatPulse, shimmerPhase, haloPrimary, haloAccent)
            CarEdition.LAMBORGHINI_SQUADRA -> LamborghiniEmblemCanvas(size, beatPulse, shimmerPhase, haloPrimary, haloAccent)
            CarEdition.AUDI_RS -> AudiRsEmblemCanvas(size, beatPulse, shimmerPhase, haloPrimary, haloAccent)
        }
    }
}

/**
 * 1. BMW ///M Roundel: Sculpted 3D chrome bevel, enamel gloss, Bavarian quadrants + iconic M tri-color wing badge.
 */
@Composable
private fun BmwEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val radius = size.toPx() / 2f

            // Mood + M-Motorsport Outer Halo Ring
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(haloPrimary, Color(0xFF1C69D4), haloAccent, haloPrimary),
                    center = Offset(cx, cy)
                ),
                radius = radius * 1.07f,
                center = Offset(cx, cy),
                alpha = (0.76f * beatPulse).coerceIn(0.3f, 0.95f),
                style = Stroke(width = 2.4.dp.toPx())
            )

            // 3D Extruded Chrome Outer Bezel
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                    start = Offset(cx - radius, cy - radius),
                    end = Offset(cx + radius, cy + radius)
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(color = Color(0xFF1E293B), radius = radius * 0.94f, center = Offset(cx, cy))

            // Glossy Black Enamel Ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A1F2B), Color(0xFF06080C)),
                    center = Offset(cx, cy),
                    radius = radius * 0.90f
                ),
                radius = radius * 0.90f,
                center = Offset(cx, cy)
            )

            // Inner Silver Collar Ring
            val innerRadius = radius * 0.62f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFFFFFFFF)),
                    start = Offset(cx - innerRadius, cy - innerRadius),
                    end = Offset(cx + innerRadius, cy + innerRadius)
                ),
                radius = innerRadius + 2.8f,
                center = Offset(cx, cy)
            )

            // 4 Bavarian Quadrants
            val qTopLeft = Offset(cx - innerRadius, cy - innerRadius)
            val qSize = Size(innerRadius * 2f, innerRadius * 2f)
            val bavarianBlue = Color(0xFF0066B1)
            val pearlWhite = Color(0xFFF8FAFC)

            drawArc(color = pearlWhite, startAngle = 270f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            drawArc(color = bavarianBlue, startAngle = 0f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            drawArc(color = pearlWhite, startAngle = 90f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            drawArc(color = bavarianBlue, startAngle = 180f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)

            // Crosshair Separators & Dome Rivet
            drawLine(color = Color(0xFFDCE3EE), start = Offset(cx - innerRadius, cy), end = Offset(cx + innerRadius, cy), strokeWidth = 1.8.dp.toPx())
            drawLine(color = Color(0xFFDCE3EE), start = Offset(cx, cy - innerRadius), end = Offset(cx, cy + innerRadius), strokeWidth = 1.8.dp.toPx())
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFF64748B)), center = Offset(cx, cy), radius = 3.5.dp.toPx()),
                radius = 3.5.dp.toPx(),
                center = Offset(cx, cy)
            )

            // Specular Curved Glass Highlight
            val sheenPath = Path().apply {
                moveTo(cx - innerRadius * 0.95f, cy)
                cubicTo(cx - innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.95f, cy)
                cubicTo(cx + innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.95f, cy)
                close()
            }
            drawPath(sheenPath, color = Color.White.copy(alpha = 0.25f))

            // Iconic Slanted ///M Tri-Color Stripes Emblem on bottom-right corner
            val mY = cy + radius * 0.58f
            val mH = 11.dp.toPx()
            val stripeW = 4.2.dp.toPx()
            val gap = 1.4.dp.toPx()
            val slant = 4.5.dp.toPx()
            val baseMStart = cx + radius * 0.22f
            val mColors = listOf(Color(0xFF00B4D8), Color(0xFF1D4ED8), Color(0xFFFF003C))
            mColors.forEachIndexed { idx, col ->
                val sx = baseMStart + idx * (stripeW + gap)
                val stripe = Path().apply {
                    moveTo(sx + slant, mY)
                    lineTo(sx + slant + stripeW, mY)
                    lineTo(sx + stripeW, mY + mH)
                    lineTo(sx, mY + mH)
                    close()
                }
                drawPath(stripe, color = col)
            }
        }

        // Crisp curved B M W top letters
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("B", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp), color = Color.White)
            Text("M", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp), color = Color.White, modifier = Modifier.offset(y = (-2).dp))
            Text("W", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp), color = Color.White)
        }
    }
}

/**
 * 2. Mercedes-AMG: 3D Faceted Chrome Star + Laurel Wreath ticks & dual-tone titanium sheen.
 */
@Composable
private fun MercedesAmgEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = size.toPx() / 2f

        // Mood-adaptive + Petronas Outer Halo Ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(haloPrimary, Color(0xFFFFFFFF), haloAccent, haloPrimary),
                center = Offset(cx, cy)
            ),
            radius = radius * 1.07f,
            center = Offset(cx, cy),
            alpha = (0.76f * beatPulse).coerceIn(0.3f, 0.95f),
            style = Stroke(width = 2.4.dp.toPx())
        )

        // Heavy 3D Chrome Outer Ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                start = Offset(cx - radius, cy - radius),
                end = Offset(cx + radius, cy + radius)
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Dark Gunmetal Inner Disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF06080D)),
                center = Offset(cx, cy),
                radius = radius * 0.90f
            ),
            radius = radius * 0.90f,
            center = Offset(cx, cy)
        )

        // Etched Silver Laurel Wreath Ring
        drawCircle(
            color = Color(0xFF94A3B8),
            radius = radius * 0.87f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
        for (i in 0 until 24) {
            val ang = Math.toRadians((i * 15).toDouble())
            val rIn = radius * 0.81f
            val rOut = radius * 0.87f
            drawLine(
                color = Color(0xFFCBD5E1).copy(alpha = 0.55f),
                start = Offset(cx + (rIn * cos(ang)).toFloat(), cy + (rIn * sin(ang)).toFloat()),
                end = Offset(cx + (rOut * cos(ang)).toFloat(), cy + (rOut * sin(ang)).toFloat()),
                strokeWidth = 1.1.dp.toPx()
            )
        }

        // The 3-Pointed Faceted Star
        val starRadius = radius * 0.83f
        val angles = listOf(270f, 30f, 150f)
        val centerHubR = radius * 0.17f

        angles.forEach { deg ->
            val rad = Math.toRadians(deg.toDouble())
            val tipX = cx + (starRadius * cos(rad)).toFloat()
            val tipY = cy + (starRadius * sin(rad)).toFloat()
            val leftRad = Math.toRadians((deg - 90.0))
            val rightRad = Math.toRadians((deg + 90.0))

            val leftBaseX = cx + (centerHubR * cos(leftRad)).toFloat()
            val leftBaseY = cy + (centerHubR * sin(leftRad)).toFloat()
            val rightBaseX = cx + (centerHubR * cos(rightRad)).toFloat()
            val rightBaseY = cy + (centerHubR * sin(rightRad)).toFloat()

            val leftPath = Path().apply {
                moveTo(cx, cy)
                lineTo(leftBaseX, leftBaseY)
                lineTo(tipX, tipY)
                close()
            }
            drawPath(
                path = leftPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0)),
                    start = Offset(leftBaseX, leftBaseY),
                    end = Offset(tipX, tipY)
                )
            )

            val rightPath = Path().apply {
                moveTo(cx, cy)
                lineTo(rightBaseX, rightBaseY)
                lineTo(tipX, tipY)
                close()
            }
            drawPath(
                path = rightPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF64748B), Color(0xFF334155)),
                    start = Offset(rightBaseX, rightBaseY),
                    end = Offset(tipX, tipY)
                )
            )

            drawLine(color = Color.White.copy(alpha = 0.96f), start = Offset(cx, cy), end = Offset(tipX, tipY), strokeWidth = 1.5.dp.toPx())
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF475569)),
                center = Offset(cx - 2f, cy - 2f),
                radius = centerHubR
            ),
            radius = centerHubR,
            center = Offset(cx, cy)
        )
    }
}

/**
 * 3. Porsche GT: Authentic Stuttgart Heraldic Gold Crest with sculpted Bezier rearing stallion.
 */
@Composable
private fun PorscheGtEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val w = size.toPx() * 0.84f
            val h = size.toPx() * 1.08f

            drawCircle(
                brush = Brush.sweepGradient(listOf(haloPrimary, Color(0xFFFFD700), haloAccent, haloPrimary), center = Offset(cx, cy)),
                radius = (h / 2f) * 1.07f,
                center = Offset(cx, cy),
                alpha = (0.72f * beatPulse).coerceIn(0.3f, 0.92f),
                style = Stroke(width = 2.3.dp.toPx())
            )

            val shieldPath = Path().apply {
                moveTo(cx - w / 2f, cy - h / 2f)
                lineTo(cx + w / 2f, cy - h / 2f)
                cubicTo(cx + w / 2f, cy - h / 4f, cx + w * 0.44f, cy + h * 0.16f, cx, cy + h / 2f)
                cubicTo(cx - w * 0.44f, cy + h * 0.16f, cx - w / 2f, cy - h / 4f, cx - w / 2f, cy - h / 2f)
                close()
            }

            drawPath(
                path = shieldPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFEA00), Color(0xFFFFD700), Color(0xFFC59B27), Color(0xFFFFE066)),
                    start = Offset(cx - w / 2f, cy - h / 2f),
                    end = Offset(cx + w / 2f, cy + h / 2f)
                )
            )
            drawPath(path = shieldPath, color = Color(0xFF0F1117), style = Stroke(width = 2.8.dp.toPx()))
            drawPath(path = shieldPath, color = Color(0xFFFFF3B0), style = Stroke(width = 1.2.dp.toPx()))

            val headerH = h * 0.19f
            val stripeW = w * 0.38f
            val stripeH = h * 0.29f
            val red = Color(0xFFD5001C)
            val black = Color(0xFF11141A)

            val trY = cy - h / 2f + headerH + 2f
            drawRect(color = red, topLeft = Offset(cx + 3f, trY), size = Size(stripeW, stripeH / 3f))
            drawRect(color = black, topLeft = Offset(cx + 3f, trY + stripeH / 3f), size = Size(stripeW, stripeH / 3f))
            drawRect(color = red, topLeft = Offset(cx + 3f, trY + 2 * stripeH / 3f), size = Size(stripeW, stripeH / 3f))

            val blY = cy + 4f
            drawRect(color = red, topLeft = Offset(cx - stripeW - 3f, blY), size = Size(stripeW, stripeH / 3f))
            drawRect(color = black, topLeft = Offset(cx - stripeW - 3f, blY + stripeH / 3f), size = Size(stripeW, stripeH / 3f))
            drawRect(color = red, topLeft = Offset(cx - stripeW - 3f, blY + 2 * stripeH / 3f), size = Size(stripeW, stripeH / 3f))

            for (i in 0 until 3) {
                val y1 = trY + i * 7.dp.toPx() + 3f
                drawLine(color = black, start = Offset(cx - stripeW - 2f, y1), end = Offset(cx - 5f, y1), strokeWidth = 1.8.dp.toPx())
                val y2 = blY + i * 7.dp.toPx() + 3f
                drawLine(color = black, start = Offset(cx + 5f, y2), end = Offset(cx + stripeW + 2f, y2), strokeWidth = 1.8.dp.toPx())
            }

            // Center Inescutcheon Shield
            val horseW = w * 0.39f
            val horseH = h * 0.43f
            val horseShield = Path().apply {
                moveTo(cx - horseW / 2f, cy - horseH / 2f)
                lineTo(cx + horseW / 2f, cy - horseH / 2f)
                cubicTo(cx + horseW / 2f, cy, cx + horseW * 0.3f, cy + horseH * 0.36f, cx, cy + horseH / 2f)
                cubicTo(cx - horseW * 0.3f, cy + horseH * 0.36f, cx - horseW / 2f, cy, cx - horseW / 2f, cy - horseH / 2f)
                close()
            }
            drawPath(horseShield, color = Color(0xFFFFE57F))
            drawPath(horseShield, color = black, style = Stroke(width = 1.6.dp.toPx()))

            // Sculpted Bezier Rearing Stallion Silhouette
            val stallion = Path().apply {
                // Crest & muzzle
                moveTo(cx - horseW * 0.04f, cy - horseH * 0.36f)
                lineTo(cx + horseW * 0.06f, cy - horseH * 0.39f)
                lineTo(cx + horseW * 0.16f, cy - horseH * 0.28f)
                lineTo(cx + horseW * 0.08f, cy - horseH * 0.24f)
                // Chest & raised front hooves
                cubicTo(cx + horseW * 0.12f, cy - horseH * 0.14f, cx + horseW * 0.26f, cy - horseH * 0.20f, cx + horseW * 0.30f, cy - horseH * 0.14f)
                lineTo(cx + horseW * 0.16f, cy - horseH * 0.06f)
                lineTo(cx + horseW * 0.24f, cy + horseH * 0.02f)
                lineTo(cx + horseW * 0.08f, cy + horseH * 0.06f)
                // Belly to hind hoof
                cubicTo(cx + horseW * 0.05f, cy + horseH * 0.20f, cx + horseW * 0.02f, cy + horseH * 0.35f, cx - horseW * 0.08f, cy + horseH * 0.40f)
                lineTo(cx - horseW * 0.14f, cy + horseH * 0.37f)
                cubicTo(cx - horseW * 0.12f, cy + horseH * 0.18f, cx - horseW * 0.20f, cy + horseH * 0.05f, cx - horseW * 0.16f, cy - horseH * 0.12f)
                // Flowing arched mane & tail curl
                cubicTo(cx - horseW * 0.14f, cy - horseH * 0.24f, cx - horseW * 0.10f, cy - horseH * 0.31f, cx - horseW * 0.04f, cy - horseH * 0.36f)
                close()
            }
            drawPath(stallion, color = black)
        }

        Text(
            text = "PORSCHE",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 8.sp, letterSpacing = 1.8.sp),
            color = Color(0xFF11141A),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
        )
    }
}

/**
 * 4. Ferrari: Modena Yellow Shield, Tricolore banner, Sculpted Cavallino Rampante silhouette.
 */
@Composable
private fun FerrariScuderiaEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val w = size.toPx() * 0.82f
        val h = size.toPx() * 1.06f

        drawCircle(
            brush = Brush.sweepGradient(listOf(haloAccent, Color(0xFFFF1800), haloPrimary, haloAccent), center = Offset(cx, cy)),
            radius = (h / 2f) * 1.07f,
            center = Offset(cx, cy),
            alpha = (0.74f * beatPulse).coerceIn(0.3f, 0.92f),
            style = Stroke(width = 2.3.dp.toPx())
        )

        val shield = Path().apply {
            moveTo(cx - w / 2f, cy - h / 2f)
            lineTo(cx + w / 2f, cy - h / 2f)
            cubicTo(cx + w / 2f, cy - h * 0.2f, cx + w * 0.42f, cy + h * 0.22f, cx, cy + h / 2f)
            cubicTo(cx - w * 0.42f, cy + h * 0.22f, cx - w / 2f, cy - h * 0.2f, cx - w / 2f, cy - h / 2f)
            close()
        }

        drawPath(
            path = shield,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF952), Color(0xFFFFEB3B), Color(0xFFFFD600)),
                center = Offset(cx, cy - h * 0.15f),
                radius = h * 0.65f
            )
        )
        drawPath(shield, color = Color(0xFF0A0C10), style = Stroke(width = 2.6.dp.toPx()))
        drawPath(shield, color = Color.White.copy(alpha = 0.45f), style = Stroke(width = 1.dp.toPx()))

        // Italian Tricolore Crown
        val flagH = h * 0.13f
        val thirdW = w / 3f
        drawRect(color = Color(0xFF009246), topLeft = Offset(cx - w / 2f, cy - h / 2f), size = Size(thirdW, flagH))
        drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(cx - w / 2f + thirdW, cy - h / 2f), size = Size(thirdW, flagH))
        drawRect(color = Color(0xFFCE2B37), topLeft = Offset(cx - w / 2f + 2 * thirdW, cy - h / 2f), size = Size(thirdW, flagH))

        // Sculpted Bezier Cavallino Rampante Silhouette
        val horseColor = Color(0xFF0A0C10)
        val hh = h * 0.54f
        val hw = w * 0.56f
        val hy = cy + h * 0.03f

        val cavallino = Path().apply {
            // Ears & snout
            moveTo(cx + hw * 0.04f, hy - hh * 0.44f)
            lineTo(cx + hw * 0.12f, hy - hh * 0.48f)
            lineTo(cx + hw * 0.28f, hy - hh * 0.34f)
            lineTo(cx + hw * 0.16f, hy - hh * 0.30f)
            // Muscular chest & striking front forelegs
            cubicTo(cx + hw * 0.18f, hy - hh * 0.20f, cx + hw * 0.36f, hy - hh * 0.25f, cx + hw * 0.42f, hy - hh * 0.16f)
            lineTo(cx + hw * 0.22f, hy - hh * 0.06f)
            lineTo(cx + hw * 0.35f, hy + hh * 0.05f)
            lineTo(cx + hw * 0.15f, hy + hh * 0.09f)
            // Hindquarters & hooves planted
            cubicTo(cx + hw * 0.08f, hy + hh * 0.26f, cx + hw * 0.02f, hy + hh * 0.42f, cx - hw * 0.10f, hy + hh * 0.46f)
            lineTo(cx - hw * 0.18f, hy + hh * 0.42f)
            cubicTo(cx - hw * 0.14f, hy + hh * 0.24f, cx - hw * 0.26f, hy + hh * 0.06f, cx - hw * 0.20f, hy - hh * 0.14f)
            // Arched neck & mane
            cubicTo(cx - hw * 0.16f, hy - hh * 0.28f, cx - hw * 0.08f, hy - hh * 0.36f, cx + hw * 0.04f, hy - hh * 0.44f)
            close()
        }
        drawPath(cavallino, color = horseColor)

        // Plumed Tail arching backward over croup
        val tailPath = Path().apply {
            moveTo(cx - hw * 0.18f, hy + hh * 0.14f)
            cubicTo(cx - hw * 0.45f, hy - hh * 0.06f, cx - hw * 0.36f, hy - hh * 0.36f, cx - hw * 0.18f, hy - hh * 0.28f)
        }
        drawPath(tailPath, color = horseColor, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))

        // Crisp "S" & "F" Scuderia initials
        val sfY = cy + h * 0.27f
        val fontStroke = 1.7.dp.toPx()
        val sX = cx - w * 0.27f
        val sPath = Path().apply {
            moveTo(sX + 6.dp.toPx(), sfY)
            lineTo(sX, sfY)
            lineTo(sX, sfY + 3.5.dp.toPx())
            lineTo(sX + 6.dp.toPx(), sfY + 3.5.dp.toPx())
            lineTo(sX + 6.dp.toPx(), sfY + 7.dp.toPx())
            lineTo(sX, sfY + 7.dp.toPx())
        }
        drawPath(sPath, color = horseColor, style = Stroke(width = fontStroke, join = StrokeJoin.Round))

        val fX = cx + w * 0.20f
        val fPath = Path().apply {
            moveTo(fX + 6.dp.toPx(), sfY)
            lineTo(fX, sfY)
            lineTo(fX, sfY + 7.dp.toPx())
            moveTo(fX, sfY + 3.5.dp.toPx())
            lineTo(fX + 5.dp.toPx(), sfY + 3.5.dp.toPx())
        }
        drawPath(fPath, color = horseColor, style = Stroke(width = fontStroke, cap = StrokeCap.Square))
    }
}

/**
 * 5. Lamborghini: Stealth faceted shield, metallic gold trim, and sculpted charging Toro Scatenato bull.
 */
@Composable
private fun LamborghiniEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val w = size.toPx() * 0.86f
            val h = size.toPx() * 1.08f

            drawCircle(
                brush = Brush.sweepGradient(listOf(haloPrimary, Color(0xFFFFD600), haloAccent, haloPrimary), center = Offset(cx, cy)),
                radius = (h / 2f) * 1.07f,
                center = Offset(cx, cy),
                alpha = (0.74f * beatPulse).coerceIn(0.3f, 0.92f),
                style = Stroke(width = 2.3.dp.toPx())
            )

            val shield = Path().apply {
                moveTo(cx - w / 2f, cy - h / 2f)
                lineTo(cx + w / 2f, cy - h / 2f)
                lineTo(cx + w * 0.44f, cy + h * 0.18f)
                lineTo(cx, cy + h / 2f)
                lineTo(cx - w * 0.44f, cy + h * 0.18f)
                close()
            }

            drawPath(
                path = shield,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F2430), Color(0xFF090A0E)),
                    center = Offset(cx, cy),
                    radius = h * 0.6f
                )
            )
            drawPath(
                path = shield,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF176), Color(0xFFFFD600), Color(0xFFFFB300), Color(0xFFFF8F00)),
                    start = Offset(cx - w / 2f, cy - h / 2f),
                    end = Offset(cx + w / 2f, cy + h / 2f)
                ),
                style = Stroke(width = 2.8.dp.toPx())
            )

            // Sculpted Charging Golden Bull Silhouette
            val bullBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF59D), Color(0xFFFFD600), Color(0xFFFF8F00)),
                start = Offset(cx - w * 0.35f, cy - 16.dp.toPx()),
                end = Offset(cx + w * 0.35f, cy + 20.dp.toPx())
            )
            val by = cy + 4.dp.toPx()
            val bull = Path().apply {
                // Lowered horn & head charging left
                moveTo(cx - w * 0.38f, by - 11.dp.toPx())
                quadraticTo(cx - w * 0.30f, by - 5.dp.toPx(), cx - w * 0.22f, by - 9.dp.toPx())
                // Massive arched shoulder hump & muscular spine
                cubicTo(cx - w * 0.10f, by - 18.dp.toPx(), cx + w * 0.14f, by - 10.dp.toPx(), cx + w * 0.28f, by - 2.dp.toPx())
                // Hind leg kicking back
                lineTo(cx + w * 0.24f, by + 16.dp.toPx())
                lineTo(cx + w * 0.17f, by + 16.dp.toPx())
                lineTo(cx + w * 0.16f, by + 4.dp.toPx())
                // Lean belly
                lineTo(cx - w * 0.10f, by + 6.dp.toPx())
                // Front charging foreleg
                lineTo(cx - w * 0.20f, by + 17.dp.toPx())
                lineTo(cx - w * 0.27f, by + 15.dp.toPx())
                lineTo(cx - w * 0.20f, by + 3.dp.toPx())
                // Snout & lower horn
                lineTo(cx - w * 0.34f, by + 4.dp.toPx())
                close()
            }
            drawPath(bull, brush = bullBrush)

            // Whipped Tail arching over back
            val tail = Path().apply {
                moveTo(cx + w * 0.27f, by - 2.dp.toPx())
                cubicTo(cx + w * 0.36f, by - 14.dp.toPx(), cx + w * 0.20f, by - 20.dp.toPx(), cx + w * 0.25f, by - 22.dp.toPx())
            }
            drawPath(tail, color = Color(0xFFFFD600), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }

        Text(
            text = "LAMBORGHINI",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 6.8.sp, letterSpacing = 1.2.sp),
            color = Color(0xFFFFD600),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 17.dp)
        )
    }
}

/**
 * 6. Audi RS: 4 Intertwined 3D Chrome Rings + Glowing Audi Sport red rhombus & crisp vector RS badge.
 */
@Composable
private fun AudiRsEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = size.toPx() / 2f

        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(haloAccent, Color(0xFFFFFFFF), haloPrimary, haloAccent),
                center = Offset(cx, cy)
            ),
            radius = radius * 1.07f,
            center = Offset(cx, cy),
            alpha = (0.76f * beatPulse).coerceIn(0.3f, 0.95f),
            style = Stroke(width = 2.3.dp.toPx())
        )

        val ringR = radius * 0.33f
        val ringSpacing = ringR * 1.34f
        val ringStartX = cx - (1.5f * ringSpacing)
        val ringY = cy - 9.dp.toPx()
        val strokeW = 2.9.dp.toPx()

        for (i in 0 until 4) {
            val ringX = ringStartX + (i * ringSpacing)
            // Subtle drop shadow ring for 3D depth
            drawCircle(
                color = Color.Black.copy(alpha = 0.6f),
                radius = ringR,
                center = Offset(ringX + 1.dp.toPx(), ringY + 1.5.dp.toPx()),
                style = Stroke(width = strokeW)
            )
            // Polished Chrome Ring
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFF8FAFC), Color(0xFF475569)),
                    start = Offset(ringX - ringR, ringY - ringR),
                    end = Offset(ringX + ringR, ringY + ringR)
                ),
                radius = ringR,
                center = Offset(ringX, ringY),
                style = Stroke(width = strokeW)
            )
            drawArc(
                color = Color.White,
                startAngle = 200f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(ringX - ringR, ringY - ringR),
                size = Size(ringR * 2f, ringR * 2f),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        // Slanted Red Audi Sport Rhombus
        val rhombW = 19.dp.toPx()
        val rhombH = 11.dp.toPx()
        val rhombSlant = 6.dp.toPx()
        val rhombX = cx - rhombW - 10.dp.toPx()
        val rhombY = cy + ringR + 2.dp.toPx()

        val rhombus = Path().apply {
            moveTo(rhombX + rhombSlant, rhombY)
            lineTo(rhombX + rhombSlant + rhombW, rhombY)
            lineTo(rhombX + rhombW, rhombY + rhombH)
            lineTo(rhombX, rhombY + rhombH)
            close()
        }
        drawPath(
            path = rhombus,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF3366), Color(0xFFFF0044), Color(0xFFB91C1C)),
                start = Offset(rhombX, rhombY),
                end = Offset(rhombX + rhombW, rhombY + rhombH)
            )
        )
        drawPath(path = rhombus, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))

        // Crisp Geometric R & S vector lettering
        val rsX = rhombX + rhombW + 9.dp.toPx()
        val rPath = Path().apply {
            moveTo(rsX, rhombY + rhombH)
            lineTo(rsX, rhombY)
            lineTo(rsX + 7.dp.toPx(), rhombY)
            lineTo(rsX + 8.dp.toPx(), rhombY + rhombH * 0.45f)
            lineTo(rsX, rhombY + rhombH * 0.50f)
            lineTo(rsX + 8.dp.toPx(), rhombY + rhombH)
        }
        drawPath(rPath, color = Color.White, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        val sX = rsX + 12.dp.toPx()
        val sPath = Path().apply {
            moveTo(sX + 8.dp.toPx(), rhombY)
            lineTo(sX, rhombY)
            lineTo(sX, rhombY + rhombH * 0.5f)
            lineTo(sX + 8.dp.toPx(), rhombY + rhombH * 0.5f)
            lineTo(sX + 8.dp.toPx(), rhombY + rhombH)
            lineTo(sX, rhombY + rhombH)
        }
        drawPath(sPath, color = Color.White, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * Centered badge displaying the car edition's official racing moniker & active cockpit skin.
 */
@Composable
private fun CarEditionBadge(
    edition: CarEdition,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    beatPulse: Float,
    skinLabel: String
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = Color(0xFF0C0E14),
        border = BorderStroke(
            0.85.dp,
            Brush.horizontalGradient(
                listOf(
                    primaryColor.copy(alpha = 0.85f * beatPulse.coerceAtMost(1f)),
                    secondaryColor.copy(alpha = 0.90f),
                    accentColor.copy(alpha = 0.85f * beatPulse.coerceAtMost(1f))
                )
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Canvas(modifier = Modifier.size(width = 20.dp, height = 11.dp)) {
                val slant = 3.5.dp.toPx()
                val stripeW = 3.6.dp.toPx()
                val gap = 1.6.dp.toPx()
                val colors = listOf(primaryColor, secondaryColor, accentColor)
                colors.forEachIndexed { idx, col ->
                    val x0 = idx * (stripeW + gap)
                    val p = Path().apply {
                        moveTo(x0 + slant, 0f)
                        lineTo(x0 + slant + stripeW, 0f)
                        lineTo(x0 + stripeW, size.height)
                        lineTo(x0, size.height)
                        close()
                    }
                    drawPath(p, color = col)
                }
            }

            Text(
                text = "${edition.badgeLabel} • $skinLabel",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp
                ),
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
