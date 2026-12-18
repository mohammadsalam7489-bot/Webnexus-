package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.SportsCatalogRepository
import com.example.data.network.LiveSportsNetworkService
import com.example.model.MatchStatus
import com.example.model.SportsDiscipline
import com.example.model.SportsMatchEntry
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ChristmasSnow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay

private val PitchBlackBg = Color(0xFF06070A)
private val DaznSurface = Color(0xFF101218)
private val DaznGold = Color(0xFFF3D42C)

@Composable
fun LivePulseBadge(
    label: String,
    isLive: Boolean,
    isReplay: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_dot_pulse")
    val alpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val liveCrimson = Color(0xFFFF2E4C)
    val bg = when {
        isLive -> Color(0x30FF2E4C)
        isReplay -> Color(0x2224E38B)
        else -> Color(0xFF1B1E28)
    }
    val fg = when {
        isLive -> liveCrimson
        isReplay -> VerifiedGreen
        else -> Color.White
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(0.6.dp, if (isLive) liveCrimson.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            when {
                isLive -> Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(fg.copy(alpha = alpha))
                )
                isReplay -> Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(11.dp)
                )
                else -> Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = DaznGold,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = fg,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun disciplineIcon(discipline: SportsDiscipline) = when (discipline) {
    SportsDiscipline.CRICKET -> Icons.Rounded.SportsCricket
    SportsDiscipline.UFC -> Icons.Rounded.SportsMma
}

@Composable
fun InternetTeamCrest(
    imageUrl: String,
    fallbackCode: String,
    accent: Color,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF181B24))
            .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = fallbackCode.take(3),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 10.sp
            ),
            color = accent
        )
        if (imageUrl.startsWith("https://")) {
            AsyncImage(
                model = imageUrl,
                contentDescription = fallbackCode,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun SportsHeroCarousel(
    heroMatches: List<SportsMatchEntry>,
    resolvedImages: Map<String, String>,
    nowMillis: Long,
    onWatchClick: (SportsMatchEntry) -> Unit,
    onOpenDetails: (SportsMatchEntry) -> Unit = onWatchClick,
    modifier: Modifier = Modifier
) {
    if (heroMatches.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { heroMatches.size })

    LaunchedEffect(pagerState, heroMatches.size) {
        while (heroMatches.size > 1) {
            delay(5_200L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % heroMatches.size
                pagerState.animateScrollToPage(
                    page = next,
                    animationSpec = tween(durationMillis = 520)
                )
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 0.dp),
            pageSpacing = 12.dp
        ) { page ->
            val match = heroMatches[page]
            val isUfc = match.discipline == SportsDiscipline.UFC
            val backdropUrl = match.bannerImageUrl.ifBlank { resolvedImages[match.id].orEmpty() }
            val hasDirectPlayable = !match.inAppStreamUrl.isNullOrBlank()
            val isLive = match.status == MatchStatus.LIVE
            val platform = LiveSportsNetworkService.resolveRealPlatformForMatch(match)
            val dateOrCountdown = when {
                isLive -> "LIVE NOW"
                hasDirectPlayable -> "STREAM READY"
                match.status == MatchStatus.UPCOMING -> SportsCatalogRepository.formatMatchCountdown(match.startEpochMillis, nowMillis)
                else -> "FINAL RESULT"
            }

            Surface(
                onClick = { onOpenDetails(match) },
                shape = RoundedCornerShape(22.dp),
                color = PitchBlackBg,
                border = BorderStroke(
                    1.15.dp,
                    Brush.linearGradient(
                        listOf(
                            ChristmasCrimson.copy(alpha = if (isLive) 0.9f else 0.65f),
                            ChristmasGold.copy(alpha = 0.7f),
                            ChristmasPine.copy(alpha = 0.65f)
                        )
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // DAZN-Style Full-Bleed Split Face-Off Hero Visual Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(215.dp)
                            .background(PitchBlackBg)
                    ) {
                        // Stadium / Arena Backdrop Texture
                        if (backdropUrl.startsWith("https://")) {
                            AsyncImage(
                                model = backdropUrl,
                                contentDescription = match.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(0.45f)
                            )
                        }

                        // Dramatic Dual Rim-Light Glows (DAZN Fire vs Ice)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            if (isUfc) Color(0x66FF2E4C) else Color(0x552CE6FF),
                                            Color(0x33D97706),
                                            if (isUfc) Color(0x662CE6FF) else Color(0x55E7C274)
                                        )
                                    )
                                )
                        )

                        // Large Left & Right Athlete / Crest Face-Off Portraits
                        val leftIsHeadshot = match.teamALogoUrl.contains("/headshots/", ignoreCase = true)
                        val rightIsHeadshot = match.teamBLogoUrl.contains("/headshots/", ignoreCase = true)

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(195.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (leftIsHeadshot) {
                                    AsyncImage(
                                        model = match.teamALogoUrl,
                                        contentDescription = match.teamAFull,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    InternetTeamCrest(
                                        imageUrl = match.teamALogoUrl,
                                        fallbackCode = match.teamAShort,
                                        accent = ChampagneGold,
                                        size = 94.dp,
                                        modifier = Modifier.padding(bottom = 26.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(195.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                if (rightIsHeadshot) {
                                    AsyncImage(
                                        model = match.teamBLogoUrl,
                                        contentDescription = match.teamBFull,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    InternetTeamCrest(
                                        imageUrl = match.teamBLogoUrl,
                                        fallbackCode = match.teamBShort,
                                        accent = Color.White,
                                        size = 94.dp,
                                        modifier = Modifier.padding(bottom = 26.dp)
                                    )
                                }
                            }
                        }

                        // Seamless Pitch-Black Bottom Scrim Gradient (just like DAZN poster fade)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color(0x3306070A),
                                            0.55f to Color(0x6606070A),
                                            0.88f to Color(0xEE06070A),
                                            1.0f to PitchBlackBg
                                        )
                                    )
                                )
                        )

                        ChristmasSnowCapRim(
                            height = 5.dp,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )

                        // Top Corner Platform & Status Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SantaHatSticker(size = 20.dp, tiltDegrees = -14f)
                                LivePulseBadge(
                                    label = dateOrCountdown,
                                    isLive = isLive,
                                    isReplay = !isLive && hasDirectPlayable
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HollyMistletoeSticker(size = 18.dp)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (platform.isFree) DaznGold else Color(0xCC161922)
                                ) {
                                    Text(
                                        text = platform.badge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp
                                        ),
                                        color = if (platform.isFree) PitchBlackBg else Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                    )
                                }
                            }
                        }

                        // Centered Event Ribbon Overlapping Bottom Edge (DAZN Style)
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isLive) Color(0xFFFF2E4C) else DaznGold,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = match.competition.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp
                                ),
                                color = if (isLive) Color.White else PitchBlackBg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // DAZN-Style Centered Editorial Typography & Bold White CTA
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PitchBlackBg)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Crisp Date/Time Pill
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF1D202A)
                        ) {
                            Text(
                                text = match.startTimeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        // Bold Centered Headline Matchup
                        Text(
                            text = "${match.teamAFull} vs. ${match.teamBFull}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                lineHeight = 23.sp
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Live Score or Concise Match Subtext
                        val subSummary = if (match.status == MatchStatus.LIVE || match.discipline == SportsDiscipline.CRICKET) {
                            "${match.teamAScore}  •  ${match.teamBScore}  •  ${match.venue}"
                        } else {
                            "${match.statusTicker} • ${match.venue}"
                        }
                        Text(
                            text = subSummary,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = Color(0xFFA7B0C0),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Iconic Full-Width Pure White Action Pill (DAZN Signature CTA)
                        Button(
                            onClick = { onWatchClick(match) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLive) Color(0xFFFF2E4C) else Color.White,
                                contentColor = if (isLive) Color.White else PitchBlackBg
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("sports_hero_watch_${match.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isLive && hasDirectPlayable -> "Watch Live Inside App"
                                    hasDirectPlayable -> "Watch Inside App • Landscape"
                                    isLive -> "Watch Live • ${platform.name}"
                                    platform.isFree -> "Watch Free • ${platform.name}"
                                    else -> "Watch on ${platform.name}"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (heroMatches.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(heroMatches.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(3.5.dp)
                            .width(if (selected) 22.dp else 6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.22f))
                    )
                }
            }
        }
    }
}

@Composable
fun CompactSportsMatchCard(
    match: SportsMatchEntry,
    resolvedBackdropUrl: String,
    nowMillis: Long,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    onOpenMatchCenter: () -> Unit,
    onWatchInLandscape: () -> Unit = onOpenMatchCenter,
    modifier: Modifier = Modifier
) {
    val accent = Color(match.accentHex)
    val backdrop = match.bannerImageUrl.ifBlank { resolvedBackdropUrl }
    val hasDirectPlayable = !match.inAppStreamUrl.isNullOrBlank()
    val isLive = match.status == MatchStatus.LIVE
    val platform = LiveSportsNetworkService.resolveRealPlatformForMatch(match)
    val statusBadge = when {
        isLive -> "LIVE"
        hasDirectPlayable -> "STREAM"
        match.status == MatchStatus.UPCOMING -> SportsCatalogRepository.formatMatchCountdown(match.startEpochMillis, nowMillis)
        else -> "FINAL"
    }

    Surface(
        onClick = onOpenMatchCenter,
        shape = RoundedCornerShape(16.dp),
        color = DaznSurface,
        border = BorderStroke(
            0.9.dp,
            Brush.linearGradient(
                listOf(
                    ChristmasCrimson.copy(alpha = if (isLive) 0.85f else 0.42f),
                    ChristmasGold.copy(alpha = 0.45f),
                    ChristmasPine.copy(alpha = 0.42f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("sports_match_card_${match.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (backdrop.startsWith("https://")) {
                AsyncImage(
                    model = backdrop,
                    contentDescription = match.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.12f)
                )
            }

            ChristmasSnowCapRim(
                height = 4.dp,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        ChristmasCornerSticker(seedKey = match.id, size = 15.dp)
                        Icon(disciplineIcon(match.discipline), contentDescription = null, tint = DaznGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = match.competition,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        LivePulseBadge(
                            label = statusBadge,
                            isLive = isLive,
                            isReplay = !isLive && hasDirectPlayable
                        )
                        IconButton(
                            onClick = onToggleSaved,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(32.dp)
                                .testTag("sports_save_toggle_${match.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = "Toggle match alert",
                                tint = if (isSaved) DaznGold else TextMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        ) {
                            InternetTeamCrest(match.teamALogoUrl, match.teamAShort, accent, size = 30.dp)
                            Text(
                                text = match.teamAFull,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = match.teamAScore,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                            color = if (isLive) DaznGold else TextSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        ) {
                            InternetTeamCrest(match.teamBLogoUrl, match.teamBShort, Color(match.secondaryHex), size = 30.dp)
                            Text(
                                text = match.teamBFull,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = match.teamBScore,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                            color = TextSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = Color.White.copy(alpha = 0.06f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f).padding(end = 10.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                        Text(
                            text = "${match.startTimeLabel} • ${platform.name}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium),
                            color = if (platform.isFree) VerifiedGreen else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = onWatchInLandscape,
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            isLive -> Color(0xFFFF2E4C)
                            platform.isFree -> VerifiedGreen
                            else -> Color.White
                        },
                        modifier = Modifier.testTag("sports_card_watch_${match.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = null,
                                tint = if (isLive) Color.White else PitchBlackBg,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = when {
                                    isLive -> "Watch Live"
                                    platform.isFree -> "Watch Free"
                                    else -> "Watch"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                color = if (isLive) Color.White else PitchBlackBg,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
