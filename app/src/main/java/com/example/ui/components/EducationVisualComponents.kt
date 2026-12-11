package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.network.EducationalTopicSample
import com.example.data.network.LiveSyllabusCheckResult
import com.example.model.CuratedVideo
import com.example.model.DigitalBook
import com.example.model.EducationBoard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@Composable
fun EduSectionHeaderBanner(
    badge: String,
    title: String,
    subtitle: String,
    @DrawableRes backgroundRes: Int,
    accentColor: Color = ElectricCyan,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.35f)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xEE060A16), Color(0xCC0A1022))
                    )
                )
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun LiveTopicDiscoveryCard(
    sample: EducationalTopicSample?,
    isSearchingLive: Boolean,
    query: String,
    onOpenInApp: (title: String, url: String) -> Unit,
    onOpenExternal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        borderColor = ElectricCyan.copy(alpha = 0.55f),
        cornerRadius = 20.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("edu_live_topic_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (sample?.isLiveFromInternet == true) VerifiedGreenBg else OfficialGoldBg,
                    border = BorderStroke(
                        1.dp,
                        if (sample?.isLiveFromInternet == true) VerifiedGreen.copy(alpha = 0.5f) else OfficialGold.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (sample?.isLiveFromInternet == true) VerifiedGreen else OfficialGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = sample?.sourceLabel ?: "Searching Live Internet...",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sample?.isLiveFromInternet == true) VerifiedGreen else OfficialGold
                        )
                    }
                }

                if (isSearchingLive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Fetching live…",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
            }

            if (sample != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Topic Illustration / Wikipedia Live Thumbnail
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MidnightSurfaceHigh)
                            .border(1.dp, MidnightBorder, RoundedCornerShape(14.dp))
                    ) {
                        if (!sample.thumbnailUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = sample.thumbnailUrl,
                                contentDescription = sample.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val fallbackArt = when {
                                sample.category.contains("Poem", ignoreCase = true) ||
                                    sample.category.contains("Rimjhim", ignoreCase = true) -> R.drawable.img_nexus_header
                                sample.category.contains("Math", ignoreCase = true) ||
                                    sample.category.contains("Physics", ignoreCase = true) -> R.drawable.img_banner_tools_1796743950381
                                else -> R.drawable.img_banner_education_1796743951517
                            }
                            Image(
                                painter = painterResource(id = fallbackArt),
                                contentDescription = sample.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = sample.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                        Text(
                            text = sample.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Sample / Poem / Concept Body Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = sample.sampleText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                // Easy Explanation
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = OfficialGold,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Text(
                        text = sample.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                // Key Takeaways
                if (sample.keyTakeaways.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        sample.keyTakeaways.forEach { point ->
                            Text(
                                text = "• $point",
                                style = MaterialTheme.typography.labelMedium,
                                color = VerifiedGreen
                            )
                        }
                    }
                }

                HorizontalDivider(color = MidnightBorder)

                // Action Row: In-App Read / Video / DIKSHA / Solutions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onOpenExternal(sample.youtubeVideoUrl) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftViolet,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Video", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    if (!sample.articleUrl.isNullOrBlank()) {
                        Button(
                            onClick = { onOpenInApp(sample.title, sample.articleUrl) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Text("Read Full", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenInApp("DIKSHA Study: $query", sample.officialPortalUrl) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("DIKSHA", color = OfficialGold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun RichBookCoverCard(
    book: DigitalBook,
    onOpenDetails: () -> Unit,
    onReadOnline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (spineColor, coverArtwork) = when {
        book.subject.contains("Hindi", ignoreCase = true) -> OfficialGold to R.drawable.img_nexus_header
        book.subject.contains("Physics", ignoreCase = true) ||
            book.subject.contains("Chemistry", ignoreCase = true) ||
            book.subject.contains("Science", ignoreCase = true) -> ElectricCyan to R.drawable.img_banner_tools_1796743950381
        book.subject.contains("Punjabi", ignoreCase = true) -> SoftViolet to R.drawable.img_banner_education_1796743951517
        else -> VerifiedGreen to R.drawable.img_banner_education_1796743951517
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(1.dp, MidnightBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Illustrated Book Cover
            Box(
                modifier = Modifier
                    .width(74.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, spineColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = coverArtwork),
                    contentDescription = book.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.45f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x66060A16), Color(0xEE070C18))
                            )
                        )
                )
                // Left Book Spine Accent
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(spineColor)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = spineColor.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "CL ${book.classNum}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = spineColor,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = book.subject.take(9),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = OfficialGoldBg
                    ) {
                        Text(
                            text = book.board,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OfficialGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${book.language} • ${book.pageCount}p",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = book.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onReadOnline,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "Read Book",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenDetails,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = "${book.tableOfContents.size} Chapters",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VisualVideoLessonCard(
    video: CuratedVideo,
    onWatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbArt = when {
        video.subject.contains("Hindi", ignoreCase = true) -> R.drawable.img_nexus_header
        video.subject.contains("Physics", ignoreCase = true) ||
            video.subject.contains("Science", ignoreCase = true) ||
            video.subject.contains("Chemistry", ignoreCase = true) -> R.drawable.img_banner_tools_1796743950381
        else -> R.drawable.img_banner_education_1796743951517
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(1.dp, MidnightBorder),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onWatch)
    ) {
        Column {
            // Video Visual Thumbnail Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Image(
                    painter = painterResource(id = thumbArt),
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.55f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x55040812), Color(0xEE080D1A))
                            )
                        )
                )

                // Center Play Icon Badge
                Surface(
                    shape = CircleShape,
                    color = SoftViolet,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Video",
                            tint = TextOnAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Top-left board & language badges
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC0A1020)
                    ) {
                        Text(
                            text = "${video.board} • Class ${video.classNum}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OfficialGold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SoftVioletContainer
                    ) {
                        Text(
                            text = video.language,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SoftViolet,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Bottom-right duration badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xDD000000),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = video.duration,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Teacher / Channel: ${video.channelName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onWatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftViolet,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Watch")
                }
            }
        }
    }
}

@Composable
fun LiveSyllabusSyncBanner(
    board: EducationBoard,
    liveCheck: LiveSyllabusCheckResult?,
    isChecking: Boolean,
    onCheckLiveSyllabus: () -> Unit,
    onOpenOfficialSyllabusInApp: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MidnightSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (liveCheck?.isPortalReachable == true) VerifiedGreen.copy(alpha = 0.55f) else OfficialGold.copy(alpha = 0.45f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = when {
                            liveCheck == null -> Icons.Rounded.Verified
                            liveCheck.isPortalReachable -> Icons.Rounded.CloudDone
                            else -> Icons.Rounded.CloudOff
                        },
                        contentDescription = null,
                        tint = when {
                            liveCheck == null -> OfficialGold
                            liveCheck.isPortalReachable -> VerifiedGreen
                            else -> OfficialGold
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "${board.code} Official Syllabus Sync",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = liveCheck?.detectedSessionLabel ?: "Session 2026–27 Framework • Tap Check Live",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (liveCheck?.isPortalReachable == true) VerifiedGreen else OfficialGold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCheckLiveSyllabus,
                    enabled = !isChecking,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verify Live", color = ElectricCyan, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Text(
                text = liveCheck?.statusNote ?: board.note,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (liveCheck != null) {
                Text(
                    text = "Portal: ${liveCheck.portalTitle} • Checked: ${liveCheck.checkedAtDisplay}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onOpenOfficialSyllabusInApp(
                            "${board.code} Official Syllabus",
                            board.officialSyllabusUrl
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyanContainer,
                        contentColor = ElectricCyan
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open Official ${board.code} Syllabus Portal In-App",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
