package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.model.MusicTrack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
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
        primaryColor = Color(0xFF00F7FF), // Electric Cyan
        secondaryColor = Color(0xFF1C69D4), // Bavarian Blue
        accentColor = Color(0xFFFF003C), // M Laser Red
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
        primaryColor = Color(0xFF00FFE0), // Petronas Teal
        secondaryColor = Color(0xFFF8FAFC), // Chrome Silver
        accentColor = Color(0xFFFF0040), // AMG Crimson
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
        primaryColor = Color(0xFFFFD700), // Stuttgart Gold
        secondaryColor = Color(0xFFFF1133), // Guards Red
        accentColor = Color(0xFFFFEA00), // Speed Yellow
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
        primaryColor = Color(0xFFFF1800), // Rosso Corsa Red
        secondaryColor = Color(0xFFFFEB3B), // Modena Yellow
        accentColor = Color(0xFF00E676), // Italian Tricolore Green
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
        primaryColor = Color(0xFFFFD600), // Giallo Auge Gold
        secondaryColor = Color(0xFFFF3D00), // Arancio Orange
        accentColor = Color(0xFF00E676), // Verde Mantis Green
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
        primaryColor = Color(0xFFFF0044), // Misano Hyper Red
        secondaryColor = Color(0xFFFFFFFF), // Nardo White
        accentColor = Color(0xFF00F5FF), // Quantum Cyan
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
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true) }
                ?: BMW_M
        }
    }
}

/**
 * Backward compatibility alias for legacy imports
 */
typealias BmwRgbEditionStyle = CarEdition

