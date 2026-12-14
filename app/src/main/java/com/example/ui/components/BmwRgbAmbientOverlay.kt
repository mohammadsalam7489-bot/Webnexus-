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

enum class BmwRgbEditionStyle(val label: String) {
    M_MOTORSPORT("///M Edition"),
    CARBON_PRISM("M Carbon RGB"),
    NIGHT_TRACK("Track Pulse")
}

private val BmwSkyBlue = Color(0xFF00A8E8)
private val BmwDeepBlue = Color(0xFF1D3C96)
private val BmwRacingRed = Color(0xFFE6192E)
private val BmwBavarianBlue = Color(0xFF1C69D4)
private val BmwCyanNeon = Color(0xFF00F0FF)
private val BmwVioletNeon = Color(0xFF9333EA)

private fun Context.findHostActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Full-screen OLED pitch-black Always-On Ambient Music Edge Light Show in authentic
 * BMW M Motorsport Edition styling:
 * - Animated multi-layered RGB edge ribbons flowing along the left & right corners
 * - Custom-drawn BMW Roundel emblem + ///M BMW EDITION badge
 * - Subtle OLED burn-in pixel drift, live clock, song artwork & beat visualizer
 */
@Composable
fun BmwRgbAmbientOverlay(
    track: MusicTrack?,
    isPlaying: Boolean,
    style: BmwRgbEditionStyle,
    autoIdleEnabled: Boolean,
    onSelectStyle: (BmwRgbEditionStyle) -> Unit,
    onToggleAutoIdle: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val view = LocalView.current
    var showHudControls by remember { mutableStateOf(true) }
    var ultraDimMode by remember { mutableStateOf(false) }
    var clockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            clockMillis = System.currentTimeMillis()
        }
    }

    // Auto-hide HUD controls after 4.5s for clean pure-black OLED look
    LaunchedEffect(showHudControls) {
        if (showHudControls) {
            delay(4_500L)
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
            screenBrightness = if (ultraDimMode) 0.12f else 0.58f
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
        val bpm = (track?.bpm ?: 116).coerceIn(70, 175)
        ((60_000f / bpm) * 1.4f).roundToInt().coerceIn(480, 1_100)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bmw_rgb_edge_transition")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_flow_phase"
    )
    val beatPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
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
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "oled_pixel_drift"
    )

    val effectivePulse = if (isPlaying) beatPulse else 0.38f
    val driftX = (cos(driftAngle) * 5f).roundToInt()
    val driftY = (sin(driftAngle) * 5f).roundToInt()

    val timeLabel = remember(clockMillis / 1000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockMillis))
    }
    val dateLabel = remember(clockMillis / 60_000L) {
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(clockMillis)).uppercase()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showHudControls = !showHudControls
            }
            .testTag("bmw_rgb_ambient_overlay")
    ) {
        // Full-Screen Left & Right Corner BMW M Edition RGB Edge Light Show
        BmwCornerRgbEdgeCanvas(
            flowPhase = flowPhase,
            beatPulse = effectivePulse,
            style = style,
            modifier = Modifier.fillMaxSize()
        )

        // Centered OLED Burn-In-Safe BMW Logo + Clock + Active Song Cluster
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 26.dp, vertical = 22.dp)
                .offset { IntOffset(driftX, driftY) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Minimal Digital Always-On Clock
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Thin,
                        fontSize = 54.sp,
                        letterSpacing = 2.sp
                    ),
                    color = Color.White.copy(alpha = if (ultraDimMode) 0.72f else 0.94f)
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.4.sp
                    ),
                    color = BmwSkyBlue.copy(alpha = 0.85f)
                )
            }

            // Centerpiece: Iconic BMW Roundel + ///M BMW EDITION Badge + Track Display
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BmwRoundelEmblem(
                    size = 96.dp,
                    beatPulse = effectivePulse,
                    flowPhase = flowPhase,
                    style = style
                )

                BmwMotorsportEditionBadge(beatPulse = effectivePulse)

                Spacer(modifier = Modifier.height(4.dp))

                // Active Music Track Card (Minimal OLED Transparency)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0x990A0C12),
                    border = BorderStroke(
                        0.75.dp,
                        Brush.horizontalGradient(listOf(BmwSkyBlue.copy(alpha = 0.65f), BmwDeepBlue, BmwRacingRed.copy(alpha = 0.7f)))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF141824)),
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
                                    tint = BmwSkyBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = track?.title ?: "BMW M Ambient Audio",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track?.let { "${it.artist} • ${it.bpm} BPM" } ?: "Ready for music playback",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9FB0CA),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Mini Live RGB Equalizer Bars
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(22.dp)
                        ) {
                            val barColors = listOf(BmwSkyBlue, BmwDeepBlue, BmwRacingRed, BmwCyanNeon)
                            barColors.forEachIndexed { idx, col ->
                                val barRatio = if (isPlaying) {
                                    0.32f + 0.68f * kotlin.math.abs(
                                        sin((flowPhase * 2f * PI + idx * 1.15f).toDouble()).toFloat()
                                    ) * effectivePulse
                                } else {
                                    0.22f
                                }
                                Box(
                                    modifier = Modifier
                                        .width(3.5.dp)
                                        .height((22f * barRatio).dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(col)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Hint or Interactive Controls HUD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !showHudControls,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(250))
                ) {
                    Text(
                        text = "Tap screen for controls • Back to exit",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = Color.White.copy(alpha = 0.28f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 10.dp)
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
                        // Preset + Auto-Idle Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BmwRgbEditionStyle.entries.forEach { preset ->
                                val active = style == preset
                                Surface(
                                    onClick = { onSelectStyle(preset) },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (active) Color.White else Color(0xFF10131C),
                                    border = BorderStroke(
                                        0.7.dp,
                                        if (active) Color.White else Color.White.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier.testTag("bmw_style_${preset.name.lowercase()}")
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 10.sp
                                        ),
                                        color = if (active) Color.Black else Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // Playback + Dim + Auto-Idle + Exit Strip
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0xCC0D1018),
                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { ultraDimMode = !ultraDimMode },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (ultraDimMode) Icons.Rounded.Brightness4 else Icons.Rounded.BrightnessHigh,
                                        contentDescription = "Toggle OLED Brightness",
                                        tint = if (ultraDimMode) BmwSkyBlue else Color.White
                                    )
                                }

                                IconButton(
                                    onClick = onPreviousTrack,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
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
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                                }

                                Surface(
                                    onClick = onToggleAutoIdle,
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (autoIdleEnabled) BmwSkyBlue.copy(alpha = 0.20f) else Color.Transparent,
                                    border = BorderStroke(0.6.dp, if (autoIdleEnabled) BmwSkyBlue else Color.White.copy(alpha = 0.2f)),
                                    modifier = Modifier.testTag("bmw_auto_idle_toggle")
                                ) {
                                    Text(
                                        text = if (autoIdleEnabled) "Auto ON" else "Manual",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                        color = if (autoIdleEnabled) BmwSkyBlue else Color.White.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("bmw_rgb_close_btn")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Exit BMW RGB Show", tint = BmwRacingRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BmwCornerRgbEdgeCanvas(
    flowPhase: Float,
    beatPulse: Float,
    style: BmwRgbEditionStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val palette = when (style) {
            BmwRgbEditionStyle.M_MOTORSPORT -> listOf(
                BmwSkyBlue,
                BmwDeepBlue,
                BmwRacingRed,
                BmwSkyBlue,
                BmwCyanNeon,
                BmwRacingRed,
                BmwDeepBlue,
                BmwSkyBlue
            )
            BmwRgbEditionStyle.CARBON_PRISM -> listOf(
                BmwCyanNeon,
                BmwSkyBlue,
                BmwVioletNeon,
                BmwRacingRed,
                Color(0xFFFFA500),
                Color(0xFF22C55E),
                BmwCyanNeon
            )
            BmwRgbEditionStyle.NIGHT_TRACK -> listOf(
                BmwRacingRed,
                Color.Transparent,
                BmwSkyBlue,
                BmwDeepBlue,
                Color.Transparent,
                BmwRacingRed
            )
        }

        // Shift stops dynamically so the RGB light streams around left & right corners smoothly
        val shiftY = h * flowPhase
        val leftBrush = Brush.verticalGradient(
            colors = palette,
            startY = -h + shiftY,
            endY = h + shiftY
        )
        val rightBrush = Brush.verticalGradient(
            colors = palette.reversed(),
            startY = h - shiftY,
            endY = -h - shiftY
        )

        val cornerR = (minOf(w, h) * 0.11f).coerceIn(28f, 96f)
        val haloWidth = 28.dp.toPx() * (0.75f + 0.35f * beatPulse)
        val midWidth = 11.dp.toPx() * (0.85f + 0.25f * beatPulse)
        val coreWidth = 3.2.dp.toPx()

        // 1. Soft Ambient Corner Corner Flares (Left & Right Corners)
        val cornerGlowRadius = minOf(w, h) * (0.34f + 0.06f * beatPulse)
        // Top-Left Corner Glow (Bavarian Sky Blue / Cyan)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (style == BmwRgbEditionStyle.NIGHT_TRACK) BmwRacingRed else BmwSkyBlue).copy(alpha = 0.28f * beatPulse),
                    Color.Transparent
                ),
                center = Offset(0f, 0f),
                radius = cornerGlowRadius
            ),
            radius = cornerGlowRadius,
            center = Offset(0f, 0f)
        )
        // Bottom-Left Corner Glow (Deep Cobalt / Violet)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (style == BmwRgbEditionStyle.CARBON_PRISM) BmwVioletNeon else BmwDeepBlue).copy(alpha = 0.32f * beatPulse),
                    Color.Transparent
                ),
                center = Offset(0f, h),
                radius = cornerGlowRadius
            ),
            radius = cornerGlowRadius,
            center = Offset(0f, h)
        )
        // Top-Right Corner Glow (M Racing Red)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BmwRacingRed.copy(alpha = 0.28f * beatPulse),
                    Color.Transparent
                ),
                center = Offset(w, 0f),
                radius = cornerGlowRadius
            ),
            radius = cornerGlowRadius,
            center = Offset(w, 0f)
        )
        // Bottom-Right Corner Glow (M Sky Blue / Cyan)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BmwCyanNeon.copy(alpha = 0.24f * beatPulse),
                    Color.Transparent
                ),
                center = Offset(w, h),
                radius = cornerGlowRadius
            ),
            radius = cornerGlowRadius,
            center = Offset(w, h)
        )

        // 2. Curved Left Edge + Top-Left / Bottom-Left Corner Ribbon
        val leftPath = Path().apply {
            moveTo(cornerR * 2.1f, coreWidth)
            lineTo(cornerR, coreWidth)
            quadraticTo(coreWidth, coreWidth, coreWidth, cornerR)
            lineTo(coreWidth, h - cornerR)
            quadraticTo(coreWidth, h - coreWidth, cornerR, h - coreWidth)
            lineTo(cornerR * 2.1f, h - coreWidth)
        }
        drawPath(
            path = leftPath,
            brush = leftBrush,
            alpha = 0.24f * beatPulse,
            style = Stroke(width = haloWidth, cap = StrokeCap.Round)
        )
        drawPath(
            path = leftPath,
            brush = leftBrush,
            alpha = 0.55f * beatPulse,
            style = Stroke(width = midWidth, cap = StrokeCap.Round)
        )
        drawPath(
            path = leftPath,
            brush = leftBrush,
            alpha = 0.96f,
            style = Stroke(width = coreWidth, cap = StrokeCap.Round)
        )

        // 3. Curved Right Edge + Top-Right / Bottom-Right Corner Ribbon
        val rightPath = Path().apply {
            moveTo(w - cornerR * 2.1f, coreWidth)
            lineTo(w - cornerR, coreWidth)
            quadraticTo(w - coreWidth, coreWidth, w - coreWidth, cornerR)
            lineTo(w - coreWidth, h - cornerR)
            quadraticTo(w - coreWidth, h - coreWidth, w - cornerR, h - coreWidth)
            lineTo(w - cornerR * 2.1f, h - coreWidth)
        }
        drawPath(
            path = rightPath,
            brush = rightBrush,
            alpha = 0.24f * beatPulse,
            style = Stroke(width = haloWidth, cap = StrokeCap.Round)
        )
        drawPath(
            path = rightPath,
            brush = rightBrush,
            alpha = 0.55f * beatPulse,
            style = Stroke(width = midWidth, cap = StrokeCap.Round)
        )
        drawPath(
            path = rightPath,
            brush = rightBrush,
            alpha = 0.96f,
            style = Stroke(width = coreWidth, cap = StrokeCap.Round)
        )

        // 4. Subtle Rounded Frame Hairline Connecting Screen Glow
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(BmwSkyBlue.copy(alpha = 0.18f), Color.Transparent, BmwRacingRed.copy(alpha = 0.18f))),
            topLeft = Offset(2f, 2f),
            size = Size(w - 4f, h - 4f),
            cornerRadius = CornerRadius(cornerR, cornerR),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
