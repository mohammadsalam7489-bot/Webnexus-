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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.ui.GovtSearchUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.WebsiteResultCard
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBg
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuxuryGoldHairline
import com.example.ui.theme.LuxuryHairline
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val GovtExamplePrompts = listOf(
    "Apply for a PAN card",
    "Update my Aadhaar",
    "Apply for passport",
    "Check scholarship status"
)

@Composable
fun GovtServicesScreen(
    allSites: List<WebsiteEntry>,
    searchQuery: String,
    searchUiState: GovtSearchUiState,
    matchInline: (String, List<WebsiteEntry>) -> List<WebsiteEntry>,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: (String?) -> Unit,
    onClearSearch: () -> Unit,
    onOpenWebsite: (WebsiteEntry) -> Unit,
    onShowDetails: (WebsiteEntry) -> Unit,
    onOpenTool: (DeviceToolTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    val govtSites = remember(allSites) {
        allSites.filter { it.category == WebsiteCategory.GOVERNMENT_SERVICES }
    }
    val subcategories = remember(govtSites) {
        govtSites.map { it.subcategory }.distinct()
    }
    var selectedSubcategory by rememberSaveable { mutableStateOf<String?>(null) }

    val displayedSites = remember(govtSites, searchQuery, searchUiState, selectedSubcategory) {
        when {
            searchUiState is GovtSearchUiState.Results -> searchUiState.matches
            searchUiState is GovtSearchUiState.Empty -> emptyList()
            searchUiState is GovtSearchUiState.Searching -> {
                if (searchUiState.instantLocalMatches.isNotEmpty()) {
                    searchUiState.instantLocalMatches
                } else {
                    matchInline(searchUiState.query, govtSites)
                }
            }
            searchQuery.isNotBlank() -> matchInline(searchQuery, govtSites)
            selectedSubcategory != null -> govtSites.filter { it.subcategory == selectedSubcategory }
            else -> govtSites
        }
    }

    val isActivelySearching = searchQuery.isNotBlank() || searchUiState !is GovtSearchUiState.Idle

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
            // Compact Luxury Hero Header
            item {
                GlassCard(
                    borderColor = LuxuryGoldHairline,
                    cornerRadius = 18.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(
                                id = categoryBannerDrawable(WebsiteCategory.GOVERNMENT_SERVICES)
                            ),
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
                                        .background(ChampagneGoldBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalance,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Government Services",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        ),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Verified .gov.in Official Portals",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = ChampagneGold
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(ChampagneGoldBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Verified",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }

                            Text(
                                text = "Quick access to Aadhaar, PAN, Passport, DigiLocker, Voter ID & Scholarships.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Compact Utility Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenTool(DeviceToolTab.PHOTO_COMPRESSOR) },
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        border = BorderStroke(0.8.dp, SoftViolet.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .testTag("govt_open_compressor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Compress,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Photo & PDF KB",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                            color = SoftViolet,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenTool(DeviceToolTab.SCAM_CHECKER) },
                        shape = RoundedCornerShape(11.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(40.dp)
                            .testTag("govt_open_link_check_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Live Link Check",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Compact Govt Natural Language Search Card
            item {
                GlassCard(
                    borderColor = LuxuryGoldHairline.copy(alpha = 0.7f),
                    cornerRadius = 15.dp
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(17.dp)
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Ask for Aadhaar, PAN, Passport, Scholarship…",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = TextPrimary,
                                        fontSize = 13.sp
                                    ),
                                    cursorBrush = SolidColor(ChampagneGold),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            focusManager.clearFocus()
                                            onSubmitSearch(null)
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("govt_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearSearch,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .testTag("govt_search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.clear_search_cd),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onSubmitSearch(null)
                            },
                            enabled = searchQuery.isNotBlank(),
                            shape = RoundedCornerShape(11.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = TextOnAccent,
                                disabledContainerColor = MidnightSurfaceHigh,
                                disabledContentColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .height(40.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (searchQuery.isNotBlank()) {
                                        Brush.linearGradient(listOf(ChampagneGold, ElectricCyan))
                                    } else {
                                        Brush.linearGradient(listOf(MidnightSurfaceHigh, MidnightSurfaceHigh))
                                    }
                                )
                                .testTag("govt_search_submit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (searchQuery.isNotBlank()) TextOnAccent else TextMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Find Official Portal",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = if (searchQuery.isNotBlank()) TextOnAccent else TextMuted
                            )
                        }
                    }
                }
            }

            // Compact Horizontal Natural-Search Prompts
            if (!isActivelySearching) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(GovtExamplePrompts) { prompt ->
                            Surface(
                                onClick = {
                                    focusManager.clearFocus()
                                    onSubmitSearch(prompt)
                                },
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
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subcategory Chips
            if (!isActivelySearching && subcategories.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSubcategory == null,
                                onClick = { selectedSubcategory = null },
                                label = {
                                    Text("All (${govtSites.size})", style = MaterialTheme.typography.labelSmall)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGoldBg,
                                    selectedLabelColor = ChampagneGold,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSubcategory == null,
                                    borderColor = LuxuryHairline,
                                    selectedBorderColor = ChampagneGold.copy(alpha = 0.55f)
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
                                label = { Text(sub, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGoldBg,
                                    selectedLabelColor = ChampagneGold,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = LuxuryHairline,
                                    selectedBorderColor = ChampagneGold.copy(alpha = 0.55f)
                                )
                            )
                        }
                    }
                }
            }

            // Active Search Status Banner
            when (searchUiState) {
                is GovtSearchUiState.Searching -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MidnightSurfaceElevated)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = ChampagneGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Matching your request in the approved official directory…",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                is GovtSearchUiState.Results -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = OfficialGoldBg,
                            border = BorderStroke(0.8.dp, OfficialGold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (searchUiState.usedAiMatcher) {
                                            "Approved Directory AI Match (${searchUiState.matches.size})"
                                        } else {
                                            "Approved Directory Match (${searchUiState.matches.size})"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OfficialGold
                                    )
                                    if (searchUiState.understoodIntent.isNotBlank()) {
                                        Text(
                                            text = searchUiState.understoodIntent,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = onClearSearch,
                                    shape = RoundedCornerShape(9.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(0.8.dp, OfficialGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Show All", style = MaterialTheme.typography.labelSmall, color = OfficialGold)
                                }
                            }
                        }
                    }
                }

                else -> Unit
            }

            // Empty State
            if (searchUiState is GovtSearchUiState.Empty ||
                (isActivelySearching && searchUiState !is GovtSearchUiState.Searching && displayedSites.isEmpty())
            ) {
                item {
                    GlassCard(
                        borderColor = LuxuryGoldHairline,
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("govt_no_match_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(MidnightSurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SearchOff,
                                    contentDescription = null,
                                    tint = OfficialGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.govt_no_match),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "WebNexus only returns verified official links stored in the approved government directory.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            OutlinedButton(
                                onClick = onClearSearch,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.8.dp, OfficialGold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("govt_browse_all_button")
                            ) {
                                Text("Browse All Verified Services", color = OfficialGold)
                            }
                        }
                    }
                }
            } else {
                items(displayedSites, key = { it.id }) { site ->
                    WebsiteResultCard(
                        website = site,
                        onOpenWebsite = onOpenWebsite,
                        onShowDetails = onShowDetails
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = SoftViolet,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "More services via india.gov.in/services/ or web.umang.gov.in/",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