private fun Context.findHostActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Full-screen OLED pitch-black Always-On Ambient Music Edge Light Show:
 * - 4-CORNER STATIONARY NEON RGB LASER LIGHTS (Fixed on the 4 corners, no spinning/revolving)
 * - Ultra-vibrant, saturated "rang-biranga" high-intensity neon laser colors
 * - 100% Pure OLED True Black (#000000) empty space for maximum battery saving
 * - Ultra-attractive, 3D beveled, hyper-luxurious car emblems (BMW ///M, Mercedes-AMG, Porsche GT, Ferrari, Lamborghini, Audi RS)
 * - Anti-burn-in OLED pixel drift, live digital clock, beat-synced live equalizer
 */
@Composable
fun BmwRgbAmbientOverlay(
    track: MusicTrack?,
    isPlaying: Boolean,
    style: CarEdition = CarEdition.BMW_M,
    autoIdleEnabled: Boolean = false,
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

    var showHudControls by remember { mutableStateOf(true) }
    var ultraDimMode by remember { mutableStateOf(false) }
    var clockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            clockMillis = System.currentTimeMillis()
        }
    }

    // Auto-hide HUD controls after 3.5s for clean, stealthy pure-black OLED look
    LaunchedEffect(showHudControls) {
        if (showHudControls) {
            delay(3_500L)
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
            screenBrightness = if (ultraDimMode) 0.08f else 0.55f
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

    val bpmMs = remember(track?.bpm) {
        val bpm = (track?.bpm ?: 118).coerceIn(70, 175)
        ((60_000f / bpm) * 1.35f).roundToInt().coerceIn(450, 1_100)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "car_rgb_edge_transition")
    // Breathing shimmer phase on corners (WITHOUT spinning/revolving!)
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_200, easing = LinearEasing),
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

    val effectivePulse = if (isPlaying) beatPulse else 0.42f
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
            .background(Color.Black) // 100% Pure OLED True Black for maximum battery savings
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showHudControls = !showHudControls
            }
            .testTag("bmw_rgb_ambient_overlay")
    ) {
        // Stationary 4-Corner Vibrant Neon RGB Laser Show (NO SPINNING, stays on the 4 corners!)
        CarFourCornersRgbLaserCanvas(
            shimmerPhase = shimmerPhase,
            beatPulse = effectivePulse,
            edition = selectedEdition,
            modifier = Modifier.fillMaxSize()
        )

        // Centered Content (Anti-Burn-In OLED Drift Protected)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .offset { IntOffset(driftX, driftY) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Digital Minimal Clock
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Thin,
                        fontSize = 54.sp,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White.copy(alpha = if (ultraDimMode) 0.68f else 0.94f)
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.2.sp
                    ),
                    color = selectedEdition.primaryColor.copy(alpha = 0.90f)
                )
            }

            // Centerpiece: Ultra-Attractive 3D Luxury Car Emblem + Edition Badge + Minimal Track Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CarEmblemDisplay(
                    edition = selectedEdition,
                    size = 108.dp,
                    beatPulse = effectivePulse,
                    shimmerPhase = shimmerPhase
                )

                CarEditionBadge(
                    edition = selectedEdition,
                    beatPulse = effectivePulse
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Active Music Track Card (Ultra-minimal OLED design, zero battery waste)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xB3000000), // Near-pitch black for battery savings
                    border = BorderStroke(
                        0.75.dp,
                        Brush.horizontalGradient(
                            listOf(
                                selectedEdition.primaryColor.copy(alpha = 0.8f),
                                selectedEdition.secondaryColor.copy(alpha = 0.6f),
                                selectedEdition.accentColor.copy(alpha = 0.8f)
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
                                .background(Color(0xFF0F1219)),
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
                                    tint = selectedEdition.primaryColor,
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
                                text = track?.let { "${it.artist} • ${it.bpm} BPM" } ?: "${selectedEdition.subtitle} • Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA0AEC0),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Mini Live Beat Equalizer Bars matching car palette
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(20.dp)
                        ) {
                            val colors = selectedEdition.edgeColors.take(4)
                            colors.forEachIndexed { idx, col ->
                                val barRatio = if (isPlaying) {
                                    0.28f + 0.72f * kotlin.math.abs(
                                        sin((shimmerPhase * 2f * PI + idx * 1.2f).toDouble()).toFloat()
                                    ) * effectivePulse
                                } else {
                                    0.20f
                                }
                                Box(
                                    modifier = Modifier
                                        .width(3.2.dp)
                                        .height((20f * barRatio).dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(col)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Section: Interactive Customization & Controls HUD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !showHudControls,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(250))
                ) {
                    Text(
                        text = "Tap screen to customize car & controls • Back to exit",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = Color.White.copy(alpha = 0.28f),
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Horizontal Car Edition Customization Selector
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

                        // Playback, OLED Dim, and Close Controls Strip
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0xE60A0D14),
                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.16f)),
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
                                        tint = if (ultraDimMode) selectedEdition.primaryColor else Color.White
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
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) "Pause" else "Play",
                                            tint = Color.Black,
                                            modifier = Modifier.size(24.dp)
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
                                    Icon(Icons.Rounded.Close, contentDescription = "Exit Ambient Show", tint = selectedEdition.accentColor)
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
 * 4-Corner Stationary RGB Neon Laser System:
 * - Anchored firmly on the four corners of the screen (NO rotating/spinning!)
 * - High-intensity saturated "rang-biranga" multi-color neon gradients on each corner
 * - Razor-thin 1.8dp laser core line with vibrant neon aura
 * - Subtle perimeter grounding hairline connecting edge-to-edge
 * - 100% OLED true black (#000000) middle ground for zero battery waste
 */
@Composable
private fun CarFourCornersRgbLaserCanvas(
    shimmerPhase: Float,
    beatPulse: Float,
    edition: CarEdition,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val cornerR = 36.dp.toPx().coerceIn(24f, 48.dp.toPx())
        val armX = minOf(w * 0.32f, 135.dp.toPx())
        val armY = minOf(h * 0.22f, 185.dp.toPx())

        val laserCoreW = 1.8.dp.toPx()
        val shimmerW = 3.6.dp.toPx()
        val auraW = 7.dp.toPx()

        // 1. Subtle, elegant continuous hairline framing full display perimeter
        drawRoundRect(
            color = Color(0x2B475569),
            topLeft = Offset(1.5f, 1.5f),
            size = Size(w - 3f, h - 3f),
            cornerRadius = CornerRadius(cornerR, cornerR),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Subtle shimmering wave offset (breathing in-place, NOT spinning!)
        val pulseMod = 0.85f + 0.15f * sin(shimmerPhase * 2f * PI.toFloat())

        // 2. Corner 1: TOP-LEFT CORNER BRACKET
        val tlPath = Path().apply {
            moveTo(armX, laserCoreW / 2f)
            lineTo(cornerR, laserCoreW / 2f)
            quadraticTo(laserCoreW / 2f, laserCoreW / 2f, laserCoreW / 2f, cornerR)
            lineTo(laserCoreW / 2f, armY)
        }
        val tlBrush = Brush.linearGradient(
            colors = edition.cornerTopLeft,
            start = Offset(armX, 0f),
            end = Offset(0f, armY)
        )
        // Soft aura
        drawPath(tlPath, brush = tlBrush, alpha = 0.20f * beatPulse, style = Stroke(width = auraW, cap = StrokeCap.Round))
        // Neon shimmer
        drawPath(tlPath, brush = tlBrush, alpha = 0.45f * beatPulse * pulseMod, style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        // Razor laser core
        drawPath(tlPath, brush = tlBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // 3. Corner 2: TOP-RIGHT CORNER BRACKET
        val trPath = Path().apply {
            moveTo(w - armX, laserCoreW / 2f)
            lineTo(w - cornerR, laserCoreW / 2f)
            quadraticTo(w - laserCoreW / 2f, laserCoreW / 2f, w - laserCoreW / 2f, cornerR)
            lineTo(w - laserCoreW / 2f, armY)
        }
        val trBrush = Brush.linearGradient(
            colors = edition.cornerTopRight,
            start = Offset(w - armX, 0f),
            end = Offset(w, armY)
        )
        drawPath(trPath, brush = trBrush, alpha = 0.20f * beatPulse, style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(trPath, brush = trBrush, alpha = 0.45f * beatPulse * pulseMod, style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(trPath, brush = trBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // 4. Corner 3: BOTTOM-LEFT CORNER BRACKET
        val blPath = Path().apply {
            moveTo(armX, h - laserCoreW / 2f)
            lineTo(cornerR, h - laserCoreW / 2f)
            quadraticTo(laserCoreW / 2f, h - laserCoreW / 2f, laserCoreW / 2f, h - cornerR)
            lineTo(laserCoreW / 2f, h - armY)
        }
        val blBrush = Brush.linearGradient(
            colors = edition.cornerBottomLeft,
            start = Offset(armX, h),
            end = Offset(0f, h - armY)
        )
        drawPath(blPath, brush = blBrush, alpha = 0.20f * beatPulse, style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(blPath, brush = blBrush, alpha = 0.45f * beatPulse * pulseMod, style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(blPath, brush = blBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // 5. Corner 4: BOTTOM-RIGHT CORNER BRACKET
        val brPath = Path().apply {
            moveTo(w - armX, h - laserCoreW / 2f)
            lineTo(w - cornerR, h - laserCoreW / 2f)
            quadraticTo(w - laserCoreW / 2f, h - laserCoreW / 2f, w - laserCoreW / 2f, h - cornerR)
            lineTo(w - laserCoreW / 2f, h - armY)
        }
        val brBrush = Brush.linearGradient(
            colors = edition.cornerBottomRight,
            start = Offset(w - armX, h),
            end = Offset(w, h - armY)
        )
        drawPath(brPath, brush = brBrush, alpha = 0.20f * beatPulse, style = Stroke(width = auraW, cap = StrokeCap.Round))
        drawPath(brPath, brush = brBrush, alpha = 0.45f * beatPulse * pulseMod, style = Stroke(width = shimmerW, cap = StrokeCap.Round))
        drawPath(brPath, brush = brBrush, alpha = 0.98f, style = Stroke(width = laserCoreW, cap = StrokeCap.Round))

        // Luminous laser node sparks on each of the 4 corner bend apexes
        val sparkR = 2.4.dp.toPx() * (0.8f + 0.35f * beatPulse)
        drawCircle(color = edition.cornerTopLeft.first(), radius = sparkR, center = Offset(cornerR * 0.7f, cornerR * 0.7f), alpha = 0.85f * beatPulse)
        drawCircle(color = edition.cornerTopRight.first(), radius = sparkR, center = Offset(w - cornerR * 0.7f, cornerR * 0.7f), alpha = 0.85f * beatPulse)
        drawCircle(color = edition.cornerBottomLeft.first(), radius = sparkR, center = Offset(cornerR * 0.7f, h - cornerR * 0.7f), alpha = 0.85f * beatPulse)
        drawCircle(color = edition.cornerBottomRight.first(), radius = sparkR, center = Offset(w - cornerR * 0.7f, h - cornerR * 0.7f), alpha = 0.85f * beatPulse)
    }
}

/**
 * Ultra-attractive, 3D metallic luxury supercar emblems.
 */
@Composable
private fun CarEmblemDisplay(
    edition: CarEdition,
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float
) {
    Box(
        modifier = Modifier.size(size + 24.dp),
        contentAlignment = Alignment.Center
    ) {
        when (edition) {
            CarEdition.BMW_M -> BmwEmblemCanvas(size, beatPulse, shimmerPhase)
            CarEdition.MERCEDES_AMG -> MercedesAmgEmblemCanvas(size, beatPulse, shimmerPhase)
            CarEdition.PORSCHE_GT -> PorscheGtEmblemCanvas(size, beatPulse, shimmerPhase)
            CarEdition.FERRARI_SCUDERIA -> FerrariScuderiaEmblemCanvas(size, beatPulse, shimmerPhase)
            CarEdition.LAMBORGHINI_SQUADRA -> LamborghiniEmblemCanvas(size, beatPulse, shimmerPhase)
            CarEdition.AUDI_RS -> AudiRsEmblemCanvas(size, beatPulse, shimmerPhase)
        }
    }
}

/**
 * 1. BMW ///M Roundel: 3D beveled chrome bezel, glossy black enamel, rich Bavarian Blue quadrants, glass sheen.
 */
@Composable
private fun BmwEmblemCanvas(size: Dp, beatPulse: Float, shimmerPhase: Float) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val radius = size.toPx() / 2f

            // Outer Laser Halo Ring (pulsing subtly with bass)
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFFFF003C), Color(0xFF00F7FF)),
                    center = Offset(cx, cy)
                ),
                radius = radius * 1.07f,
                center = Offset(cx, cy),
                alpha = 0.75f * beatPulse,
                style = Stroke(width = 2.2.dp.toPx())
            )

            // Heavy 3D Extruded Chrome Outer Bezel (Multi-stop gradient for realistic mirror reflection)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF475569)),
                    start = Offset(cx - radius, cy - radius),
                    end = Offset(cx + radius, cy + radius)
                ),
                radius = radius,
                center = Offset(cx, cy)
            )

            // Inner Shadow Step
            drawCircle(color = Color(0xFF1E293B), radius = radius * 0.94f, center = Offset(cx, cy))

            // Glossy Black Enamel Ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF181C26), Color(0xFF07090D)),
                    center = Offset(cx, cy),
                    radius = radius * 0.90f
                ),
                radius = radius * 0.90f,
                center = Offset(cx, cy)
            )

            // Inner Polished Silver Ring separating Enamel & Quadrants
            val innerRadius = radius * 0.62f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFFFFFFFF)),
                    start = Offset(cx - innerRadius, cy - innerRadius),
                    end = Offset(cx + innerRadius, cy + innerRadius)
                ),
                radius = innerRadius + 2.5f,
                center = Offset(cx, cy)
            )

            // 4 Bavarian Propeller Quadrants (High saturation Bavarian Blue & Pearl White)
            val qTopLeft = Offset(cx - innerRadius, cy - innerRadius)
            val qSize = Size(innerRadius * 2f, innerRadius * 2f)
            val bavarianBlue = Color(0xFF0066B1)
            val pearlWhite = Color(0xFFF8FAFC)

            // Quadrant 1 (Top-Right): Pearl White
            drawArc(color = pearlWhite, startAngle = 270f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            // Quadrant 2 (Bottom-Right): Bavarian Blue
            drawArc(color = bavarianBlue, startAngle = 0f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            // Quadrant 3 (Bottom-Left): Pearl White
            drawArc(color = pearlWhite, startAngle = 90f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            // Quadrant 4 (Top-Left): Bavarian Blue
            drawArc(color = bavarianBlue, startAngle = 180f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)

            // 3D Metallic Crosshairs
            drawLine(color = Color(0xFFDCE3EE), start = Offset(cx - innerRadius, cy), end = Offset(cx + innerRadius, cy), strokeWidth = 1.8.dp.toPx())
            drawLine(color = Color(0xFFDCE3EE), start = Offset(cx, cy - innerRadius), end = Offset(cx, cy + innerRadius), strokeWidth = 1.8.dp.toPx())

            // Center Chrome Dome Rivet
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFF64748B)), center = Offset(cx, cy), radius = 3.5.dp.toPx()),
                radius = 3.5.dp.toPx(),
                center = Offset(cx, cy)
            )

            // Curved Specular Glass Glare across upper half
            val sheenPath = Path().apply {
                moveTo(cx - innerRadius * 0.95f, cy)
                cubicTo(cx - innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.95f, cy)
                cubicTo(cx + innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.95f, cy)
                close()
            }
            drawPath(sheenPath, color = Color.White.copy(alpha = 0.24f))
        }

        // Crisp, curved B M W Lettering on top rim with subtle drop shadow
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
 * 2. Mercedes-AMG: 3D Faceted Chrome Star with mirror & shadow facets, inner Affalterbach engraved ring.
 */
