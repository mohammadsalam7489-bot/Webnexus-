package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.ui.components.GlassCard
import com.example.ui.components.WebsiteResultCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.components.categoryIcon
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBg
import com.example.ui.theme.LuxuryHairline
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class HubMetadata(
    val title: String,
    val badgeText: String,
    val subtitle: String,
    val safetyNote: String?,
    val quickPrompts: List<String>
)

private fun hubMetadataFor(category: WebsiteCategory): HubMetadata = when (category) {
    WebsiteCategory.ENTERTAINMENT -> HubMetadata(
        title = "Media & Streaming",
        badgeText = "Movies • Music • Radio • Comics",
        subtitle = "Verified platforms to stream movies, music, radio, and comics.",
        safetyNote = null,
        quickPrompts = listOf(
            "Where a movie is streaming",
            "Watch free legal movies",
            "Listen to live global radio",
            "Read free manga & comics"
        )
    )
    WebsiteCategory.GOVERNMENT_SERVICES -> HubMetadata(
        title = "Government Portals",
        badgeText = "Official .gov.in & Authorized",
        subtitle = "Official portals for Aadhaar, PAN, Passport, and civic services.",
        safetyNote = "Verify the official .gov.in domain before entering personal details.",
        quickPrompts = listOf(
            "Apply or update PAN card",
            "Download e-Aadhaar PDF",
            "Check PF passbook balance",
            "Apply for Voter ID card"
        )
    )
    WebsiteCategory.GAMING -> HubMetadata(
        title = "Gaming Directory",
        badgeText = "Browser • Chess • Indie • PC",
        subtitle = "Curated browser games, chess, and multiplayer board platforms.",
        safetyNote = null,
        quickPrompts = listOf(
            "Free browser games no download",
            "Play chess online free",
            "Board games with friends",
            "Game completion time"
        )
    )
    WebsiteCategory.EDUCATION -> HubMetadata(
        title = "Education & Learning",
        badgeText = "Coding • STEM • MOOCs • Courses",
        subtitle = "Verified coding platforms, virtual science labs, and math tools.",
        safetyNote = null,
        quickPrompts = listOf(
            "Learn Python coding free",
            "Interactive physics virtual lab",
            "Solve calculus step by step",
            "Free university courses"
        )
    )
    else -> HubMetadata(
        title = category.displayName,
        badgeText = "Curated Verified Sites",
        subtitle = category.shortDesc,
        safetyNote = null,
        quickPrompts = listOf(
            "Best ${category.displayName.lowercase()} websites",
            "Top verified platforms"
        )
    )
}

@Composable
fun CategoryHubScreen(
    category: WebsiteCategory,
    allSites: List<WebsiteEntry>,
    onOpenWebsite: (WebsiteEntry) -> Unit,
    onShowDetails: (WebsiteEntry) -> Unit,
    onAskAiTask: (String) -> Unit,
    onOpenMusicPremium: () -> Unit = {},
    onOpenSportsPremium: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val meta = remember(category) { hubMetadataFor(category) }
    val accent = categoryAccentColor(category)
    val categorySites = remember(allSites, category) {
        allSites.filter { it.category == category }
    }
    val subcategories = remember(categorySites) {
        categorySites.map { it.subcategory }.distinct()
    }

    var selectedSubcategory by rememberSaveable(category.id) { mutableStateOf<String?>(null) }
    var filterQuery by rememberSaveable(category.id) { mutableStateOf("") }

    val visibleSites = remember(categorySites, selectedSubcategory, filterQuery) {
        val q = filterQuery.trim().lowercase()
        categorySites.filter { site ->
            val subOk = selectedSubcategory == null || site.subcategory == selectedSubcategory
            val qOk = q.isBlank() ||
                site.name.lowercase().contains(q) ||
                site.subcategory.lowercase().contains(q) ||
                site.description.lowercase().contains(q) ||
                site.keywords.any { it.lowercase().contains(q) }
            subOk && qOk
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Luxury Hub Hero Header
            item {
                GlassCard(
                    borderColor = accent.copy(alpha = 0.35f),
                    cornerRadius = 18.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = categoryBannerDrawable(category)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.24f)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xB8050914),
                                            Color(0xEE080E1E)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = meta.title,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        ),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = meta.badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (category == WebsiteCategory.ENTERTAINMENT) {
                                    Surface(
                                        onClick = onOpenMusicPremium,
                                        shape = RoundedCornerShape(11.dp),
                                        color = ChampagneGoldBg,
                                        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("media_header_music_premium_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = "Music Premium",
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Music Studio",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = ChampagneGold
                                            )
                                        }
                                    }
                                } else if (category == WebsiteCategory.GAMING) {
                                    Surface(
                                        onClick = onOpenSportsPremium,
                                        shape = RoundedCornerShape(11.dp),
                                        color = ChampagneGoldBg,
                                        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("gaming_header_sports_premium_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = "Cricket and UFC Live",
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Cricket & UFC",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = ChampagneGold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = meta.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (meta.safetyNote != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(OfficialGoldBg)
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = OfficialGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = meta.safetyNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OfficialGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact Filter Bar
            item {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(0.8.dp, LuxuryHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (filterQuery.isEmpty()) {
                                Text(
                                    text = "Filter ${meta.title.lowercase()}…",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = TextMuted
                                )
                            }
                            BasicTextField(
                                value = filterQuery,
                                onValueChange = { filterQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = TextPrimary,
                                    fontSize = 13.sp
                                ),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hub_filter_${category.id}")
                            )
                        }
                        if (filterQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { filterQuery = "" },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear filter",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Subcategory Filter Chips
            if (subcategories.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSubcategory == null,
                                onClick = { selectedSubcategory = null },
                                label = {
                                    Text(
                                        text = "All (${categorySites.size})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.16f),
                                    selectedLabelColor = accent,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSubcategory == null,
                                    borderColor = LuxuryHairline,
                                    selectedBorderColor = accent.copy(alpha = 0.48f)
                                )
                            )
                        }
                        items(subcategories) { sub ->
                            val isSelected = selectedSubcategory == sub
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedSubcategory = if (isSelected) null else sub
                                },
                                label = {
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.16f),
                                    selectedLabelColor = accent,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = LuxuryHairline,
                                    selectedBorderColor = accent.copy(alpha = 0.48f)
                                )
                            )
                        }
                    }
                }
            }

            // Compact Horizontal Quick AI Suggestions
            if (meta.quickPrompts.isNotEmpty()) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "AI prompts",
                                tint = ChampagneGold,
                                modifier = Modifier
                                    .padding(end = 2.dp)
                                    .size(15.dp)
                            )
                        }
                        items(meta.quickPrompts) { prompt ->
                            Surface(
                                onClick = { onAskAiTask(prompt) },
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(0.75.dp, LuxuryHairline),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact Curated Website Cards
            items(visibleSites, key = { it.id }) { site ->
                WebsiteResultCard(
                    website = site,
                    onOpenWebsite = onOpenWebsite,
                    onShowDetails = onShowDetails
                )
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
