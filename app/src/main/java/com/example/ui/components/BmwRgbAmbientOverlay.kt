package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.service.MusicRgbStateHolder
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun Context.findHostActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Full-screen OLED pitch-black Always-On Car RGB Cockpit & Customizable Transparent Logo Light Show:
 * - Power-governed frame pacing (30fps Smart Auto, 20fps Eco Saver, paused animation freeze)
 * - Auto OLED brightness & automatic screen-sleep release if left paused
 * - GPU-cached `drawWithCache` & `graphicsLayer` layers with zero per-frame allocations/recompositions
 */
@Composable
fun BmwRgbAmbientOverlay(
    track: MusicTrack?,
    isPlaying: Boolean,
    style: CarEdition = CarEdition.BMW_M,
    autoIdleEnabled: Boolean = false,
    activeMood: MusicMood? = null,
    customization: CarRgbCustomization? = null,
    quickCatalogTracks: List<MusicTrack> = emptyList(),
    onSelectTrack: (MusicTrack) -> Unit = {},
    onCustomizationChanged: (CarRgbCustomization) -> Unit = {},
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

    var config by remember {
        mutableStateOf(customization ?: CarRgbPrefsStore.load(context))
    }
    LaunchedEffect(customization) {
        if (customization != null) {
            config = customization
        }
    }

    val updateConfig: (CarRgbCustomization) -> Unit = { next ->
        config = next
        CarRgbPrefsStore.save(context, next)
        onSelectStyle(next.edition)
        onCustomizationChanged(next)
    }

    var showHudControls by remember { mutableStateOf(false) }
    var showCustomizerSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var ultraDimMode by remember { mutableStateOf(false) }
    var clockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var driftStep by remember { mutableIntStateOf(0) }

    // Live Battery & Thermal Power-Save telemetry (no broadcast receiver leak risk)
    var batteryPercent by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }
    var isSystemPowerSave by remember { mutableStateOf(false) }
    var pausedSinceUptimeMs by remember { mutableLongStateOf(if (isPlaying) 0L else SystemClock.uptimeMillis()) }
    var pausedDurationMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isPlaying, showHudControls) {
        if (isPlaying) {
            pausedSinceUptimeMs = 0L
            pausedDurationMs = 0L
        } else {
            // Reset idle timeout on user tap/controls toggle
            pausedSinceUptimeMs = SystemClock.uptimeMillis()
            pausedDurationMs = 0L
        }
    }

    LaunchedEffect(Unit) {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        while (isActive) {
            runCatching {
                batteryPercent = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                    ?.takeIf { it in 0..100 } ?: batteryPercent
                isCharging = batteryManager?.isCharging ?: false
                isSystemPowerSave = powerManager?.isPowerSaveMode ?: false
            }
            clockMillis = System.currentTimeMillis()
            if (!isPlaying && pausedSinceUptimeMs > 0L) {
                pausedDurationMs = (SystemClock.uptimeMillis() - pausedSinceUptimeMs).coerceAtLeast(0L)
            }
            driftStep = (driftStep + 1) % 24
            delay(10_000L)
        }
    }

    val powerProfile = remember(
        config.powerMode,
        isPlaying,
        ultraDimMode,
        batteryPercent,
        isCharging,
        isSystemPowerSave,
        pausedDurationMs >= RgbPowerPolicy.PAUSED_KEEP_SCREEN_ON_MS
    ) {
        RgbPowerPolicy.resolveEffectiveProfile(
            mode = config.powerMode,
            isPlaying = isPlaying,
            ultraDimMode = ultraDimMode,
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            isSystemPowerSave = isSystemPowerSave,
            pausedDurationMs = pausedDurationMs
        )
    }

    val openCustomizerFromNotification by MusicRgbStateHolder.openCustomizerRequested.collectAsStateWithLifecycle()
    LaunchedEffect(openCustomizerFromNotification) {
        if (openCustomizerFromNotification) {
            showHudControls = true
            showCustomizerSheet = true
            MusicRgbStateHolder.consumeOpenCustomizerRequest()
        }
    }

    val selectedEdition = config.edition
    val selectedSkin = config.skin

    val liveMood = remember(activeMood, track?.mood) {
        val trackMood = track?.mood?.takeIf { it != MusicMood.ALL }
        trackMood ?: activeMood ?: MusicMood.ALL
    }
    val moodProfile = remember(liveMood) { resolveMoodRgbProfile(liveMood) }

    val (basePrimary, baseSecondary, baseAccent) = remember(
        config.edition,
        config.colorPreset,
        config.customPrimaryHex,
        config.customAccentHex
    ) {
        resolveCarRgbBasePalette(config)
    }

    val blendWeight = if (config.colorPreset == RgbColorPreset.AUTO_MOOD) {
        moodProfile.moodBlendWeight
    } else {
        0f
    }

    val livePrimary by animateColorAsState(
        targetValue = lerp(basePrimary, moodProfile.primaryGlow, blendWeight),
        animationSpec = tween(durationMillis = 850),
        label = "rgb_live_primary"
    )
    val liveSecondary by animateColorAsState(
        targetValue = lerp(baseSecondary, moodProfile.secondaryGlow, blendWeight),
        animationSpec = tween(durationMillis = 850),
        label = "rgb_live_secondary"
    )
    val liveAccent by animateColorAsState(
        targetValue = lerp(baseAccent, moodProfile.accentGlow, blendWeight),
        animationSpec = tween(durationMillis = 850),
        label = "rgb_live_accent"
    )

    val activeEdgeColors = remember(selectedEdition, config.colorPreset, livePrimary, liveSecondary, liveAccent) {
        resolveCarRgbEdgeColors(config, livePrimary, liveSecondary, liveAccent)
    }

    // Auto-hide HUD controls after 5s unless Customizer or Search sheet is open
    LaunchedEffect(showHudControls, showCustomizerSheet, showSearchSheet, config, ultraDimMode) {
        if (showHudControls && !showCustomizerSheet && !showSearchSheet) {
            delay(5_000L)
            showHudControls = false
        }
    }

    // Clean lifecycle setup & teardown of system bars / lock-screen flags
    DisposableEffect(Unit) {
        val activity = context.findHostActivity()
        val window = activity?.window
        val controller = if (window != null) WindowCompat.getInsetsController(window, view) else null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            activity?.setShowWhenLocked(true)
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

    // Update OLED brightness & keep-screen-on dynamically without recreating system-bar setup
    LaunchedEffect(powerProfile.brightness, powerProfile.keepScreenOn) {
        val window = context.findHostActivity()?.window ?: return@LaunchedEffect
        if (powerProfile.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        window.attributes = window.attributes?.apply {
            screenBrightness = powerProfile.brightness
        }
    }

    val bpmValue = (track?.bpm ?: 118).coerceIn(68, 178)
    val bpmMs = remember(bpmValue) {
        ((60_000f / bpmValue) * 1.30f).roundToInt().coerceIn(420, 1_100)
    }

    // Single frame-paced animation governor (suspends completely when paused!)
    val animState = remember { mutableStateOf(RgbAnimState()) }
    var elapsedAnimMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(
        powerProfile.enableAnimating,
        powerProfile.frameIntervalMs,
        bpmMs,
        moodProfile.shimmerDurationMs,
        moodProfile.intensityBoost,
        config.glowIntensity
    ) {
        if (!powerProfile.enableAnimating) {
            val restingPulse = (0.78f * config.glowIntensity).coerceIn(0.62f, 1.05f)
            animState.value = animState.value.copy(
                beatPulse = 0.78f,
                effectivePulse = restingPulse
            )
            return@LaunchedEffect
        }

        val frameDelayMs = powerProfile.frameIntervalMs.coerceAtLeast(16L)
        var lastTickMs = SystemClock.uptimeMillis()
        while (isActive) {
            val nowMs = SystemClock.uptimeMillis()
            val dt = (nowMs - lastTickMs).coerceIn(0L, 120L)
            lastTickMs = nowMs
            elapsedAnimMs += dt

            val shimmerDuration = moodProfile.shimmerDurationMs.coerceAtLeast(800)
            val shimmer = 0.5f - 0.5f * cos((elapsedAnimMs % shimmerDuration) * (2f * PI.toFloat() / shimmerDuration))
            val beatCycle = (bpmMs * 2).coerceAtLeast(800)
            val beatWave = 0.5f - 0.5f * cos((elapsedAnimMs % beatCycle) * (2f * PI.toFloat() / beatCycle))
            val pulse = 0.55f + 0.45f * beatWave
            val perim = (elapsedAnimMs % 4_500L) / 4_500f
            val rot = ((elapsedAnimMs % 7_500L) / 7_500f) * 360f
            val effPulse = (pulse * moodProfile.intensityBoost * config.glowIntensity).coerceIn(0.75f, 1.40f)

            animState.value = RgbAnimState(
                shimmerPhase = shimmer,
                beatPulse = pulse,
                perimeterPhase = perim,
                rotationAngle = rot,
                effectivePulse = effPulse
            )
            delay(frameDelayMs)
        }
    }

    val driftAngle = (driftStep / 24f) * (2f * PI.toFloat())
    val driftX = (cos(driftAngle) * 4f).roundToInt()
    val driftY = (sin(driftAngle) * 4f).roundToInt()

    val timeLabel = remember(clockMillis / 60_000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clockMillis))
    }
    val dateLabel = remember(clockMillis / 60_000L) {
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(clockMillis)).uppercase()
    }

    val emblemDisplayDp = (116f * config.logoScale).dp
    val ringBoxDp = (182f * config.logoScale.coerceAtLeast(0.95f)).dp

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
        CarCockpitSkinCanvas(
            skin = selectedSkin,
            primaryColor = livePrimary,
            secondaryColor = liveSecondary,
            accentColor = liveAccent,
            pulseProvider = { animState.value.effectivePulse },
            isPlaying = isPlaying,
            enableAmbientWash = powerProfile.enableAmbientWash,
            modifier = Modifier.fillMaxSize()
        )

        CarFullPerimeterRgbLaserCanvas(
            shimmerPhase = animState.value.shimmerPhase,
            beatPulse = animState.value.effectivePulse,
            perimeterPhase = animState.value.perimeterPhase,
            rotationAngle = animState.value.rotationAngle,
            edgeColors = activeEdgeColors,
            glowIntensity = config.glowIntensity,
            enableAmbientWash = powerProfile.enableAmbientWash,
            enableCometTrails = powerProfile.enableCometTrails,
            animStateProvider = animState,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .offset { IntOffset(driftX, driftY) },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Minimal Digital Clock + Active Mood/Preset Glow Pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Thin,
                        fontSize = 50.sp,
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
                        val pillText = if (config.colorPreset == RgbColorPreset.AUTO_MOOD) {
                            "${moodProfile.tagLabel} • ${powerProfile.statusBadge}"
                        } else {
                            "${config.colorPreset.title.uppercase()} • ${powerProfile.statusBadge}"
                        }
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp,
                                letterSpacing = 1.1.sp
                            ),
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Centerpiece: Supercar Gauge + Custom/Transparent/Brand Emblem + Custom Badge + Track Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(ringBoxDp)
                ) {
                    if (selectedSkin == CarSkinTheme.HYPER_TACH || selectedSkin == CarSkinTheme.GT_CARBON) {
                        CenterTachometerRingCanvas(
                            bpm = bpmValue,
                            pulseProvider = { animState.value.effectivePulse },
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
                        size = emblemDisplayDp,
                        beatPulse = 0.9f,
                        shimmerPhase = 0.5f,
                        haloPrimary = livePrimary,
                        haloAccent = liveAccent,
                        glowIntensity = config.glowIntensity,
                        motionMode = config.motionMode,
                        customGalleryPath = config.customGalleryLogoPath,
                        useGalleryLogo = config.useGalleryLogo,
                        beatPulseProvider = { animState.value.effectivePulse },
                        shimmerPhaseProvider = { animState.value.shimmerPhase }
                    )
                }

                val badgeTitle = config.customBadgeText.trim().ifBlank {
                    if (config.useGalleryLogo) "CUSTOM GALLERY LOGO" else selectedEdition.badgeLabel
                }
                CarEditionBadge(
                    badgeTitle = badgeTitle,
                    primaryColor = livePrimary,
                    secondaryColor = liveSecondary,
                    accentColor = liveAccent,
                    skinLabel = if (selectedSkin == CarSkinTheme.PURE_OLED) "PURE OLED" else selectedSkin.title.uppercase()
                )

                // Active Music Track Card (Tap anywhere on card to search & change songs)
                Surface(
                    onClick = { showSearchSheet = true },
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("car_rgb_track_card")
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

                        // Zero-layout-relayout Canvas equalizer visualizer
                        Canvas(modifier = Modifier.size(width = 24.dp, height = 22.dp)) {
                            val st = animState.value
                            val eqCols = listOf(livePrimary, liveSecondary, liveAccent, livePrimary)
                            val barW = 3.4.dp.toPx()
                            val gap = 3.dp.toPx()
                            val cornerR = CornerRadius(barW / 2f, barW / 2f)
                            eqCols.forEachIndexed { idx, col ->
                                val barRatio = if (isPlaying) {
                                    0.26f + 0.74f * abs(
                                        sin((st.shimmerPhase * 2f * PI + idx * 1.15f).toDouble()).toFloat()
                                    ) * st.effectivePulse.coerceAtMost(1f)
                                } else {
                                    0.18f
                                }
                                val barH = size.height * barRatio
                                drawRoundRect(
                                    color = col,
                                    topLeft = Offset(idx * (barW + gap), size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = cornerR
                                )
                            }
                        }

                        IconButton(
                            onClick = { showSearchSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("car_rgb_card_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search & Change Song",
                                tint = livePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Section: Quick Customize Strip + Quick Logos + Transport Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !showHudControls,
                    enter = fadeIn(tween(250)),
                    exit = fadeOut(tween(250))
                ) {
                    Text(
                        text = "Tap screen for Controls & Customize • ${powerProfile.statusBadge}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = Color.White.copy(alpha = 0.34f),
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
                        // Row 1: Customize CTA + Search Songs CTA + Battery Mode Pill + Cockpit Skins
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 2.dp)
                        ) {
                            Surface(
                                onClick = { showCustomizerSheet = true },
                                shape = RoundedCornerShape(99.dp),
                                color = livePrimary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("car_rgb_open_customizer_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Customize RGB & Logos",
                                        tint = Color.Black,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Customize",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.5.sp
                                        ),
                                        color = Color.Black,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    updateConfig(config.copy(powerMode = config.powerMode.next()))
                                },
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFF0E1716),
                                border = BorderStroke(0.8.dp, Color(0xFF10B981).copy(alpha = 0.72f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("car_rgb_power_mode_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isCharging -> Icons.Rounded.BatteryChargingFull
                                            config.powerMode == RgbPowerMode.MAX_GLOW -> Icons.Rounded.Bolt
                                            else -> Icons.Rounded.BatterySaver
                                        },
                                        contentDescription = "Cycle RGB Battery Mode",
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = config.powerMode.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp
                                        ),
                                        color = Color(0xFF34D399),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Surface(
                                onClick = { showSearchSheet = true },
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFF10141E),
                                border = BorderStroke(0.8.dp, livePrimary.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("car_rgb_open_search_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search & Change Song",
                                        tint = livePrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Search Song",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            CarSkinTheme.entries.forEach { skin ->
                                val isSkinSelected = selectedSkin == skin
                                Surface(
                                    onClick = { updateConfig(config.copy(skin = skin)) },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isSkinSelected) liveAccent.copy(alpha = 0.22f) else Color(0xFF0A0D13),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isSkinSelected) liveAccent else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("car_skin_${skin.id}")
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
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Row 2: Quick Logo Switcher
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 2.dp)
                        ) {
                            val galleryFile = config.customGalleryLogoPath?.let(::File)?.takeIf { it.exists() }
                            if (galleryFile != null) {
                                val isMine = config.useGalleryLogo
                                Surface(
                                    onClick = { updateConfig(config.copy(useGalleryLogo = true)) },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isMine) livePrimary else Color(0xFF10131A),
                                    border = BorderStroke(0.9.dp, if (isMine) liveAccent else Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        AsyncImage(
                                            model = galleryFile,
                                            contentDescription = "My Logo",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "My PNG",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Black,
                                                fontSize = 10.sp
                                            ),
                                            color = if (isMine) Color.Black else Color.White
                                        )
                                    }
                                }
                            }

                            CarEdition.entries.forEach { car ->
                                val isSelected = !config.useGalleryLogo && selectedEdition == car
                                Surface(
                                    onClick = {
                                        updateConfig(
                                            config.copy(
                                                edition = car,
                                                useGalleryLogo = false
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isSelected) car.primaryColor else Color(0xFF10131A),
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isSelected) car.accentColor else Color.White.copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("car_style_${car.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        car.customDrawableRes?.let { resId ->
                                            Image(
                                                painter = painterResource(id = resId),
                                                contentDescription = null,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = car.title,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                                fontSize = 10.5.sp
                                            ),
                                            color = if (isSelected) Color.Black else Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        // Row 3: Playback, OLED Ultra-Dim & Close Controls Strip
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
                                    onClick = { showSearchSheet = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("car_rgb_bar_search_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search & Change Song",
                                        tint = livePrimary
                                    )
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

        if (showCustomizerSheet) {
            CarRgbCustomSheet(
                config = config,
                openedFromActiveShow = true,
                onUpdateConfig = updateConfig,
                onLaunchRgbShow = { showCustomizerSheet = false },
                onDismiss = { showCustomizerSheet = false }
            )
        }

        if (showSearchSheet) {
            RgbSongSearchSheet(
                currentTrack = track,
                initialTracks = quickCatalogTracks,
                primaryAccent = livePrimary,
                secondaryAccent = liveAccent,
                onSelectTrack = { selectedTrack ->
                    onSelectTrack(selectedTrack)
                },
                onDismiss = { showSearchSheet = false }
            )
        }
    }
}