@Composable
private fun MercedesAmgEmblemCanvas(size: Dp, beatPulse: Float, shimmerPhase: Float) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = size.toPx() / 2f

        // Outer Petronas Teal Pulse Ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFF00FFE0), Color(0xFFFFFFFF), Color(0xFFFF0040), Color(0xFF00FFE0)),
                center = Offset(cx, cy)
            ),
            radius = radius * 1.07f,
            center = Offset(cx, cy),
            alpha = 0.75f * beatPulse,
            style = Stroke(width = 2.2.dp.toPx())
        )

        // Heavy 3D Extruded Chrome Outer Ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                start = Offset(cx - radius, cy - radius),
                end = Offset(cx + radius, cy + radius)
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        // Dark Gunmetal Inner Disc with Laurel Wreath Laurel Knurl
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF070A0F)),
                center = Offset(cx, cy),
                radius = radius * 0.90f
            ),
            radius = radius * 0.90f,
            center = Offset(cx, cy)
        )
        // Silver Laurel Ring Accent
        drawCircle(
            color = Color(0xFF94A3B8),
            radius = radius * 0.87f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // The Iconic 3-Pointed Star with 3D Faceted Blades (270° Top, 30° Bottom-Right, 150° Bottom-Left)
        val starRadius = radius * 0.85f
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

            // Side A: Brilliant Mirror Chrome Highlight Facet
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

            // Side B: Deep Metallic Shadow Facet (Creates striking realistic 3D volume!)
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

            // Center Sharp Bevel Ridge Highlight
            drawLine(
                color = Color.White.copy(alpha = 0.95f),
                start = Offset(cx, cy),
                end = Offset(tipX, tipY),
                strokeWidth = 1.4.dp.toPx()
            )
        }

        // Center Chrome Hub Dome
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
 * 3. Porsche GT: Authentic Stuttgart Heraldic Gold Crest with Württemberg antlers, red/black bands & rearing stallion.
 */
