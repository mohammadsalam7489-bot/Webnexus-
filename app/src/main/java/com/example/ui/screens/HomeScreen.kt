package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CatalogSeedData
import com.example.data.network.AppUpdateInfo
import com.example.data.network.AppUpdateState
import com.example.data.network.OtaPatchState
import com.example.data.network.RemoteOtaPatch
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.ui.components.InAppOtaPatchBanner
import com.example.ui.components.InAppUpdateBanner
import com.example.ui.components.LiveWebsiteHeroCarousel
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBg
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuxuryGoldHairline
import com.example.ui.theme.LuxuryHairline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    searchQuery: String,
    catalogSites: List<WebsiteEntry>,
    websitePreviewUrls: Map<String, String> = emptyMap(),
    isWideScreen: Boolean,
    currentAppVersion: String,
    appUpdateState: AppUpdateState,
    isUpdateBannerDismissed: Boolean,
    otaPatchState: OtaPatchState = OtaPatchState.Idle,
    isOtaBannerDismissed: Boolean = false,
    otaAnnouncementBanner: String? = null,
    onCheckUpdatesClick: () -> Unit,
    onUpdateNowClick: (AppUpdateInfo) -> Unit,
    onOpenUpdateDetailsClick: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
    onDownloadOtaPatch: (RemoteOtaPatch) -> Unit = {},
    onRestartAppForPatch: () -> Unit = {},
    onDismissOtaBanner: () -> Unit = {},
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String?) -> Unit,
    onVoiceSearchClick: () -> Unit,
    onCategoryClick: (WebsiteCategory) -> Unit,
    onOpenAllDirectory: () -> Unit,
    onOpenPremium: () -> Unit = {},
    onOpenTools: (DeviceToolTab) -> Unit = {},
    onOpenWebsite: (WebsiteEntry) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    val glowTransition = rememberInfiniteTransition(label = "search_glow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val countsByCategory = remember(catalogSites) {
        catalogSites.groupingBy { it.category }.eachCount()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Compact Luxury Brand Header + Compact Live Showcase Carousel
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .border(0.8.dp, LuxuryGoldHairline.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_nexus_header),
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
                                        Color(0xC8050914),
                                        Color(0xF0080E1E)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.webnexus_icon_art_1796744469529),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .border(
                                        0.8.dp,
                                        ChampagneGold.copy(alpha = 0.55f),
                                        RoundedCornerShape(11.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    ),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = stringResource(R.string.app_tagline),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = ChampagneGold.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = onOpenPremium,
                                shape = RoundedCornerShape(11.dp),
                                color = ChampagneGoldBg,
                                border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_header_premium_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = stringResource(R.string.nav_premium),
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.nav_premium),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }

                        LiveWebsiteHeroCarousel(
                            sites = catalogSites.ifEmpty { CatalogSeedData.curatedWebsites },
                            previewUrls = websitePreviewUrls,
                            onOpenWebsite = onOpenWebsite
                        )
                    }
                }
            }

            // 1b. In-App Live Resource Patch Banner
            item {
                val showOtaBanner = !isOtaBannerDismissed && (
                    otaPatchState is OtaPatchState.PatchAvailable ||
                        otaPatchState is OtaPatchState.Downloading ||
                        otaPatchState is OtaPatchState.ReadyToRestart
                    )
                AnimatedVisibility(
                    visible = showOtaBanner,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    InAppOtaPatchBanner(
                        otaState = otaPatchState,
                        onDownloadPatch = onDownloadOtaPatch,
                        onRestartApp = onRestartAppForPatch,
                        onDismiss = onDismissOtaBanner
                    )
                }
            }

            // 1c. Live Announcement Notice
            if (!otaAnnouncementBanner.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MidnightSurfaceElevated,
                        border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ota_announcement_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = otaAnnouncementBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // 1d. In-App Update Notification Banner
            item {
                val updateAvailable = appUpdateState as? AppUpdateState.UpdateAvailable
                AnimatedVisibility(
                    visible = updateAvailable != null && !isUpdateBannerDismissed,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    if (updateAvailable != null) {
                        InAppUpdateBanner(
                            currentVersion = currentAppVersion,
                            update = updateAvailable.update,
                            onUpdateNow = { onUpdateNowClick(updateAvailable.update) },
                            onViewDetails = onOpenUpdateDetailsClick,
                            onDismiss = onDismissUpdateBanner
                        )
                    }
                }
            }

            // 2. Compact Luxury AI Search Bar + Voice & CTA
            item {
                val borderBrush = if (isFocused) {
                    Brush.linearGradient(listOf(ElectricCyan, ChampagneGold))
                } else {
                    Brush.linearGradient(
                        listOf(
                            ElectricCyan.copy(alpha = 0.28f),
                            ChampagneGold.copy(alpha = 0.24f)
                        )
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isFocused) 1.2.dp else 0.8.dp,
                            brush = borderBrush,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    color = MidnightSurfaceElevated
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(9.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.search_placeholder),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onQueryChange,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextPrimary,
                                        fontSize = 13.5.sp
                                    ),
                                    cursorBrush = SolidColor(ElectricCyan),
                                    maxLines = 3,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = { onSubmitSearch(null) }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { isFocused = it.isFocused }
                                        .testTag("ai_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .minimumInteractiveComponentSize()
                                        .testTag("clear_search_button")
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onVoiceSearchClick,
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceHigh,
                                border = BorderStroke(0.75.dp, LuxuryHairline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("voice_search_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = stringResource(R.string.voice_search_cd),
                                        tint = SoftViolet,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Voice",
                                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                        color = TextSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .shadow(
                                        elevation = (10 * glowAlpha).dp,
                                        shape = RoundedCornerShape(11.dp),
                                        ambientColor = ElectricCyan.copy(alpha = glowAlpha),
                                        spotColor = ElectricCyan.copy(alpha = glowAlpha)
                                    )
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(ElectricCyan, SoftViolet)
                                        )
                                    )
                                    .clickable { onSubmitSearch(null) }
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("find_websites_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = TextOnAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.search_button),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        ),
                                        color = TextOnAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Popular Tasks — Sleek Single Horizontal Scroll Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.popular_tasks_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                            color = TextPrimary
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(CatalogSeedData.popularTasks) { index, task ->
                            Surface(
                                onClick = {
                                    if (task.contains("Scan SMS", ignoreCase = true) || task.contains("Web Link", ignoreCase = true)) {
                                        onOpenTools(DeviceToolTab.SCAM_CHECKER)
                                    } else if (task.contains("Resize Photo", ignoreCase = true) || task.contains("PDF to KB", ignoreCase = true)) {
                                        onOpenTools(DeviceToolTab.PHOTO_COMPRESSOR)
                                    } else {
                                        onSubmitSearch(task)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(0.75.dp, LuxuryHairline),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("popular_task_$index")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = task,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = TextPrimary,
                                        maxLines = 1
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Compact Luxury Category Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.categories_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                            color = TextPrimary
                        )
                        TextButton(
                            onClick = onOpenAllDirectory,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("view_all_directory_button")
                        ) {
                            Text(
                                text = "All Directory",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = ChampagneGold
                            )
                        }
                    }

                    val columns = if (isWideScreen) 3 else 2
                    val rows = WebsiteCategory.entries.chunked(columns)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { category ->
                                    CategoryGridCard(
                                        category = category,
                                        count = countsByCategory[category] ?: 0,
                                        onClick = { onCategoryClick(category) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun CategoryGridCard(
    category: WebsiteCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = categoryAccentColor(category)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MidnightSurfaceElevated,
                            MidnightSurface
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(0.6.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (count > 0) {
                        Box(
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .clip(CircleShape)
                                .background(MidnightSurfaceHigh)
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = TextSecondary
                            )
                        }
                    }
                }
                Text(
                    text = category.shortDesc,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    ),
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
