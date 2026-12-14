package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.compose.AsyncImage
import com.example.data.local.SportsCatalogRepository
import com.example.model.MatchStatus
import com.example.model.SportsMatchEntry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class MatchCenterTab(val label: String) {
    SCHEDULE("Overview"),
    STATS("Stats & Rules"),
    CARD("Lineup / Card")
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun SportsMatchCenterOverlay(
    match: SportsMatchEntry,
    resolvedBackdropUrl: String,
    nowMillis: Long,
    isSaved: Boolean,
    isResolvingMxStream: Boolean,
    mxStatusMessage: String?,
    initialLandscape: Boolean = false,
    onToggleSaved: () -> Unit,
    onPlayInMxLandscape: () -> Unit,
    onOpenOfficialPortal: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    var isLandscapeTheater by remember(match.id, initialLandscape) {
        mutableStateOf(initialLandscape)
    }

    BackHandler {
        if (isLandscapeTheater) {
            isLandscapeTheater = false
        } else {
            onClose()
        }
    }

    DisposableEffect(isLandscapeTheater) {
        val activity = context.findActivity()
        val window = activity?.window
        val controller = if (window != null) WindowCompat.getInsetsController(window, view) else null

        if (isLandscapeTheater) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }

        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    var activeTab by remember { mutableStateOf(MatchCenterTab.SCHEDULE) }
    val accent = Color(match.accentHex)
    val secondary = Color(match.secondaryHex)
    val backdropUrl = match.bannerImageUrl.ifBlank { resolvedBackdropUrl }

    // Full-screen opaque background BEFORE safeDrawingPadding so background never leaks at bottom
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg)
            .testTag("sports_match_center_overlay")
    ) {
        if (isLandscapeTheater) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Pane: Full Cinema Landscape Stage & Live Scoreboard HUD
                Column(
                    modifier = Modifier
                        .weight(1.12f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sports_match_center_close")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Sports Hub", tint = TextPrimary)
                        }
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = match.competition,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                color = ChampagneGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = match.venue,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isLandscapeTheater = false },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sports_theater_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FullscreenExit,
                                    contentDescription = "Exit landscape theater",
                                    tint = ChampagneGold
                                )
                            }
                            IconButton(
                                onClick = onToggleSaved,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sports_match_center_save")
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark match",
                                    tint = if (isSaved) ChampagneGold else TextSecondary
                                )
                            }
                        }
                    }

                    BroadcastHeroPosterCard(
                        match = match,
                        backdropUrl = backdropUrl,
                        nowMillis = nowMillis,
                        accent = accent,
                        secondary = secondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Right Pane: Real Official Platform Launcher + Live Info Tabs
                LazyColumn(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        BroadcasterDirectWatchGrid(
                            match = match,
                            isResolvingMxStream = isResolvingMxStream,
                            mxStatusMessage = mxStatusMessage,
                            onPlayInMxLandscape = onPlayInMxLandscape,
                            onOpenUrl = onOpenOfficialPortal,
                            onEnterLandscapeTheater = null
                        )
                    }

                    item {
                        MatchCenterTabBar(
                            activeTab = activeTab,
                            onSelectTab = { activeTab = it }
                        )
                    }

                    when (activeTab) {
                        MatchCenterTab.SCHEDULE -> {
                            items(match.commentary, key = { it.id }) { item ->
                                CommentaryUpdateCard(item = item)
                            }
                        }
                        MatchCenterTab.STATS -> item { MatchStatsSection(match = match, accent = accent, secondary = secondary) }
                        MatchCenterTab.CARD -> item { MatchLineupsSection(match = match, accent = accent, secondary = secondary) }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Minimal Editorial Top Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sports_match_center_close")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Sports Hub", tint = TextPrimary)
                        }
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = match.competition,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                color = ChampagneGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = match.venue,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isLandscapeTheater = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sports_theater_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Enter landscape theater",
                                    tint = ChampagneGold
                                )
                            }
                            IconButton(
                                onClick = onToggleSaved,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("sports_match_center_save")
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark match",
                                    tint = if (isSaved) ChampagneGold else TextSecondary
                                )
                            }
                        }
                    }
                }

                // Cinematic Hero Banner Card (Clean Matchup & Scoreboard)
                item {
                    BroadcastHeroPosterCard(
                        match = match,
                        backdropUrl = backdropUrl,
                        nowMillis = nowMillis,
                        accent = accent,
                        secondary = secondary
                    )
                }

                // Real Official Broadcast App + Landscape Theater Launcher
                item {
                    BroadcasterDirectWatchGrid(
                        match = match,
                        isResolvingMxStream = isResolvingMxStream,
                        mxStatusMessage = mxStatusMessage,
                        onPlayInMxLandscape = onPlayInMxLandscape,
                        onOpenUrl = onOpenOfficialPortal,
                        onEnterLandscapeTheater = { isLandscapeTheater = true }
                    )
                }

                // Segmented Tabs Bar
                item {
                    MatchCenterTabBar(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it }
                    )
                }

                when (activeTab) {
                    MatchCenterTab.SCHEDULE -> {
                        items(match.commentary, key = { it.id }) { item ->
                            CommentaryUpdateCard(item = item)
                        }
                    }
                    MatchCenterTab.STATS -> item { MatchStatsSection(match = match, accent = accent, secondary = secondary) }
                    MatchCenterTab.CARD -> item { MatchLineupsSection(match = match, accent = accent, secondary = secondary) }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun MatchCenterTabBar(
    activeTab: MatchCenterTab,
    onSelectTab: (MatchCenterTab) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF121622),
        border = BorderStroke(0.65.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MatchCenterTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    onClick = { onSelectTab(tab) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) ChampagneGold.copy(alpha = 0.16f) else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("sports_detail_tab_${tab.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = if (selected) ChampagneGold else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentaryUpdateCard(item: com.example.model.SportsCommentaryItem) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF121622),
        border = BorderStroke(
            0.65.dp,
            if (item.isHighlight) ChampagneGold.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.07f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(shape = RoundedCornerShape(8.dp), color = MidnightSurfaceHigh) {
                Text(
                    text = item.timestampLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    color = if (item.isHighlight) ChampagneGold else TextSecondary,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = item.headline,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                    color = TextPrimary
                )
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun BroadcastHeroPosterCard(
    match: SportsMatchEntry,
    backdropUrl: String,
    nowMillis: Long,
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    val isLive = match.status == MatchStatus.LIVE
    val hasDirectStream = !match.inAppStreamUrl.isNullOrBlank()
    val badgeText = when {
        isLive -> "LIVE NOW"
        hasDirectStream -> "STREAM READY"
        match.status == MatchStatus.UPCOMING -> SportsCatalogRepository.formatMatchCountdown(match.startEpochMillis, nowMillis)
        else -> "FINAL RESULT"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF10141F),
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.09f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (backdropUrl.startsWith("https://")) {
                AsyncImage(
                    model = backdropUrl,
                    contentDescription = match.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.32f)
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x88090C14), Color(0xF50A0E18))
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LivePulseBadge(
                        label = badgeText,
                        isLive = isLive,
                        isReplay = !isLive && hasDirectStream
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(12.dp))
                        Text(
                            text = match.startTimeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Centered VS Crests Stage
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        InternetTeamCrest(match.teamALogoUrl, match.teamAShort, accent, size = 56.dp)
                        Text(
                            text = match.teamAFull,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = match.teamAScore,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, fontSize = 13.sp),
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        InternetTeamCrest(match.teamBLogoUrl, match.teamBShort, secondary, size = 56.dp)
                        Text(
                            text = match.teamBFull,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = match.teamBScore,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            color = Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = match.statusTicker,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, fontSize = 12.sp),
                        color = ChampagneGold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                        Text(
                            text = match.surfaceOrFormatLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