@Composable
private fun PorscheGtEmblemCanvas(size: Dp, beatPulse: Float, shimmerPhase: Float) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val w = size.toPx() * 0.84f
            val h = size.toPx() * 1.08f

            // Outer Stuttgart Gold Halo Ring
            drawCircle(
                color = Color(0xFFFFD700),
                radius = (h / 2f) * 1.07f,
                center = Offset(cx, cy),
                alpha = 0.65f * beatPulse,
                style = Stroke(width = 2.2.dp.toPx())
            )

            // Porsche Shield Contour (Arched crown, indented waist, pointed apex)
            val shieldPath = Path().apply {
                moveTo(cx - w / 2f, cy - h / 2f)
                lineTo(cx + w / 2f, cy - h / 2f)
                cubicTo(cx + w / 2f, cy - h / 4f, cx + w * 0.44f, cy + h * 0.16f, cx, cy + h / 2f)
                cubicTo(cx - w * 0.44f, cy + h * 0.16f, cx - w / 2f, cy - h / 4f, cx - w / 2f, cy - h / 2f)
                close()
            }

            // Rich Metallic Gold Shield Surface with light reflection
            drawPath(
                path = shieldPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFEA00), Color(0xFFFFD700), Color(0xFFC59B27), Color(0xFFFFE066)),
                    start = Offset(cx - w / 2f, cy - h / 2f),
                    end = Offset(cx + w / 2f, cy + h / 2f)
                )
            )
            // Heavy 3D Black & Gold Rim
            drawPath(path = shieldPath, color = Color(0xFF0F1117), style = Stroke(width = 2.8.dp.toPx()))
            drawPath(path = shieldPath, color = Color(0xFFFFE066), style = Stroke(width = 1.2.dp.toPx()))

            val headerH = h * 0.19f

            // Red & Black Heraldic Stripes (Top-Right & Bottom-Left)
            val stripeW = (w * 0.38f)
            val stripeH = (h * 0.29f)
            val red = Color(0xFFD5001C)
            val black = Color(0xFF11141A)

            // Top-Right heraldic bars
            val trY = cy - h / 2f + headerH + 2f
            drawRect(color = red, topLeft = Offset(cx + 3f, trY), size = Size(stripeW, stripeH / 3f))
            drawRect(color = black, topLeft = Offset(cx + 3f, trY + stripeH / 3f), size = Size(stripeW, stripeH / 3f))
            drawRect(color = red, topLeft = Offset(cx + 3f, trY + 2 * stripeH / 3f), size = Size(stripeW, stripeH / 3f))

            // Bottom-Left heraldic bars
            val blY = cy + 4f
            drawRect(color = red, topLeft = Offset(cx - stripeW - 3f, blY), size = Size(stripeW, stripeH / 3f))
            drawRect(color = black, topLeft = Offset(cx - stripeW - 3f, blY + stripeH / 3f), size = Size(stripeW, stripeH / 3f))
            drawRect(color = red, topLeft = Offset(cx - stripeW - 3f, blY + 2 * stripeH / 3f), size = Size(stripeW, stripeH / 3f))

            // Württemberg Antlers (Stylized black tines on Top-Left & Bottom-Right gold fields)
            for (i in 0 until 3) {
                val y1 = trY + i * 7.dp.toPx() + 3f
                drawLine(color = Color(0xFF11141A), start = Offset(cx - stripeW - 2f, y1), end = Offset(cx - 5f, y1), strokeWidth = 1.8.dp.toPx())
                val y2 = blY + i * 7.dp.toPx() + 3f
                drawLine(color = Color(0xFF11141A), start = Offset(cx + 5f, y2), end = Offset(cx + stripeW + 2f, y2), strokeWidth = 1.8.dp.toPx())
            }

            // Center Inescutcheon (Stuttgart Rearing Horse Shield)
            val horseW = w * 0.38f
            val horseH = h * 0.42f
            val horseShield = Path().apply {
                moveTo(cx - horseW / 2f, cy - horseH / 2f)
                lineTo(cx + horseW / 2f, cy - horseH / 2f)
                cubicTo(cx + horseW / 2f, cy, cx + horseW * 0.3f, cy + horseH * 0.36f, cx, cy + horseH / 2f)
                cubicTo(cx - horseW * 0.3f, cy + horseH * 0.36f, cx - horseW / 2f, cy, cx - horseW / 2f, cy - horseH / 2f)
                close()
            }
            drawPath(horseShield, color = Color(0xFFFFE066))
            drawPath(horseShield, color = Color(0xFF11141A), style = Stroke(width = 1.6.dp.toPx()))

            // Rearing Black Horse Silhouette (Crisp, defined stallion contours)
            drawCircle(color = Color(0xFF11141A), radius = horseW * 0.13f, center = Offset(cx + 1f, cy - horseH * 0.28f))
            drawLine(color = Color(0xFF11141A), start = Offset(cx + 1f, cy - horseH * 0.22f), end = Offset(cx - 3f, cy + horseH * 0.18f), strokeWidth = 3.dp.toPx())
            // Forelegs raised
            drawLine(color = Color(0xFF11141A), start = Offset(cx, cy - horseH * 0.12f), end = Offset(cx + horseW * 0.26f, cy - horseH * 0.20f), strokeWidth = 2.dp.toPx())
            drawLine(color = Color(0xFF11141A), start = Offset(cx, cy - horseH * 0.05f), end = Offset(cx + horseW * 0.20f, cy + horseH * 0.02f), strokeWidth = 2.dp.toPx())
            // Powerful hind legs
            drawLine(color = Color(0xFF11141A), start = Offset(cx - 3f, cy + horseH * 0.18f), end = Offset(cx - 5f, cy + horseH * 0.40f), strokeWidth = 2.6.dp.toPx())
        }

        // "PORSCHE" text seated along top header with embossed gold lettering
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
 * 4. Ferrari: Modena Yellow Shield, Italian Tricolore banner, Cavallino Rampante (Prancing Horse).
 */
