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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import android.graphics.Matrix
import android.graphics.SweepGradient
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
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
 * - 4-CORNER STATIONARY NEON RGB LASER LIGHTS
 * - Kept Brand Vectors: BMW ///M, Mercedes-AMG, Audi Sport RS
 * - 21 Extracted Transparent Custom Car PNGs + User Phone Gallery PNG/Photo Support
 * - Full User Customization: RGB Presets/Swatches, Logo Size, Glow Power, Motion, Cockpit Skin, Custom Tag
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

    val (basePrimary, baseSecondary, baseAccent) = remember(config.edition, config.colorPreset, config.customPrimaryHex, config.customAccentHex) {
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

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            clockMillis = System.currentTimeMillis()
        }
    }

    // Auto-hide HUD controls after 5s unless Customizer or Search sheet is open
    LaunchedEffect(showHudControls, showCustomizerSheet, showSearchSheet, config, ultraDimMode) {
        if (showHudControls && !showCustomizerSheet && !showSearchSheet) {
            delay(5_000L)
            showHudControls = false
        }
    }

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
    val perimeterPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "perimeter_phase"
    )
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )

    val effectivePulse = if (isPlaying) {
        (beatPulse * moodProfile.intensityBoost * config.glowIntensity).coerceIn(0.75f, 1.40f)
    } else {
        (0.78f * (0.88f + 0.12f * beatPulse) * config.glowIntensity).coerceIn(0.62f, 1.08f)
    }
    val driftX = (cos(driftAngle) * 4f).roundToInt()
    val driftY = (sin(driftAngle) * 4f).roundToInt()

    val timeLabel = remember(clockMillis / 1000L) {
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
            beatPulse = effectivePulse,
            isPlaying = isPlaying,
            modifier = Modifier.fillMaxSize()
        )

        CarFullPerimeterRgbLaserCanvas(
            shimmerPhase = shimmerPhase,
            beatPulse = effectivePulse,
            perimeterPhase = perimeterPhase,
            rotationAngle = rotationAngle,
            edgeColors = activeEdgeColors,
            glowIntensity = config.glowIntensity,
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
                            moodProfile.tagLabel
                        } else {
                            "${config.colorPreset.title.uppercase()} • ${selectedSkin.title.uppercase()}"
                        }
                        Text(
                            text = pillText,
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
                            beatPulse = effectivePulse,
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
                        beatPulse = effectivePulse,
                        shimmerPhase = shimmerPhase,
                        haloPrimary = livePrimary,
                        haloAccent = liveAccent,
                        glowIntensity = config.glowIntensity,
                        motionMode = config.motionMode,
                        customGalleryPath = config.customGalleryLogoPath,
                        useGalleryLogo = config.useGalleryLogo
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
                    beatPulse = effectivePulse,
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

                        IconButton(
                            onClick = { showSearchSheet = true },
                            modifier = Modifier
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
                        text = "Tap screen to Customize Logos, RGB Colors & Controls",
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
                        // Row 1: Customize CTA + Search Songs CTA + Cockpit Skins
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

                        // Row 2: Quick Logo Switcher (User Upload if present + BMW, Mercedes, Audi + 21 Transparent Logos)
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

@Composable
private fun CarCockpitSkinCanvas(
    skin: CarSkinTheme,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    beatPulse: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val topWashAlpha = (0.24f * beatPulse).coerceIn(0.08f, 0.42f)
        val bottomWashAlpha = (0.26f * beatPulse).coerceIn(0.10f, 0.46f)
        val sideWashAlpha = (0.16f * beatPulse).coerceIn(0.05f, 0.30f)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = topWashAlpha), Color.Transparent),
                startY = 0f,
                endY = h * 0.28f
            ),
            size = Size(w, h * 0.28f)
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = bottomWashAlpha)),
                startY = h * 0.72f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.72f),
            size = Size(w, h * 0.28f)
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(primaryColor.copy(alpha = sideWashAlpha), Color.Transparent),
                startX = 0f,
                endX = w * 0.18f
            ),
            size = Size(w * 0.18f, h)
        )
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accentColor.copy(alpha = sideWashAlpha)),
                startX = w * 0.82f,
                endX = w
            ),
            topLeft = Offset(w * 0.82f, 0f),
            size = Size(w * 0.18f, h)
        )

        when (skin) {
            CarSkinTheme.PURE_OLED -> Unit
            CarSkinTheme.HYPER_TACH -> {
                val cy = h * 0.48f
                val step = 12.dp.toPx()
                for (i in 0 until 4) {
                    val yOff = (i - 1.5f) * step
                    val alpha = ((0.14f - i * 0.02f) * beatPulse).coerceAtMost(0.32f)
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
                        color = primaryColor.copy(alpha = (0.16f * beatPulse).coerceAtMost(0.35f)),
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
                        color = accentColor.copy(alpha = (0.16f * beatPulse).coerceAtMost(0.35f)),
                        start = Offset(w, y + 3.dp.toPx()),
                        end = Offset(w - wingW * 0.7f, y + 14.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += weaveStep
                }
            }
            CarSkinTheme.STEALTH_HEX -> {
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
                        color = strokeCol.copy(alpha = (0.28f * beatPulse).coerceAtMost(0.45f)),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }
            CarSkinTheme.CYBER_GRID -> {
                val horizonY = h * 0.66f
                val bottomY = h * 0.94f
                val gridAlpha = if (isPlaying) (0.30f * beatPulse).coerceAtMost(0.45f) else 0.14f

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

@Composable
private fun CenterTachometerRingCanvas(
    bpm: Int,
    beatPulse: Float,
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

        drawArc(
            color = Color(0xFF171B24),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(cx - gaugeR, cy - gaugeR),
            size = Size(gaugeR * 2f, gaugeR * 2f),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        val baseFraction = ((bpm - 65f) / 115f).coerceIn(0.25f, 0.78f)
        val liveSweep = 270f * if (isPlaying) {
            (baseFraction + 0.22f * beatPulse.coerceAtMost(1f)).coerceIn(0.25f, 0.98f)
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

@Composable
fun CarFullPerimeterRgbLaserCanvas(
    shimmerPhase: Float,
    beatPulse: Float,
    perimeterPhase: Float,
    rotationAngle: Float,
    edgeColors: List<Color>,
    glowIntensity: Float,
    modifier: Modifier = Modifier
) {
    val shaderMatrix = remember { Matrix() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val clampedPulse = beatPulse.coerceIn(0.62f, 1.45f)
        val centerOffset = Offset(w / 2f, h / 2f)

        val palette = if (edgeColors.size >= 2) {
            if (edgeColors.first() != edgeColors.last()) edgeColors + edgeColors.first() else edgeColors
        } else {
            listOf(Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFFFF003C), Color(0xFF00F7FF))
        }
        val tlColor = palette.first()
        val trColor = palette.getOrElse(1) { palette.first() }
        val blColor = palette.getOrElse(palette.size / 2) { palette.last() }
        val brColor = palette.getOrElse((palette.size - 2).coerceAtLeast(0)) { palette.last() }

        // 0. Rich 4-Corner Radial BMW/Neon Spotlights kept tightly near the corners so the cockpit center stays pure OLED black
        val cornerSpotlightRadius = (minOf(w, h) * 0.44f).coerceAtLeast(150f)
        val spotlightAlpha = (0.28f * clampedPulse * glowIntensity).coerceIn(0.16f, 0.46f)
        val cornersForWash = listOf(
            Offset(0f, 0f) to tlColor,
            Offset(w, 0f) to trColor,
            Offset(0f, h) to blColor,
            Offset(w, h) to brColor
        )
        cornersForWash.forEach { (origin, col) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        col.copy(alpha = spotlightAlpha),
                        col.copy(alpha = spotlightAlpha * 0.34f),
                        Color.Transparent
                    ),
                    center = origin,
                    radius = cornerSpotlightRadius
                ),
                radius = cornerSpotlightRadius,
                center = origin
            )
        }

        // Safe inset (8.dp) keeps the perimeter glow completely inside rounded bezels & display cutouts
        val cornerR = 26.dp.toPx()
        val strokeInset = 8.dp.toPx()
        val rectPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(strokeInset, strokeInset, w - strokeInset, h - strokeInset),
                    cornerRadius = CornerRadius(cornerR, cornerR)
                )
            )
        }

        val colorInts = palette.map { it.toArgb() }.toIntArray()
        val rotatingSweepShader = SweepGradient(centerOffset.x, centerOffset.y, colorInts, null).apply {
            shaderMatrix.reset()
            shaderMatrix.setRotate(rotationAngle, centerOffset.x, centerOffset.y)
            setLocalMatrix(shaderMatrix)
        }
        val sweepBrush = ShaderBrush(rotatingSweepShader)

        val auraWidth = (34.dp.toPx() * (0.85f + 0.22f * clampedPulse)).coerceIn(24.dp.toPx(), 46.dp.toPx())
        val neonAuraWidth = (12.dp.toPx() * (0.85f + 0.20f * clampedPulse)).coerceIn(9.dp.toPx(), 18.dp.toPx())
        val laserCoreWidth = 3.6.dp.toPx()

        // 1. Deep Atmospheric Ambient Bloom (wide inward glow wash around all 4 screen edges)
        drawPath(
            path = rectPath,
            brush = sweepBrush,
            alpha = (0.48f * clampedPulse * glowIntensity).coerceIn(0.28f, 0.80f),
            style = Stroke(width = auraWidth, cap = StrokeCap.Round)
        )

        // 2. Vivid Mid-Layer Neon Contour Aura
        drawPath(
            path = rectPath,
            brush = sweepBrush,
            alpha = (0.86f * clampedPulse * glowIntensity).coerceIn(0.55f, 1.0f),
            style = Stroke(width = neonAuraWidth, cap = StrokeCap.Round)
        )

        // 3. Ultra-Bright Razor Laser Core along entire screen perimeter
        drawPath(
            path = rectPath,
            brush = sweepBrush,
            alpha = 1.0f,
            style = Stroke(width = laserCoreWidth, cap = StrokeCap.Round)
        )

        // 4. Counter-Rotating Secondary Highlight Wave
        val shimmerMod = 0.84f + 0.16f * sin(shimmerPhase * 2f * PI.toFloat())
        val counterColors = intArrayOf(
            palette.first().copy(alpha = 0.95f).toArgb(),
            Color.White.copy(alpha = 0.85f).toArgb(),
            palette[palette.size / 2].toArgb(),
            Color.White.copy(alpha = 0.85f).toArgb(),
            palette.first().copy(alpha = 0.95f).toArgb()
        )
        val counterShader = SweepGradient(centerOffset.x, centerOffset.y, counterColors, null).apply {
            shaderMatrix.reset()
            shaderMatrix.setRotate(-rotationAngle * 0.65f, centerOffset.x, centerOffset.y)
            setLocalMatrix(shaderMatrix)
        }
        drawPath(
            path = rectPath,
            brush = ShaderBrush(counterShader),
            alpha = (0.46f * clampedPulse * shimmerMod * glowIntensity).coerceAtMost(0.80f),
            style = Stroke(width = 5.2.dp.toPx(), cap = StrokeCap.Round)
        )

        // 5. Traveling Dual Comets along screen perimeter
        val straightTopBottom = (w - 2 * cornerR - 2 * strokeInset).coerceAtLeast(10f)
        val straightLeftRight = (h - 2 * cornerR - 2 * strokeInset).coerceAtLeast(10f)
        val cornerArcLen = (0.5f * PI.toFloat() * cornerR)
        val totalPerimeter = 2 * straightTopBottom + 2 * straightLeftRight + 4 * cornerArcLen

        fun getPerimeterPoint(fraction: Float): Offset {
            var d = (fraction.mod(1.0f) + 1.0f).mod(1.0f) * totalPerimeter
            val halfTop = straightTopBottom / 2f
            if (d < halfTop) {
                return Offset(centerOffset.x + d, strokeInset)
            }
            d -= halfTop
            if (d < cornerArcLen) {
                val ang = -PI.toFloat() / 2f + (d / cornerArcLen) * (PI.toFloat() / 2f)
                val arcCx = w - strokeInset - cornerR
                val arcCy = strokeInset + cornerR
                return Offset(arcCx + cornerR * cos(ang), arcCy + cornerR * sin(ang))
            }
            d -= cornerArcLen
            if (d < straightLeftRight) {
                return Offset(w - strokeInset, strokeInset + cornerR + d)
            }
            d -= straightLeftRight
            if (d < cornerArcLen) {
                val ang = 0f + (d / cornerArcLen) * (PI.toFloat() / 2f)
                val arcCx = w - strokeInset - cornerR
                val arcCy = h - strokeInset - cornerR
                return Offset(arcCx + cornerR * cos(ang), arcCy + cornerR * sin(ang))
            }
            d -= cornerArcLen
            if (d < straightTopBottom) {
                return Offset(w - strokeInset - cornerR - d, h - strokeInset)
            }
            d -= straightTopBottom
            if (d < cornerArcLen) {
                val ang = PI.toFloat() / 2f + (d / cornerArcLen) * (PI.toFloat() / 2f)
                val arcCx = strokeInset + cornerR
                val arcCy = h - strokeInset - cornerR
                return Offset(arcCx + cornerR * cos(ang), arcCy + cornerR * sin(ang))
            }
            d -= cornerArcLen
            if (d < straightLeftRight) {
                return Offset(strokeInset, h - strokeInset - cornerR - d)
            }
            d -= straightLeftRight
            if (d < cornerArcLen) {
                val ang = PI.toFloat() + (d / cornerArcLen) * (PI.toFloat() / 2f)
                val arcCx = strokeInset + cornerR
                val arcCy = strokeInset + cornerR
                return Offset(arcCx + cornerR * cos(ang), arcCy + cornerR * sin(ang))
            }
            d -= cornerArcLen
            return Offset(strokeInset + cornerR + d, strokeInset)
        }

        // Clockwise Comet 1
        val comet1Pt = getPerimeterPoint(perimeterPhase)
        val cometColor1 = palette.first()
        drawCircle(
            color = cometColor1,
            radius = 18.dp.toPx() * (0.8f + 0.3f * clampedPulse),
            center = comet1Pt,
            alpha = (0.62f * clampedPulse * glowIntensity).coerceAtMost(0.90f)
        )
        drawCircle(
            color = Color.White,
            radius = 4.6.dp.toPx(),
            center = comet1Pt,
            alpha = 0.98f
        )
        for (step in 1..4) {
            val trailPt = getPerimeterPoint(perimeterPhase - step * 0.018f)
            val trailAlpha = ((0.52f - step * 0.10f) * clampedPulse * glowIntensity).coerceAtLeast(0.08f)
            drawCircle(
                color = cometColor1,
                radius = 11.dp.toPx() - step * 1.6.dp.toPx(),
                center = trailPt,
                alpha = trailAlpha
            )
        }

        // Counter-Clockwise Comet 2
        val comet2Pt = getPerimeterPoint(1f - perimeterPhase)
        val cometColor2 = palette.getOrElse(palette.size / 2) { palette.last() }
        drawCircle(
            color = cometColor2,
            radius = 18.dp.toPx() * (0.8f + 0.3f * clampedPulse),
            center = comet2Pt,
            alpha = (0.62f * clampedPulse * glowIntensity).coerceAtMost(0.90f)
        )
        drawCircle(
            color = Color.White,
            radius = 4.6.dp.toPx(),
            center = comet2Pt,
            alpha = 0.98f
        )
        for (step in 1..4) {
            val trailPt = getPerimeterPoint(1f - perimeterPhase + step * 0.018f)
            val trailAlpha = ((0.52f - step * 0.10f) * clampedPulse * glowIntensity).coerceAtLeast(0.08f)
            drawCircle(
                color = cometColor2,
                radius = 11.dp.toPx() - step * 1.6.dp.toPx(),
                center = trailPt,
                alpha = trailAlpha
            )
        }

        // 6. Corner Spark Flares on all 4 corners
        val sparkR = 4.5.dp.toPx() * (0.78f + 0.32f * clampedPulse.coerceAtMost(1.3f))
        val cornerCenters = listOf(
            Offset(strokeInset + cornerR * 0.72f, strokeInset + cornerR * 0.72f) to tlColor,
            Offset(w - strokeInset - cornerR * 0.72f, strokeInset + cornerR * 0.72f) to trColor,
            Offset(strokeInset + cornerR * 0.72f, h - strokeInset - cornerR * 0.72f) to blColor,
            Offset(w - strokeInset - cornerR * 0.72f, h - strokeInset - cornerR * 0.72f) to brColor
        )
        cornerCenters.forEach { (pt, col) ->
            drawCircle(color = col, radius = sparkR * 2.8f, center = pt, alpha = (0.48f * clampedPulse * glowIntensity).coerceAtMost(0.80f))
            drawCircle(color = Color.White, radius = sparkR, center = pt, alpha = 0.94f)
        }
    }
}

@Composable
private fun CarEditionBadge(
    badgeTitle: String,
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
                text = "$badgeTitle • $skinLabel",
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
