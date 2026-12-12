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
import com.example.R
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.ui.GovtSearchUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.WebsiteResultCard
import com.example.ui.components.categoryBannerDrawable
import com.example.ui.screens.DeviceToolTab
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightBorderBright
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
    "I want to apply for a PAN card.",
    "I need to update my Aadhaar.",
    "Where can I apply for a passport?",
    "I want to check my scholarship."
)

@OptIn(ExperimentalLayoutApi::class)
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Header + Independent Directory Notice
            item {
                GlassCard(
                    borderColor = OfficialGold.copy(alpha = 0.45f),
                    cornerRadius = 24.dp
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
                                .alpha(0.30f)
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
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(OfficialGoldBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalance,
                                        contentDescription = null,
                                        tint = OfficialGold,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Government Services",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Verified Official Portals",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OfficialGold
                                    )
                                }
                            }

                            Text(
                                text = "Quick access to Aadhaar, PAN, Passport, DigiLocker, Voter ID, Scholarships & more.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "Direct .gov.in Links",
                                    "Smart Task Search",
                                    "Domain Verification"
                                ).forEach { feature ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(OfficialGoldBg)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = OfficialGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = feature,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OfficialGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Form & Link Utility Strip (Photo/PDF KB + Live Link Scam Check)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenTool(DeviceToolTab.PHOTO_COMPRESSOR) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("govt_open_compressor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Compress,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Photo & PDF KB",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftViolet,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenTool(DeviceToolTab.SCAM_CHECKER) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("govt_open_link_check_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Live Link Check",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Govt AI-Powered Natural Language Search Bar
            item {
                GlassCard(
                    borderColor = MidnightBorderBright,
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = OfficialGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Ask for Aadhaar, PAN, Passport, Scholarship…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                    cursorBrush = SolidColor(OfficialGold),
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
                                        .testTag("govt_search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.clear_search_cd),
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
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
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = TextOnAccent,
                                disabledContainerColor = MidnightSurfaceHigh,
                                disabledContentColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (searchQuery.isNotBlank()) {
                                        Brush.linearGradient(listOf(OfficialGold, ElectricCyan))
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
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Find Approved Official Service",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (searchQuery.isNotBlank()) TextOnAccent else TextMuted
                            )
                        }
                    }
                }
            }

            // Quick natural-language search prompts
            if (!isActivelySearching) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Try natural search",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GovtExamplePrompts.forEach { prompt ->
                                Surface(
                                    onClick = {
                                        focusManager.clearFocus()
                                        onSubmitSearch(prompt)
                                    },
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
                                            tint = OfficialGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Subcategory Chips (visible when browsing all approved services)
            if (!isActivelySearching && subcategories.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSubcategory == null,
                                onClick = { selectedSubcategory = null },
                                label = { Text("All (${govtSites.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OfficialGoldBg,
                                    selectedLabelColor = OfficialGold,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSubcategory == null,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = OfficialGold.copy(alpha = 0.55f)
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
                                    selectedContainerColor = OfficialGoldBg,
                                    selectedLabelColor = OfficialGold,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = OfficialGold.copy(alpha = 0.55f)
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(MidnightSurfaceElevated)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = OfficialGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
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
                            shape = RoundedCornerShape(14.dp),
                            color = OfficialGoldBg,
                            border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Show All", color = OfficialGold)
                                }
                            }
                        }
                    }
                }

                else -> Unit
            }

            // Empty State — strictly no invented or unrelated URLs
            if (searchUiState is GovtSearchUiState.Empty ||
                (isActivelySearching && searchUiState !is GovtSearchUiState.Searching && displayedSites.isEmpty())
            ) {
                item {
                    GlassCard(
                        borderColor = MidnightBorderBright,
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("govt_no_match_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MidnightSurfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SearchOff,
                                    contentDescription = null,
                                    tint = OfficialGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.govt_no_match),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "WebNexus only returns verified official links stored in the approved government directory and never invents unverified URLs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            OutlinedButton(
                                onClick = onClearSearch,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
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
                // Approved Government Service Cards
                items(displayedSites, key = { it.id }) { site ->
                    WebsiteResultCard(
                        website = site,
                        onOpenWebsite = onOpenWebsite,
                        onShowDetails = onShowDetails
                    )
                }
            }

            // Concise Gateways Note
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = SoftViolet,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "More services via india.gov.in/services/ or web.umang.gov.in/",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