@Composable
private fun FerrariScuderiaEmblemCanvas(size: Dp, beatPulse: Float, shimmerPhase: Float) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val w = size.toPx() * 0.82f
        val h = size.toPx() * 1.06f

        // Outer Rosso Corsa Pulse Halo
        drawCircle(
            color = Color(0xFFFF1800),
            radius = (h / 2f) * 1.07f,
            center = Offset(cx, cy),
            alpha = 0.70f * beatPulse,
            style = Stroke(width = 2.2.dp.toPx())
        )

        // Modena Shield Contour
        val shield = Path().apply {
            moveTo(cx - w / 2f, cy - h / 2f)
            lineTo(cx + w / 2f, cy - h / 2f)
            cubicTo(cx + w / 2f, cy - h * 0.2f, cx + w * 0.42f, cy + h * 0.22f, cx, cy + h / 2f)
            cubicTo(cx - w * 0.42f, cy + h * 0.22f, cx - w / 2f, cy - h * 0.2f, cx - w / 2f, cy - h / 2f)
            close()
        }

        // Brilliant Giallo Modena Yellow with radial highlight
        drawPath(
            path = shield,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF952), Color(0xFFFFEB3B), Color(0xFFFFD600)),
                center = Offset(cx, cy - h * 0.15f),
                radius = h * 0.65f
            )
        )
        // High-Gloss Black & Chrome Border
        drawPath(shield, color = Color(0xFF0A0C10), style = Stroke(width = 2.6.dp.toPx()))
        drawPath(shield, color = Color(0xFFFFFFFF).copy(alpha = 0.4f), style = Stroke(width = 1.dp.toPx()))

        // Italian Tricolore Ribbon at Top
        val flagH = h * 0.13f
        val thirdW = w / 3f
        drawRect(color = Color(0xFF009246), topLeft = Offset(cx - w / 2f, cy - h / 2f), size = Size(thirdW, flagH))
        drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(cx - w / 2f + thirdW, cy - h / 2f), size = Size(thirdW, flagH))
        drawRect(color = Color(0xFFCE2B37), topLeft = Offset(cx - w / 2f + 2 * thirdW, cy - h / 2f), size = Size(thirdW, flagH))

        // Cavallino Rampante (Majestic Prancing Horse)
        val horseH = h * 0.52f
        val horseTop = cy - horseH * 0.42f
        val horseColor = Color(0xFF0A0C10)

        // Sculpted head & alert ears
        drawCircle(color = horseColor, radius = horseH * 0.09f, center = Offset(cx + 3f, horseTop + horseH * 0.10f))
        // Muscular rearing torso
        drawLine(color = horseColor, start = Offset(cx + 3f, horseTop + horseH * 0.12f), end = Offset(cx - 3f, horseTop + horseH * 0.60f), strokeWidth = 3.6.dp.toPx())
        // Front raised hooves in mid-air
        drawLine(color = horseColor, start = Offset(cx + 1f, horseTop + horseH * 0.28f), end = Offset(cx + horseH * 0.26f, horseTop + horseH * 0.15f), strokeWidth = 2.2.dp.toPx())
        drawLine(color = horseColor, start = Offset(cx + 1f, horseTop + horseH * 0.36f), end = Offset(cx + horseH * 0.20f, horseTop + horseH * 0.32f), strokeWidth = 2.2.dp.toPx())
        // Hind rearing legs
        drawLine(color = horseColor, start = Offset(cx - 3f, horseTop + horseH * 0.60f), end = Offset(cx - 5f, horseTop + horseH * 0.94f), strokeWidth = 3.2.dp.toPx())
        // Elegant arched tail over back
        val tailPath = Path().apply {
            moveTo(cx - 4f, horseTop + horseH * 0.55f)
            cubicTo(cx - horseH * 0.26f, horseTop + horseH * 0.35f, cx - horseH * 0.16f, horseTop + horseH * 0.12f, cx - 2f, horseTop + horseH * 0.20f)
        }
        drawPath(tailPath, color = horseColor, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))

        // "S" and "F" classic typography beside hooves
        val fontW = 1.6.dp.toPx()
        // "S" representation
        val sX = cx - w * 0.28f
        val sfY = cy + h * 0.30f
        drawLine(color = horseColor, start = Offset(sX, sfY), end = Offset(sX + 6.dp.toPx(), sfY), strokeWidth = fontW)
        drawLine(color = horseColor, start = Offset(sX, sfY + 6.dp.toPx()), end = Offset(sX + 6.dp.toPx(), sfY + 6.dp.toPx()), strokeWidth = fontW)
        // "F" representation
        val fX = cx + w * 0.24f
        drawLine(color = horseColor, start = Offset(fX, sfY), end = Offset(fX, sfY + 7.dp.toPx()), strokeWidth = fontW)
        drawLine(color = horseColor, start = Offset(fX, sfY), end = Offset(fX + 6.dp.toPx(), sfY), strokeWidth = fontW)
    }
}

