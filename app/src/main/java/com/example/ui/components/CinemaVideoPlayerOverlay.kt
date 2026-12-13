package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.CinemaPlayerLaunchData
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class MxAspectMode(val label: String, val resizeMode: Int) {
    FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    ZOOM("Zoom Crop", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    FILL("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    WIDE("Wide 16:9", AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH)
}

private enum class MxGraphicsTone(val label: String, val tintColor: Color) {
    STANDARD("Standard", Color.Transparent),
    CINEMA_CONTRAST("Cinema Dark", Color(0x18000818)),
    VIVID_WARM("Night Warm", Color(0x20FF8A00)),
    COOL_CRISP("Crisp Cool", Color(0x1400D4FF))
}

private enum class MxPlayerSheet {
    NONE,
    QUALITY_GRAPHICS,
    AUDIO_LANGUAGE,
    SUBTITLES,
    SPEED,
    EPISODES
}

private data class DetectedAudioTrackUi(
    val id: String,
    val label: String,
    val detail: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

private data class DetectedVideoTrackUi(
    val id: String,
    val label: String,
    val detail: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

private data class DetectedTextTrackUi(
    val id: String,
    val label: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun CinemaVideoPlayerOverlay(
    launchData: CinemaPlayerLaunchData,
    onClose: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = remember(context) { context.findActivity() }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var currentEpisodeIndex by remember(launchData) {
        mutableIntStateOf(launchData.initialEpisodeIndex.coerceIn(0, (launchData.episodes.size - 1).coerceAtLeast(0)))
    }
    val currentEpisode = launchData.episodes.getOrNull(currentEpisodeIndex) ?: launchData.episodes.firstOrNull()
    val variants = currentEpisode?.variants.orEmpty()
    var activeVariantIndex by remember(currentEpisodeIndex, launchData) { mutableIntStateOf(0) }
    val activeVariant = variants.getOrNull(activeVariantIndex) ?: variants.firstOrNull()

    var isControlsVisible by remember { mutableStateOf(true) }
    var isScreenLocked by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var bufferedMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }

    var aspectMode by remember { mutableStateOf(MxAspectMode.FIT) }
    var graphicsTone by remember { mutableStateOf(MxGraphicsTone.STANDARD) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    val configuration = LocalConfiguration.current
    val isDeviceCurrentlyLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    var isLandscape by remember { mutableStateOf(isDeviceCurrentlyLandscape) }

    LaunchedEffect(isDeviceCurrentlyLandscape) {
        isLandscape = isDeviceCurrentlyLandscape
    }

    var activeSheet by remember { mutableStateOf(MxPlayerSheet.NONE) }
    var lastTapResetToken by remember { mutableIntStateOf(0) }
    var doubleTapFeedbackText by remember { mutableStateOf<String?>(null) }

    val toggleOrientation: () -> Unit = {
        val nextLandscape = !isLandscape
        isLandscape = nextLandscape
        activity?.requestedOrientation = if (nextLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        doubleTapFeedbackText = if (nextLandscape) "Landscape Fullscreen" else "Portrait Mode"
        lastTapResetToken++
    }

    // Track lists extracted from Media3 ExoPlayer
    var audioTracks by remember { mutableStateOf<List<DetectedAudioTrackUi>>(emptyList()) }
    var embeddedVideoTracks by remember { mutableStateOf<List<DetectedVideoTrackUi>>(emptyList()) }
    var textTracks by remember { mutableStateOf<List<DetectedTextTrackUi>>(emptyList()) }
    var isSubtitlesDisabled by remember { mutableStateOf(false) }
    var isAudioMuted by remember { mutableStateOf(false) }

    // MX Gesture HUD indicators
    var gestureHudLabel by remember { mutableStateOf<String?>(null) }
    var gestureHudProgress by remember { mutableFloatStateOf(0f) }
    var gestureIsBrightness by remember { mutableStateOf(false) }
    var gestureSeekPreviewText by remember { mutableStateOf<String?>(null) }

    var brightnessLevel by remember {
        val current = activity?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0.05f..1f) current else 0.65f)
    }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    // Helper to build MediaItem with Archive subtitles attached
    fun buildMediaItem(streamUrl: String): MediaItem {
        val subtitleConfigs = launchData.subtitles.map { sub ->
            MediaItem.SubtitleConfiguration.Builder(Uri.parse(sub.subtitleUrl))
                .setMimeType(sub.mimeType)
                .setLanguage(sub.languageCode)
                .setLabel(sub.label)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
        }
        return MediaItem.Builder()
            .setUri(streamUrl)
            .setSubtitleConfigurations(subtitleConfigs)
            .build()
    }

    // Load / switch media when episode or quality variant changes
    var pendingSeekRestoreMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(activeVariant?.streamUrl) {
        val url = activeVariant?.streamUrl ?: return@LaunchedEffect
        playbackError = null
        isBuffering = true
        val restorePos = pendingSeekRestoreMs
        pendingSeekRestoreMs = 0L
        exoPlayer.setMediaItem(buildMediaItem(url), restorePos)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Keep screen on + immersive bars + orientation restore on exit
    DisposableEffect(activity, view) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = activity?.let { WindowCompat.getInsetsController(it.window, view) }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
            exoPlayer.release()
        }
    }

    // Listen to ExoPlayer events & track groups
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playbackError = error.localizedMessage
                    ?: "Stream codec ya network error — doosri quality ya browser mode try karein."
            }

            override fun onTracksChanged(tracks: Tracks) {
                val parsedAudio = mutableListOf<DetectedAudioTrackUi>()
                val parsedVideo = mutableListOf<DetectedVideoTrackUi>()
                val parsedText = mutableListOf<DetectedTextTrackUi>()

                tracks.groups.forEachIndexed { gIdx, group ->
                    when (group.type) {
                        C.TRACK_TYPE_AUDIO -> {
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val langName = fmt.language?.let {
                                    Locale.forLanguageTag(it).displayLanguage.takeIf { d -> d.isNotBlank() }
                                } ?: fmt.label?.takeIf { it.isNotBlank() } ?: "Audio Track ${parsedAudio.size + 1}"
                                val ch = if (fmt.channelCount > 0) "${fmt.channelCount}ch" else ""
                                val br = if (fmt.bitrate > 0) "${fmt.bitrate / 1000} kbps" else ""
                                val detail = listOf(ch, br, fmt.sampleMimeType?.substringAfter('/'))
                                    .filter { !it.isNullOrBlank() }
                                    .joinToString(" • ")
                                parsedAudio += DetectedAudioTrackUi(
                                    id = "a_${gIdx}_$tIdx",
                                    label = langName.replaceFirstChar { it.uppercase() },
                                    detail = detail.ifBlank { "Standard Stereo" },
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            }
                        }

                        C.TRACK_TYPE_VIDEO -> {
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val res = if (fmt.height > 0) "${fmt.height}p" else "Video ${parsedVideo.size + 1}"
                                val br = if (fmt.bitrate > 0) "${fmt.bitrate / 1000} kbps" else ""
                                parsedVideo += DetectedVideoTrackUi(
                                    id = "v_${gIdx}_$tIdx",
                                    label = res,
                                    detail = listOf("${fmt.width}x${fmt.height}".takeIf { fmt.width > 0 }, br)
                                        .filterNotNull()
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            }
                        }

                        C.TRACK_TYPE_TEXT -> {
                            for (tIdx in 0 until group.length) {
                                val fmt = group.getTrackFormat(tIdx)
                                val label = fmt.label?.takeIf { it.isNotBlank() }
                                    ?: fmt.language?.let {
                                        Locale.forLanguageTag(it).displayLanguage.takeIf { d -> d.isNotBlank() }
                                    }
                                    ?: "Subtitles ${parsedText.size + 1}"
                                parsedText += DetectedTextTrackUi(
                                    id = "t_${gIdx}_$tIdx",
                                    label = label,
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            }
                        }
                    }
                }
                audioTracks = parsedAudio
                embeddedVideoTracks = parsedVideo
                textTracks = parsedText
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // Periodic progress updater
    LaunchedEffect(exoPlayer) {
        while (true) {
            if (!isScrubbing) {
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                bufferedMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration
                if (dur > 0L) durationMs = dur
            }
            delay(350L)
        }
    }

    // Auto-hide controls after 4 seconds while playing
    LaunchedEffect(isControlsVisible, isPlaying, activeSheet, lastTapResetToken) {
        if (isControlsVisible && isPlaying && activeSheet == MxPlayerSheet.NONE) {
            delay(4_200L)
            isControlsVisible = false
        }
    }

    // Auto-clear gesture HUD pills
    LaunchedEffect(gestureHudLabel) {
        if (gestureHudLabel != null) {
            delay(1_100L)
            gestureHudLabel = null
        }
    }
    LaunchedEffect(doubleTapFeedbackText) {
        if (doubleTapFeedbackText != null) {
            delay(800L)
            doubleTapFeedbackText = null
        }
    }

    BackHandler {
        when {
            activeSheet != MxPlayerSheet.NONE -> activeSheet = MxPlayerSheet.NONE
            isScreenLocked -> isScreenLocked = false
            isLandscape -> {
                isLandscape = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                doubleTapFeedbackText = "Portrait Mode"
            }
            else -> {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                onClose()
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("mx_cinema_player_overlay")
    ) {
        val playerWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val playerHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // 1. ExoPlayer Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    resizeMode = aspectMode.resizeMode
                }
            },
            update = { pv ->
                pv.player = exoPlayer
                pv.resizeMode = aspectMode.resizeMode
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Picture / Graphics Color Tone Layer
        if (graphicsTone.tintColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(graphicsTone.tintColor)
            )
        }

        // 3. MX Player Gesture Layer (Brightness left, Volume right, Seek horizontal, Double-tap +-10s)
        var horizontalDragActive by remember { mutableStateOf(false) }
        var verticalDragMode by remember { mutableIntStateOf(0) } // 1 = brightness, 2 = volume
        var accumulatedSeekDeltaMs by remember { mutableLongStateOf(0L) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isScreenLocked, playerWidthPx, playerHeightPx, durationMs) {
                    detectTapGestures(
                        onTap = {
                            if (activeSheet != MxPlayerSheet.NONE) {
                                activeSheet = MxPlayerSheet.NONE
                            } else {
                                isControlsVisible = !isControlsVisible
                                lastTapResetToken++
                            }
                        },
                        onDoubleTap = { offset ->
                            if (isScreenLocked) return@detectTapGestures
                            val relX = offset.x / playerWidthPx
                            when {
                                relX < 0.35f -> {
                                    val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                    exoPlayer.seekTo(target)
                                    positionMs = target
                                    doubleTapFeedbackText = "-10s Rewind"
                                }
                                relX > 0.65f -> {
                                    val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                    val target = if (maxDur > 0L) {
                                        (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                    } else {
                                        exoPlayer.currentPosition + 10_000L
                                    }
                                    exoPlayer.seekTo(target)
                                    positionMs = target
                                    doubleTapFeedbackText = "+10s Forward"
                                }
                                else -> {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                }
                            }
                            lastTapResetToken++
                        }
                    )
                }
                .pointerInput(isScreenLocked, playerWidthPx, playerHeightPx, durationMs) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            if (isScreenLocked || activeSheet != MxPlayerSheet.NONE) return@detectDragGestures
                            horizontalDragActive = false
                            verticalDragMode = if (startOffset.x < playerWidthPx * 0.5f) 1 else 2
                            accumulatedSeekDeltaMs = 0L
                        },
                        onDrag = { change, dragAmount ->
                            if (isScreenLocked || activeSheet != MxPlayerSheet.NONE) return@detectDragGestures
                            change.consume()

                            if (!horizontalDragActive && abs(dragAmount.x) > abs(dragAmount.y) * 1.35f && abs(dragAmount.x) > 4f) {
                                horizontalDragActive = true
                                verticalDragMode = 0
                            }

                            if (horizontalDragActive) {
                                val deltaMs = ((dragAmount.x / playerWidthPx) * 90_000f).toLong()
                                accumulatedSeekDeltaMs += deltaMs
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val basePos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                val previewTarget = if (maxDur > 0L) {
                                    (basePos + accumulatedSeekDeltaMs).coerceIn(0L, maxDur)
                                } else {
                                    (basePos + accumulatedSeekDeltaMs).coerceAtLeast(0L)
                                }
                                val sign = if (accumulatedSeekDeltaMs >= 0) "+" else "-"
                                gestureSeekPreviewText = "${formatPlayerTime(previewTarget)}  ($sign${formatPlayerTime(abs(accumulatedSeekDeltaMs))})"
                            } else if (verticalDragMode == 1) {
                                val delta = -dragAmount.y / (playerHeightPx * 0.65f)
                                brightnessLevel = (brightnessLevel + delta).coerceIn(0.05f, 1.0f)
                                activity?.window?.let { win ->
                                    val lp = win.attributes
                                    lp.screenBrightness = brightnessLevel
                                    win.attributes = lp
                                }
                                gestureIsBrightness = true
                                gestureHudProgress = brightnessLevel
                                gestureHudLabel = "Brightness ${(brightnessLevel * 100).roundToInt()}%"
                            } else if (verticalDragMode == 2) {
                                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                                val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                val deltaSteps = ((-dragAmount.y / (playerHeightPx * 0.55f)) * maxVol).roundToInt()
                                val nextVol = (curVol + deltaSteps).coerceIn(0, maxVol)
                                if (deltaSteps != 0) {
                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol, 0)
                                }
                                val pct = ((nextVol.toFloat() / maxVol.toFloat()) * 100f).roundToInt()
                                gestureIsBrightness = false
                                gestureHudProgress = nextVol.toFloat() / maxVol.toFloat()
                                gestureHudLabel = "Volume $pct%"
                            }
                        },
                        onDragEnd = {
                            if (horizontalDragActive && accumulatedSeekDeltaMs != 0L) {
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val basePos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                val finalTarget = if (maxDur > 0L) {
                                    (basePos + accumulatedSeekDeltaMs).coerceIn(0L, maxDur)
                                } else {
                                    (basePos + accumulatedSeekDeltaMs).coerceAtLeast(0L)
                                }
                                exoPlayer.seekTo(finalTarget)
                                positionMs = finalTarget
                            }
                            horizontalDragActive = false
                            verticalDragMode = 0
                            accumulatedSeekDeltaMs = 0L
                            gestureSeekPreviewText = null
                        },
                        onDragCancel = {
                            horizontalDragActive = false
                            verticalDragMode = 0
                            accumulatedSeekDeltaMs = 0L
                            gestureSeekPreviewText = null
                        }
                    )
                }
        )

        // 4. Gesture HUD Overlays (Brightness / Volume / Seek / Double-Tap)
        gestureHudLabel?.let { label ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xCC0A1020),
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (gestureIsBrightness) Icons.Rounded.BrightnessHigh else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (gestureIsBrightness) OfficialGold else ElectricCyan
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(MidnightSurfaceHigh)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(gestureHudProgress.coerceIn(0f, 1f))
                                    .background(if (gestureIsBrightness) OfficialGold else ElectricCyan)
                            )
                        }
                    }
                }
            }
        }

        gestureSeekPreviewText?.let { preview ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xDD080E1E),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }

        doubleTapFeedbackText?.let { feedback ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xCC080E1E),
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 74.dp)
            ) {
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = OfficialGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // 5. Buffering / Error Center Status
        if (isBuffering && playbackError == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(color = OfficialGold, strokeWidth = 3.dp)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xAA050914)
                ) {
                    Text(
                        text = "Streaming Online • ${activeVariant?.label ?: "HD"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        playbackError?.let { err ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xF00B1122),
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 380.dp)
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Stream Playback Issue",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = OfficialGold
                    )
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                playbackError = null
                                isBuffering = true
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OfficialGold,
                                contentColor = TextOnAccent
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                        OutlinedButton(
                            onClick = { onOpenInBrowser(launchData.archiveDetailsUrl) },
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Browser", color = ElectricCyan)
                        }
                    }
                }
            }
        }

        // 6. Locked Screen Floating Unlock Button
        AnimatedVisibility(
            visible = isScreenLocked && isControlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .safeDrawingPadding()
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xCC0A1020),
                border = BorderStroke(1.dp, OfficialGold),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { isScreenLocked = false }
                    .testTag("mx_unlock_screen_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = "Unlock screen", tint = OfficialGold)
                    Text("Unlock", color = OfficialGold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 7. Full MX Player Top + Center + Bottom HUD Controls
        AnimatedVisibility(
            visible = !isScreenLocked && isControlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Gradient Bar
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xDD040814), Color.Transparent)
                            )
                        )
                        .safeDrawingPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                onClose()
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mx_player_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Close video player",
                                tint = TextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (launchData.episodes.size > 1 && currentEpisode != null) {
                                    "${launchData.title} • ${currentEpisode.title}"
                                } else {
                                    launchData.title
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(launchData.subtitleMeta)
                                    activeVariant?.let { append(" • ${it.label}") }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // MX Feature Pills in Top Bar
                        if (launchData.episodes.size > 1) {
                            MxHudChipButton(
                                icon = Icons.Rounded.List,
                                label = "Ep ${currentEpisodeIndex + 1}/${launchData.episodes.size}",
                                tint = OfficialGold,
                                onClick = { activeSheet = MxPlayerSheet.EPISODES },
                                testTag = "mx_episodes_btn"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        MxHudChipButton(
                            icon = Icons.Rounded.HighQuality,
                            label = activeVariant?.label ?: "Graphics",
                            tint = OfficialGold,
                            onClick = { activeSheet = MxPlayerSheet.QUALITY_GRAPHICS },
                            testTag = "mx_graphics_btn"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MxHudChipButton(
                            icon = Icons.Rounded.Language,
                            label = "Audio",
                            tint = ElectricCyan,
                            onClick = { activeSheet = MxPlayerSheet.AUDIO_LANGUAGE },
                            testTag = "mx_audio_language_btn"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MxHudChipButton(
                            icon = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            label = if (isLandscape) "Portrait" else "Landscape",
                            tint = OfficialGold,
                            onClick = toggleOrientation,
                            testTag = "mx_top_rotate_btn"
                        )
                    }
                }

                // Center Play/Pause + Rewind/Forward + Next/Prev Episode
                if (!isBuffering || playbackError == null) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        if (launchData.episodes.size > 1) {
                            IconButton(
                                onClick = {
                                    if (currentEpisodeIndex > 0) {
                                        currentEpisodeIndex--
                                        activeVariantIndex = 0
                                    }
                                },
                                enabled = currentEpisodeIndex > 0,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x99050914))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous episode",
                                    tint = if (currentEpisodeIndex > 0) TextPrimary else TextMuted
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                positionMs = target
                                lastTapResetToken++
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0x99050914))
                                .testTag("mx_rewind_10_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = TextPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = OfficialGold,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    lastTapResetToken++
                                }
                                .testTag("mx_play_pause_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = TextOnAccent,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val target = if (maxDur > 0L) {
                                    (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                                } else {
                                    exoPlayer.currentPosition + 10_000L
                                }
                                exoPlayer.seekTo(target)
                                positionMs = target
                                lastTapResetToken++
                            },
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0x99050914))
                                .testTag("mx_forward_10_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = TextPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        if (launchData.episodes.size > 1) {
                            IconButton(
                                onClick = {
                                    if (currentEpisodeIndex < launchData.episodes.lastIndex) {
                                        currentEpisodeIndex++
                                        activeVariantIndex = 0
                                    }
                                },
                                enabled = currentEpisodeIndex < launchData.episodes.lastIndex,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x99050914))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next episode",
                                    tint = if (currentEpisodeIndex < launchData.episodes.lastIndex) TextPrimary else TextMuted
                                )
                            }
                        }
                    }
                }

                // Bottom Seek Bar + MX Pro Toolbar
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xEE040814))
                            )
                        )
                        .safeDrawingPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val displayedPos = if (isScrubbing) scrubPositionMs else positionMs
                    val safeMax = durationMs.coerceAtLeast(1L)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatPlayerTime(displayedPos),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                        Slider(
                            value = (displayedPos.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { frac ->
                                isScrubbing = true
                                scrubPositionMs = (frac * safeMax).toLong()
                                lastTapResetToken++
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(scrubPositionMs)
                                positionMs = scrubPositionMs
                                isScrubbing = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = OfficialGold,
                                activeTrackColor = OfficialGold,
                                inactiveTrackColor = TextMuted.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mx_seek_slider")
                        )
                        Text(
                            text = if (durationMs > 0L) formatPlayerTime(durationMs) else "--:--",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { isScreenLocked = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mx_lock_screen_btn")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Lock screen", tint = TextPrimary)
                        }

                        IconButton(
                            onClick = {
                                isAudioMuted = !isAudioMuted
                                exoPlayer.volume = if (isAudioMuted) 0f else 1f
                                lastTapResetToken++
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isAudioMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeDown,
                                contentDescription = if (isAudioMuted) "Unmute" else "Mute",
                                tint = if (isAudioMuted) OfficialGold else TextPrimary
                            )
                        }

                        MxHudChipButton(
                            icon = Icons.Rounded.Speed,
                            label = "${playbackSpeed}x",
                            tint = if (playbackSpeed != 1.0f) OfficialGold else TextPrimary,
                            onClick = { activeSheet = MxPlayerSheet.SPEED },
                            testTag = "mx_speed_btn"
                        )

                        MxHudChipButton(
                            icon = if (isSubtitlesDisabled) Icons.Rounded.ClosedCaptionDisabled else Icons.Rounded.ClosedCaption,
                            label = "CC",
                            tint = if (!isSubtitlesDisabled && textTracks.isNotEmpty()) VerifiedGreen else TextPrimary,
                            onClick = { activeSheet = MxPlayerSheet.SUBTITLES },
                            testTag = "mx_subtitles_btn"
                        )

                        MxHudChipButton(
                            icon = Icons.Rounded.AspectRatio,
                            label = aspectMode.label,
                            tint = ElectricCyan,
                            onClick = {
                                val nextOrd = (aspectMode.ordinal + 1) % MxAspectMode.entries.size
                                aspectMode = MxAspectMode.entries[nextOrd]
                                lastTapResetToken++
                            },
                            testTag = "mx_aspect_btn"
                        )

                        IconButton(
                            onClick = toggleOrientation,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mx_rotate_btn")
                        ) {
                            Icon(
                                imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = if (isLandscape) "Exit landscape mode" else "Watch in landscape mode",
                                tint = OfficialGold
                            )
                        }
                    }
                }
            }
        }

        // 8. In-Player MX Feature Sheets (Quality & Graphics / Audio Language / Subtitles / Speed / Episodes)
        if (activeSheet != MxPlayerSheet.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { activeSheet = MxPlayerSheet.NONE },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .safeDrawingPadding()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeSheet) {
                            MxPlayerSheet.QUALITY_GRAPHICS -> {
                                QualityAndGraphicsSheetContent(
                                    variants = variants,
                                    activeVariantIndex = activeVariantIndex,
                                    embeddedVideoTracks = embeddedVideoTracks,
                                    graphicsTone = graphicsTone,
                                    aspectMode = aspectMode,
                                    onSelectVariant = { idx ->
                                        if (idx != activeVariantIndex && idx in variants.indices) {
                                            pendingSeekRestoreMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                            activeVariantIndex = idx
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectEmbeddedVideoTrack = { track ->
                                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                                        if (group != null) {
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                                                )
                                                .build()
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectGraphicsTone = { graphicsTone = it },
                                    onSelectAspect = { aspectMode = it },
                                    onDownloadActiveVariant = {
                                        activeVariant?.streamUrl?.let(onOpenInBrowser)
                                    }
                                )
                            }

                            MxPlayerSheet.AUDIO_LANGUAGE -> {
                                AudioLanguageSheetContent(
                                    audioTracks = audioTracks,
                                    isMuted = isAudioMuted,
                                    onToggleMute = {
                                        isAudioMuted = !isAudioMuted
                                        exoPlayer.volume = if (isAudioMuted) 0f else 1f
                                    },
                                    onSelectAutoLanguage = {
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                            .buildUpon()
                                            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                                            .build()
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectPreferredLanguageCode = { code ->
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                            .buildUpon()
                                            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                                            .setPreferredAudioLanguage(code)
                                            .build()
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectAudioTrack = { track ->
                                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                                        if (group != null) {
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                                                )
                                                .build()
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.SUBTITLES -> {
                                SubtitlesSheetContent(
                                    textTracks = textTracks,
                                    isSubtitlesDisabled = isSubtitlesDisabled,
                                    onDisableSubtitles = {
                                        isSubtitlesDisabled = true
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                            .buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                            .build()
                                        activeSheet = MxPlayerSheet.NONE
                                    },
                                    onSelectSubtitleTrack = { track ->
                                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                                        if (group != null) {
                                            isSubtitlesDisabled = false
                                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                                .buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                                                )
                                                .build()
                                        }
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.SPEED -> {
                                SpeedSheetContent(
                                    currentSpeed = playbackSpeed,
                                    onSelectSpeed = { speed ->
                                        playbackSpeed = speed
                                        exoPlayer.playbackParameters = PlaybackParameters(speed)
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.EPISODES -> {
                                EpisodesSheetContent(
                                    launchData = launchData,
                                    currentEpisodeIndex = currentEpisodeIndex,
                                    onSelectEpisode = { idx ->
                                        currentEpisodeIndex = idx
                                        activeVariantIndex = 0
                                        activeSheet = MxPlayerSheet.NONE
                                    }
                                )
                            }

                            MxPlayerSheet.NONE -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MxHudChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xAA070D1D),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.5f)),
        modifier = Modifier
            .height(40.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QualityAndGraphicsSheetContent(
    variants: List<com.example.model.StreamQualityVariant>,
    activeVariantIndex: Int,
    embeddedVideoTracks: List<DetectedVideoTrackUi>,
    graphicsTone: MxGraphicsTone,
    aspectMode: MxAspectMode,
    onSelectVariant: (Int) -> Unit,
    onSelectEmbeddedVideoTrack: (DetectedVideoTrackUi) -> Unit,
    onSelectGraphicsTone: (MxGraphicsTone) -> Unit,
    onSelectAspect: (MxAspectMode) -> Unit,
    onDownloadActiveVariant: () -> Unit
) {
    Text(
        text = "Graphics, Video Quality & Screen Fit",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )

    if (variants.isNotEmpty()) {
        Text("Stream Resolution (Switch Without Losing Spot)", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            variants.forEachIndexed { idx, variant ->
                val selected = idx == activeVariantIndex
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectVariant(idx) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = listOfNotNull(variant.label, variant.sizeLabel).joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) OfficialGold else TextPrimary
                        )
                    }
                }
            }
        }
    }

    if (embeddedVideoTracks.size > 1) {
        Text("Embedded Video Tracks", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            embeddedVideoTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (track.isSelected) ElectricCyanContainer else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (track.isSelected) ElectricCyan else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectEmbeddedVideoTrack(track) }
                ) {
                    Text(
                        text = "${track.label} (${track.detail})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (track.isSelected) ElectricCyan else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    Text("Picture Tone / Graphics Filter", style = MaterialTheme.typography.labelMedium, color = OfficialGold)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MxGraphicsTone.entries.forEach { tone ->
            val selected = graphicsTone == tone
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectGraphicsTone(tone) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = if (selected) OfficialGold else TextSecondary, modifier = Modifier.size(14.dp))
                    Text(
                        text = tone.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) OfficialGold else TextPrimary
                    )
                }
            }
        }
    }

    Text("Screen Aspect Ratio", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MxAspectMode.entries.forEach { mode ->
            val selected = aspectMode == mode
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectAspect(mode) }
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) ElectricCyan else TextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }

    OutlinedButton(
        onClick = onDownloadActiveVariant,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Icon(Icons.Rounded.Download, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Optional: Download Current Video File", color = VerifiedGreen)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AudioLanguageSheetContent(
    audioTracks: List<DetectedAudioTrackUi>,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectAutoLanguage: () -> Unit,
    onSelectPreferredLanguageCode: (String) -> Unit,
    onSelectAudioTrack: (DetectedAudioTrackUi) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Audio Track & Language",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        OutlinedButton(onClick = onToggleMute, modifier = Modifier.height(40.dp)) {
            Text(if (isMuted) "Unmute Audio" else "Mute", color = OfficialGold)
        }
    }

    if (audioTracks.isEmpty()) {
        Text(
            text = "Default single audio track active (multi-audio tracks appear automatically for dual-audio files).",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            audioTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (track.isSelected) ElectricCyanContainer else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (track.isSelected) ElectricCyan else MidnightBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectAudioTrack(track) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = track.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (track.isSelected) ElectricCyan else TextPrimary
                            )
                            Text(
                                text = track.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        if (track.isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ElectricCyan)
                        }
                    }
                }
            }
        }
    }

    Text("Preferred Audio Language Priority", style = MaterialTheme.typography.labelMedium, color = OfficialGold)
    val preferredOptions = listOf(
        "Auto" to null,
        "Hindi" to "hi",
        "English" to "en",
        "Tamil" to "ta",
        "Telugu" to "te",
        "Malayalam" to "ml"
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        preferredOptions.forEach { (label, code) ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MidnightSurfaceHigh,
                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (code == null) onSelectAutoLanguage() else onSelectPreferredLanguageCode(code)
                    }
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = OfficialGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun SubtitlesSheetContent(
    textTracks: List<DetectedTextTrackUi>,
    isSubtitlesDisabled: Boolean,
    onDisableSubtitles: () -> Unit,
    onSelectSubtitleTrack: (DetectedTextTrackUi) -> Unit
) {
    Text(
        text = "Subtitles / Closed Captions",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSubtitlesDisabled) OfficialGoldBg else MidnightSurfaceHigh,
        border = BorderStroke(1.dp, if (isSubtitlesDisabled) OfficialGold else MidnightBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onDisableSubtitles)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Off (Disable Subtitles)", color = if (isSubtitlesDisabled) OfficialGold else TextPrimary)
            if (isSubtitlesDisabled) Icon(Icons.Rounded.Check, contentDescription = null, tint = OfficialGold)
        }
    }

    if (textTracks.isEmpty()) {
        Text(
            text = "No separate SRT/VTT subtitle track found for this archive stream.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    } else {
        textTracks.forEach { track ->
            val selected = !isSubtitlesDisabled && track.isSelected
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectSubtitleTrack(track) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(track.label, color = if (selected) ElectricCyan else TextPrimary)
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = ElectricCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeedSheetContent(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit
) {
    Text(
        text = "Playback Speed",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        speeds.forEach { speed ->
            val selected = abs(currentSpeed - speed) < 0.01f
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectSpeed(speed) }
            ) {
                Text(
                    text = if (speed == 1.0f) "1.0x (Normal)" else "${speed}x",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) OfficialGold else TextPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun EpisodesSheetContent(
    launchData: CinemaPlayerLaunchData,
    currentEpisodeIndex: Int,
    onSelectEpisode: (Int) -> Unit
) {
    Text(
        text = "${launchData.title} • Episodes (${launchData.episodes.size})",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )
    LazyColumn(
        modifier = Modifier.height(260.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(launchData.episodes) { idx, ep ->
            val selected = idx == currentEpisodeIndex
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectEpisode(idx) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ep ${idx + 1}: ${ep.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) OfficialGold else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ep.durationLabel?.let { dur ->
                            Text(
                                text = dur,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Playing", tint = OfficialGold)
                    }
                }
            }
        }
    }
}

private fun formatPlayerTime(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return if (hrs > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
