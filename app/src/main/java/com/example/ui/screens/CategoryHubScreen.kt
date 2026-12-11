package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.ui.components.GlassCard
import com.example.ui.components.WebsiteResultCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.components.categoryIcon
import com.example.ui.theme.MidnightBorder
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
        title = "Entertainment Hub",
        badgeText = "Movies • Music • Radio • Comics",
        subtitle = "Verified platforms to stream movies, music, radio, and comics.",
        safetyNote = null,
        quickPrompts = listOf(
            "Find where a movie is streaming",
            "Watch free legal movies online",
            "Listen to live global radio",
            "Read free manga and comics"
        )
    )
    WebsiteCategory.GOVERNMENT_SERVICES -> HubMetadata(
        title = "Government Portals",
        badgeText = "Official .gov.in & Authorized Only",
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
        title = "Gaming Hub",
        badgeText = "Browser • Chess • Indie • PC",
        subtitle = "Play instant browser games, chess, and multiplayer board games.",
        safetyNote = null,
        quickPrompts = listOf(
            "Play free browser games no download",
            "Play chess online for free",
            "Play board games with friends",
            "Check how long a game takes"
        )
    )
    WebsiteCategory.EDUCATION -> HubMetadata(
        title = "Education & Learning",
        badgeText = "NCERT • STEM • Coding • MOOCs",
        subtitle = "Free NCERT books, coding platforms, science labs, and math tools.",
        safetyNote = null,
        quickPrompts = listOf(
            "Learn Python coding for free",
            "NCERT books and CBSE lessons",
            "Interactive physics virtual lab",
            "Solve calculus step by step"
        )
    )
    else -> HubMetadata(
        title = category.displayName,
        badgeText = "Curated Websites",
        subtitle = category.shortDesc,
        safetyNote = null,
        quickPrompts = emptyList()
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryHubScreen(
    category: WebsiteCategory,
    allSites: List<WebsiteEntry>,
    onOpenWebsite: (WebsiteEntry) -> Unit,
    onShowDetails: (WebsiteEntry) -> Unit,
    onAskAiTask: (String) -> Unit,
    onOpenGamingPremium: () -> Unit = {},
    onOpenEducationPremium: () -> Unit = {},
    onOpenMusicPremium: () -> Unit = {},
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Thematic Hub Hero Header
            item {
                GlassCard(
                    borderColor = accent.copy(alpha = 0.42f),
                    cornerRadius = 24.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = categoryBannerDrawable(category)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.32f)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x99050914),
                                            Color(0xEE080E1E)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(accent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = meta.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = meta.badgeText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent
                                    )
                                }
                                if (category == WebsiteCategory.GAMING) {
                                    Surface(
                                        onClick = onOpenGamingPremium,
                                        shape = RoundedCornerShape(14.dp),
                                        color = OfficialGoldBg,
                                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("gaming_header_premium_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.WorkspacePremium,
                                                contentDescription = "Gaming Premium",
                                                tint = OfficialGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Premium",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = OfficialGold
                                            )
                                        }
                                    }
                                } else if (category == WebsiteCategory.EDUCATION) {
                                    Surface(
                                        onClick = onOpenEducationPremium,
                                        shape = RoundedCornerShape(14.dp),
                                        color = OfficialGoldBg,
                                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("education_header_premium_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.WorkspacePremium,
                                                contentDescription = "Education Premium",
                                                tint = OfficialGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Premium",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = OfficialGold
                                            )
                                        }
                                    }
                                } else if (category == WebsiteCategory.ENTERTAINMENT) {
                                    Surface(
                                        onClick = onOpenMusicPremium,
                                        shape = RoundedCornerShape(14.dp),
                                        color = OfficialGoldBg,
                                        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("media_header_music_premium_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MusicNote,
                                                contentDescription = "Music Premium",
                                                tint = OfficialGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Music Premium",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = OfficialGold
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = meta.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            if (meta.safetyNote != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(OfficialGoldBg)
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = OfficialGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = meta.safetyNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OfficialGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inline Filter Bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (filterQuery.isEmpty()) {
                                Text(
                                    text = "Filter ${meta.title.lowercase()}…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                            BasicTextField(
                                value = filterQuery,
                                onValueChange = { filterQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                cursorBrush = SolidColor(accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hub_filter_${category.id}")
                            )
                        }
                        if (filterQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { filterQuery = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear filter",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Subcategory Filter Chips
            if (subcategories.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSubcategory == null,
                                onClick = { selectedSubcategory = null },
                                label = { Text("All (${categorySites.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.18f),
                                    selectedLabelColor = accent,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSubcategory == null,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = accent.copy(alpha = 0.5f)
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
                                label = { Text(sub) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.18f),
                                    selectedLabelColor = accent,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = accent.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }
            }

            // Quick AI Task Suggestions for this Hub
            if (meta.quickPrompts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Ask AI for a specific task",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            meta.quickPrompts.forEach { prompt ->
                                Surface(
                                    onClick = { onAskAiTask(prompt) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightSurfaceHigh,
                                    border = BorderStroke(1.dp, MidnightBorder),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = prompt,
                                            style = MaterialTheme.typography.bodySmall.copy(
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
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Curated Website Cards
            items(visibleSites, key = { it.id }) { site ->
                WebsiteResultCard(
                    website = site,
                    onOpenWebsite = onOpenWebsite,
                    onShowDetails = onShowDetails
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