/**
 * 5. Lamborghini: Stealth faceted black shield, 3D gold rim, and charging golden bull (Toro Scatenato).
 */
@Composable
private fun LamborghiniEmblemCanvas(size: Dp, beatPulse: Float, shimmerPhase: Float) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val w = size.toPx() * 0.86f
            val h = size.toPx() * 1.08f

            // Outer Giallo Auge Pulse Ring
            drawCircle(
                color = Color(0xFFFFD600),
                radius = (h / 2f) * 1.07f,
                center = Offset(cx, cy),
                alpha = 0.70f * beatPulse,
                style = Stroke(width = 2.2.dp.toPx())
            )

            // Sharp Angular Stealth Shield
            val shield = Path().apply {
                moveTo(cx - w / 2f, cy - h / 2f)
                lineTo(cx + w / 2f, cy - h / 2f)
                lineTo(cx + w * 0.44f, cy + h * 0.18f)
                lineTo(cx, cy + h / 2f)
                lineTo(cx - w * 0.44f, cy + h * 0.18f)
                close()
            }

            // High-Gloss Obsidian Shield Field with Carbon Weave Shimmer
            drawPath(
                path = shield,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1E222D), Color(0xFF090A0E)),
                    center = Offset(cx, cy),
                    radius = h * 0.6f
                )
            )

            // Heavy 3D Faceted Gold Border
            drawPath(
                path = shield,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF176), Color(0xFFFFD600), Color(0xFFFFB300), Color(0xFFFF8F00)),
                    start = Offset(cx - w / 2f, cy - h / 2f),
                    end = Offset(cx + w / 2f, cy + h / 2f)
                ),
                style = Stroke(width = 2.8.dp.toPx())
            )

            // Golden Charging Bull (Toro Scatenato) Silhouette
            val bullColor = Color(0xFFFFD600)
            val bullCx = cx - 2f
            val bullCy = cy + 4f

            // Muscular torso
            val body = Path().apply {
                moveTo(bullCx - w * 0.28f, bullCy - 4f)
                cubicTo(bullCx - w * 0.15f, bullCy - 14f, bullCx + w * 0.15f, bullCy - 8f, bullCx + w * 0.26f, bullCy)
                lineTo(bullCx + w * 0.20f, bullCy + 10f)
                lineTo(bullCx - w * 0.22f, bullCy + 8f)
                close()
            }
            drawPath(body, color = bullColor)

            // Lowered head & forward charging horns
            drawCircle(color = bullColor, radius = 5.5.dp.toPx(), center = Offset(bullCx - w * 0.28f, bullCy))
            drawLine(color = Color(0xFFFFF9C4), start = Offset(bullCx - w * 0.28f, bullCy - 4f), end = Offset(bullCx - w * 0.40f, bullCy - 12f), strokeWidth = 2.2.dp.toPx())
            drawLine(color = Color(0xFFFFF9C4), start = Offset(bullCx - w * 0.26f, bullCy - 2f), end = Offset(bullCx - w * 0.36f, bullCy + 6f), strokeWidth = 2.dp.toPx())

            // Powerful legs & whip tail
            drawLine(color = bullColor, start = Offset(bullCx - w * 0.20f, bullCy + 8f), end = Offset(bullCx - w * 0.26f, bullCy + 19f), strokeWidth = 2.6.dp.toPx())
            drawLine(color = bullColor, start = Offset(bullCx + w * 0.18f, bullCy + 8f), end = Offset(bullCx + w * 0.22f, bullCy + 19f), strokeWidth = 2.6.dp.toPx())
            val tail = Path().apply {
                moveTo(bullCx + w * 0.26f, bullCy)
                cubicTo(bullCx + w * 0.34f, bullCy - 14f, bullCx + w * 0.20f, bullCy - 18f, bullCx + w * 0.24f, bullCy - 20f)
            }
            drawPath(tail, color = bullColor, style = Stroke(width = 2.dp.toPx()))
        }

        // Golden LAMBORGHINI lettering on top banner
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
 * 6. Audi RS: 4 Intertwined 3D Chrome Rings with specular breaks, Audi Sport red slanted rhombus.
 */
