package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalPostOffice
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.PricingTier
import com.example.model.TrustStatus
import com.example.model.WebsiteCategory
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightGlass
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UnverifiedAmber
import com.example.ui.theme.UnverifiedAmberBg
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

@Composable
fun MidnightAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle top-right electric cyan radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.85f, size.height * 0.08f)
            )
            // Subtle mid-left soft violet radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SoftViolet.copy(alpha = 0.13f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.36f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.12f, size.height * 0.36f)
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MidnightBorder,
    containerColor: Color = MidnightGlass,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun WebsiteMonogramBadge(
    name: String,
    accentHex: Long,
    trustStatus: TrustStatus,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconKey: String = ""
) {
    val accentColor = Color(accentHex)
    val serviceIcon = serviceIconForKey(iconKey)
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "W"
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.28f),
                        MidnightSurfaceHigh
                    )
                )
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (serviceIcon != null) {
            Icon(
                imageVector = serviceIcon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(size * 0.52f)
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        if (trustStatus == TrustStatus.OFFICIAL || trustStatus == TrustStatus.VERIFIED) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(3.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (trustStatus == TrustStatus.OFFICIAL) OfficialGold else VerifiedGreen)
            )
        }
    }
}

fun serviceIconForKey(iconKey: String): ImageVector? = when (iconKey.trim().lowercase()) {
    "govt_portal" -> Icons.Rounded.Public
    "umang" -> Icons.Rounded.Apps
    "aadhaar" -> Icons.Rounded.Badge
    "digilocker" -> Icons.Rounded.AccountBalanceWallet
    "pan_tax" -> Icons.Rounded.ReceiptLong
    "passport" -> Icons.Rounded.FlightTakeoff
    "voter" -> Icons.Rounded.HowToVote
    "parivahan" -> Icons.Rounded.DirectionsCar
    "epfo" -> Icons.Rounded.Savings
    "eshram" -> Icons.Rounded.Engineering
    "pmkisan" -> Icons.Rounded.Agriculture
    "scholarship" -> Icons.Rounded.School
    "grievance" -> Icons.Rounded.SupportAgent
    "consumer" -> Icons.Rounded.ShoppingBag
    "cyber" -> Icons.Rounded.Shield
    "rti" -> Icons.Rounded.FindInPage
    "gst" -> Icons.Rounded.Payments
    "post" -> Icons.Rounded.LocalPostOffice
    "irctc" -> Icons.Rounded.Train
    "scheme" -> Icons.Rounded.Explore
    else -> null
}

@Composable
fun TrustStatusPill(
    status: TrustStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (status) {
        TrustStatus.OFFICIAL -> Triple(OfficialGoldBg, OfficialGold, Icons.Rounded.Security)
        TrustStatus.VERIFIED -> Triple(VerifiedGreenBg, VerifiedGreen, Icons.Rounded.Verified)
        TrustStatus.AI_DISCOVERED_REACHABLE -> Triple(
            ElectricCyan.copy(alpha = 0.14f),
            ElectricCyan,
            Icons.Rounded.Public
        )
        TrustStatus.UNVERIFIED -> Triple(UnverifiedAmberBg, UnverifiedAmber, Icons.Rounded.WarningAmber)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(0.75.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PricingPill(
    pricing: PricingTier,
    modifier: Modifier = Modifier
) {
    val (fg, bg) = when (pricing) {
        PricingTier.FREE, PricingTier.OFFICIAL_FREE ->
            VerifiedGreen to VerifiedGreen.copy(alpha = 0.12f)
        PricingTier.FREEMIUM ->
            ElectricCyan to ElectricCyan.copy(alpha = 0.12f)
        PricingTier.FREE_TRIAL ->
            SoftViolet to SoftViolet.copy(alpha = 0.14f)
        PricingTier.PAID, PricingTier.UNKNOWN ->
            TextSecondary to MidnightSurfaceHigh
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = pricing.label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun SkeletonWebsiteCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    val barColor = MidnightSurfaceHigh.copy(alpha = alpha)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = MidnightBorder
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(barColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(barColor)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(barColor)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(13.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(13.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(barColor)
            )
        }
    }
}

fun categoryIcon(category: WebsiteCategory): ImageVector = when (category) {
    WebsiteCategory.AI_TOOLS -> Icons.Rounded.AutoAwesome
    WebsiteCategory.ENTERTAINMENT -> Icons.Rounded.Movie
    WebsiteCategory.GOVERNMENT_SERVICES -> Icons.Rounded.AccountBalance
    WebsiteCategory.GAMING -> Icons.Rounded.SportsEsports
    WebsiteCategory.EDUCATION -> Icons.Rounded.School
    WebsiteCategory.IMAGE_DESIGN -> Icons.Rounded.Palette
    WebsiteCategory.AUDIO_MUSIC -> Icons.Rounded.GraphicEq
    WebsiteCategory.VIDEO_EDITING -> Icons.Rounded.Videocam
    WebsiteCategory.DOCUMENTS_PDF -> Icons.Rounded.Description
    WebsiteCategory.WEB_APP_DEV -> Icons.Rounded.Code
    WebsiteCategory.PRODUCTIVITY -> Icons.Rounded.Bolt
    WebsiteCategory.OTHER_SERVICES -> Icons.Rounded.Language
}

fun categoryAccentColor(category: WebsiteCategory): Color = when (category) {
    WebsiteCategory.AI_TOOLS -> ElectricCyan
    WebsiteCategory.ENTERTAINMENT -> Color(0xFFFF4D6D)
    WebsiteCategory.GOVERNMENT_SERVICES -> OfficialGold
    WebsiteCategory.GAMING -> Color(0xFF9D6BFF)
    WebsiteCategory.EDUCATION -> VerifiedGreen
    WebsiteCategory.IMAGE_DESIGN -> SoftViolet
    WebsiteCategory.AUDIO_MUSIC -> Color(0xFFB388FF)
    WebsiteCategory.VIDEO_EDITING -> Color(0xFFFF6E87)
    WebsiteCategory.DOCUMENTS_PDF -> Color(0xFFFF7043)
    WebsiteCategory.WEB_APP_DEV -> Color(0xFF38BDF8)
    WebsiteCategory.PRODUCTIVITY -> Color(0xFFA78BFA)
    WebsiteCategory.OTHER_SERVICES -> TextMuted
}