private fun BmwRoundelEmblem(
    size: Dp,
    beatPulse: Float,
    flowPhase: Float,
    style: BmwRgbEditionStyle
) {
    Box(
        modifier = Modifier.size(size + 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val radius = size.toPx() / 2f

            // Outer Pulsing M-RGB Aura Halo
            val auraColors = when (style) {
                BmwRgbEditionStyle.M_MOTORSPORT -> listOf(BmwSkyBlue, BmwDeepBlue, BmwRacingRed, BmwSkyBlue)
                BmwRgbEditionStyle.CARBON_PRISM -> listOf(BmwCyanNeon, BmwVioletNeon, BmwRacingRed, BmwCyanNeon)
                BmwRgbEditionStyle.NIGHT_TRACK -> listOf(BmwRacingRed, BmwSkyBlue, BmwRacingRed)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BmwSkyBlue.copy(alpha = 0.36f * beatPulse),
                        BmwRacingRed.copy(alpha = 0.18f * beatPulse),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 1.48f
                ),
                radius = radius * 1.48f,
                center = Offset(cx, cy)
            )
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = auraColors,
                    center = Offset(cx, cy)
                ),
                radius = radius * 1.07f,
                center = Offset(cx, cy),
                alpha = 0.72f * beatPulse,
                style = Stroke(width = 2.6.dp.toPx())
            )

            // Outer Metallic Chrome Rim
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF8FAFC), Color(0xFF64748B), Color(0xFFE2E8F0)),
                    start = Offset(cx - radius, cy - radius),
                    end = Offset(cx + radius, cy + radius)
                ),
                radius = radius,
                center = Offset(cx, cy)
            )

            // Glossy Black Enamel Ring
            val blackRadius = radius * 0.92f
            drawCircle(
                color = Color(0xFF090B10),
                radius = blackRadius,
                center = Offset(cx, cy)
            )

            // Inner Silver Ring Separating Enamel & Blue/White Quadrants
            val innerRingRadius = radius * 0.61f
            drawCircle(
                color = Color(0xFFDCE3EE),
                radius = innerRingRadius + 2f,
                center = Offset(cx, cy)
            )

            // Classic 4 Bavarian Blue & Pearl White Propeller Quadrants
            val qTopLeft = Offset(cx - innerRingRadius, cy - innerRingRadius)
            val qSize = Size(innerRingRadius * 2f, innerRingRadius * 2f)

            // Top-Right (270 -> 360): Pearl White
            drawArc(
                color = Color(0xFFF8FAFC),
                startAngle = 270f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = qTopLeft,
                size = qSize
            )
            // Bottom-Right (0 -> 90): Bavarian Blue
            drawArc(
                color = BmwBavarianBlue,
                startAngle = 0f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = qTopLeft,
                size = qSize
            )
            // Bottom-Left (90 -> 180): Pearl White
            drawArc(
                color = Color(0xFFF8FAFC),
                startAngle = 90f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = qTopLeft,
                size = qSize
            )
            // Top-Left (180 -> 270): Bavarian Blue
            drawArc(
                color = BmwBavarianBlue,
                startAngle = 180f,
                sweepAngle = 90f,
                useCenter = true,
                topLeft = qTopLeft,
                size = qSize
            )

            // Metallic Crosshair Lines
            drawLine(
                color = Color(0xFFDCE3EE),
                start = Offset(cx - innerRingRadius, cy),
                end = Offset(cx + innerRingRadius, cy),
                strokeWidth = 1.6.dp.toPx()
            )
            drawLine(
                color = Color(0xFFDCE3EE),
                start = Offset(cx, cy - innerRingRadius),
                end = Offset(cx, cy + innerRingRadius),
                strokeWidth = 1.6.dp.toPx()
            )

            // Specular Glass Sheen Highlight
            val sheenX = cx - radius * 0.25f + (flowPhase - 0.5f) * 8f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(sheenX, cy - radius * 0.35f),
                    radius = radius * 0.7f
                ),
                radius = radius * 0.9f,
                center = Offset(cx, cy)
            )
        }

        // Crisp "B M W" Typography seated along the top black enamel rim
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "B",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                color = Color.White
            )
            Text(
                text = "M",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                color = Color.White,
                modifier = Modifier.offset(y = (-2).dp)
            )
            Text(
                text = "W",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                color = Color.White
            )
        }
    }
}

@Composable
private fun BmwMotorsportEditionBadge(beatPulse: Float) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = Color(0xFF0E1118),
        border = BorderStroke(
            0.8.dp,
            Brush.horizontalGradient(
                listOf(
                    BmwSkyBlue.copy(alpha = 0.8f * beatPulse),
                    BmwDeepBlue.copy(alpha = 0.9f),
                    BmwRacingRed.copy(alpha = 0.85f * beatPulse)
                )
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Slanted Iconic ///M Tri-Color Stripes
            Canvas(modifier = Modifier.size(width = 22.dp, height = 12.dp)) {
                val slant = 4.dp.toPx()
                val stripeW = 4.dp.toPx()
                val gap = 1.8.dp.toPx()
                val stripes = listOf(BmwSkyBlue, BmwDeepBlue, BmwRacingRed)
                stripes.forEachIndexed { idx, col ->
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
                text = "BMW M EDITION • RGB SHOW",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    letterSpacing = 1.1.sp
                ),
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