@Composable
private fun AudiRsEmblemCanvas(size: Dp, beatPulse: Float, shimmerPhase: Float) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = size.toPx() / 2f

        // Outer Misano Red & Quantum Cyan Pulse Ring
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFFFF0044), Color(0xFFFFFFFF), Color(0xFF00F5FF), Color(0xFFFF0044)),
                center = Offset(cx, cy)
            ),
            radius = radius * 1.07f,
            center = Offset(cx, cy),
            alpha = 0.75f * beatPulse,
            style = Stroke(width = 2.2.dp.toPx())
        )

        // 4 Interlocking Polished 3D Chrome Rings
        val ringR = radius * 0.34f
        val ringSpacing = ringR * 1.34f
        val ringStartX = cx - (1.5f * ringSpacing)
        val ringY = cy - 8f
        val strokeW = 2.8.dp.toPx()

        for (i in 0 until 4) {
            val ringX = ringStartX + (i * ringSpacing)
            // Outer Chrome Gradient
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
            // Top-Left Specular Glint Highlight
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

        // Tilted Red RS Rhombus (Audi Sport Parallelogram)
        val rhombW = 18.dp.toPx()
        val rhombH = 11.dp.toPx()
        val rhombSlant = 6.dp.toPx()
        val rhombX = cx - rhombW - 14.dp.toPx()
        val rhombY = cy + ringR + 5f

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
                colors = listOf(Color(0xFFFF3366), Color(0xFFFF0044), Color(0xFFCC0033)),
                start = Offset(rhombX, rhombY),
                end = Offset(rhombX + rhombW, rhombY + rhombH)
            )
        )
        drawPath(path = rhombus, color = Color.White.copy(alpha = 0.5f), style = Stroke(width = 1.dp.toPx()))

        // Silver RS lettering lines next to rhombus
        val rsX = rhombX + rhombW + 9.dp.toPx()
        // "R" letter lines
        drawLine(color = Color.White, start = Offset(rsX, rhombY), end = Offset(rsX, rhombY + rhombH), strokeWidth = 2.4.dp.toPx())
        drawLine(color = Color.White, start = Offset(rsX, rhombY), end = Offset(rsX + 8.dp.toPx(), rhombY + rhombH * 0.45f), strokeWidth = 2.dp.toPx())
        drawLine(color = Color.White, start = Offset(rsX, rhombY + rhombH * 0.5f), end = Offset(rsX + 8.dp.toPx(), rhombY + rhombH), strokeWidth = 2.dp.toPx())
        // "S" letter lines
        val sX = rsX + 13.dp.toPx()
        drawLine(color = Color.White, start = Offset(sX + 7.dp.toPx(), rhombY), end = Offset(sX, rhombY + rhombH * 0.5f), strokeWidth = 2.2.dp.toPx())
        drawLine(color = Color.White, start = Offset(sX, rhombY + rhombH * 0.5f), end = Offset(sX + 7.dp.toPx(), rhombY + rhombH), strokeWidth = 2.2.dp.toPx())
    }
}

/**
 * Centered badge displaying the car edition's official racing moniker.
 */
@Composable
private fun CarEditionBadge(edition: CarEdition, beatPulse: Float) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = Color(0xFF0C0E14),
        border = BorderStroke(
            0.8.dp,
            Brush.horizontalGradient(
                listOf(
                    edition.primaryColor.copy(alpha = 0.85f * beatPulse),
                    edition.secondaryColor.copy(alpha = 0.90f),
                    edition.accentColor.copy(alpha = 0.85f * beatPulse)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Slanted Racing Stripes Icon
            Canvas(modifier = Modifier.size(width = 20.dp, height = 11.dp)) {
                val slant = 3.5.dp.toPx()
                val stripeW = 3.6.dp.toPx()
                val gap = 1.6.dp.toPx()
                val colors = listOf(edition.primaryColor, edition.secondaryColor, edition.accentColor)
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
                text = "${edition.badgeLabel} • RGB SHOW",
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
