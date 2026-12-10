package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.network.WebsitePreviewLookupService
import com.example.model.WebsiteEntry
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VerifiedGreen
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue

@Composable
fun LiveWebsiteHeroCarousel(
    sites: List<WebsiteEntry>,
    previewUrls: Map<String, String> = emptyMap(),
    onOpenWebsite: (WebsiteEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val orderedSites = remember(sites) {
        interleaveSitesByCategory(sites.filter { it.isEnabled })
    }

    if (orderedSites.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { orderedSites.size })

    val infiniteTransition = rememberInfiniteTransition(label = "live_carousel_fx")
    val liveDotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )

    // Pure auto-slide loop: automatically slides across every website image continuously
    LaunchedEffect(orderedSites.size) {
        if (orderedSites.size <= 1) return@LaunchedEffect
        while (true) {
            delay(2300L)
            val nextPage = (pagerState.currentPage + 1) % orderedSites.size
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_live_website_carousel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val site = orderedSites[page]
            val pageOffset = (
                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                ).absoluteValue.coerceIn(0f, 1f)
            val cardScale = 1f - (0.04f * pageOffset)
            val cardAlpha = 1f - (0.25f * pageOffset)

            val imageUrl = previewUrls[site.id]
                ?: WebsitePreviewLookupService.liveScreenshotUrl(site.officialUrl)

            LiveWebsiteImageSlide(
                site = site,
                previewImageUrl = imageUrl,
                onClick = { onOpenWebsite(site) },
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
            )
        }

        // Compact Auto-Slide Live Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(VerifiedGreen.copy(alpha = liveDotAlpha))
                )
                Text(
                    text = "AUTO SLIDE • ${orderedSites.size} Websites",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ElectricCyan
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val visibleDots = minOf(7, orderedSites.size)
                val activeSlot = if (orderedSites.size <= visibleDots) {
                    pagerState.currentPage
                } else {
                    (pagerState.currentPage * (visibleDots - 1)) / (orderedSites.size - 1)
                }
                for (dot in 0 until visibleDots) {
                    val isActive = dot == activeSlot
                    val dotWidth by animateDpAsState(
                        targetValue = if (isActive) 18.dp else 6.dp,
                        animationSpec = tween(250),
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(
                                if (isActive) ElectricCyan else MidnightBorder.copy(alpha = 0.65f)
                            )
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${pagerState.currentPage + 1}/${orderedSites.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun LiveWebsiteImageSlide(
    site: WebsiteEntry,
    previewImageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accent = categoryAccentColor(site.category)
    val fallbackBanner = categoryBannerDrawable(site.category)

    val request = remember(previewImageUrl) {
        ImageRequest.Builder(context)
            .data(previewImageUrl)
            .addHeader(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
            )
            .crossfade(350)
            .build()
    }

    Surface(
        modifier = modifier
            .height(178.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("hero_slide_card_${site.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MidnightSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Real Website Image (OG preview or live website screenshot) with favicon + banner fallback
            SubcomposeAsyncImage(
                model = request,
                contentDescription = site.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    WebsiteFallbackVisual(
                        site = site,
                        bannerRes = fallbackBanner,
                        accent = accent
                    )
                },
                error = {
                    WebsiteFallbackVisual(
                        site = site,
                        bannerRes = fallbackBanner,
                        accent = accent
                    )
                }
            )

            // Clean bottom-only gradient scrim so the real website image stays bright & clear above
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(86.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MidnightBg.copy(alpha = 0.84f),
                                MidnightBg.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            // Top-right trust pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                TrustStatusPill(status = site.trustStatus)
            }

            // Compact bottom bar: website badge + name + domain + open icon
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WebsiteMonogramBadge(
                    name = site.name,
                    accentHex = site.accentHex,
                    trustStatus = site.trustStatus,
                    size = 36.dp,
                    iconKey = site.iconKey,
                    category = site.category,
                    subcategory = site.subcategory
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = site.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = site.domain,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Open ${site.name}",
                    tint = ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun WebsiteFallbackVisual(
    site: WebsiteEntry,
    bannerRes: Int,
    accent: Color
) {
    val context = LocalContext.current
    val faviconRequest = remember(site.domain) {
        ImageRequest.Builder(context)
            .data(WebsitePreviewLookupService.highResFaviconUrl(site.domain))
            .crossfade(250)
            .build()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightSurface)
    ) {
        Image(
            painter = painterResource(id = bannerRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.35f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.25f),
                            MidnightBg.copy(alpha = 0.72f)
                        )
                    )
                )
        )
        // High-res real site favicon centered while full screenshot loads or if blocked
        AsyncImage(
            model = faviconRequest,
            contentDescription = site.name,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 26.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
        )
    }
}

private fun interleaveSitesByCategory(sites: List<WebsiteEntry>): List<WebsiteEntry> {
    if (sites.isEmpty()) return emptyList()
    val queues = sites.groupBy { it.category }
        .values
        .map { ArrayDeque(it) }
    val result = ArrayList<WebsiteEntry>(sites.size)
    while (result.size < sites.size) {
        var addedInPass = false
        for (queue in queues) {
            if (queue.isNotEmpty()) {
                result.add(queue.removeFirst())
                addedInPass = true
            }
        }
        if (!addedInPass) break
    }
    return result
}
