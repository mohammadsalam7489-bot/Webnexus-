package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TrustStatus
import com.example.model.WebsiteCategory
import com.example.model.WebsiteEntry
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightBorderBright
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UnverifiedAmber
import com.example.ui.theme.UnverifiedAmberBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebsiteResultCard(
    website: WebsiteEntry,
    onOpenWebsite: (WebsiteEntry) -> Unit,
    onShowDetails: (WebsiteEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when (website.trustStatus) {
        TrustStatus.OFFICIAL -> Color(0x55FFC857)
        TrustStatus.VERIFIED -> MidnightBorderBright
        TrustStatus.AI_DISCOVERED_REACHABLE -> MidnightBorder
        TrustStatus.UNVERIFIED -> UnverifiedAmber.copy(alpha = 0.45f)
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onShowDetails(website) }
            .testTag("website_card_${website.id}"),
        borderColor = borderColor,
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row: Logo monogram + Name/Domain + Trust Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WebsiteMonogramBadge(
                    name = website.name,
                    accentHex = website.accentHex,
                    trustStatus = website.trustStatus,
                    iconKey = website.iconKey
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = website.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${website.domain} • ${website.subcategory}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (website.departmentOrAgency.isNotBlank()) {
                        Text(
                            text = website.departmentOrAgency,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Trust & Pricing badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TrustStatusPill(status = website.trustStatus)
                PricingPill(pricing = website.pricing)
            }

            // AI match reason callout (if present)
            if (website.matchReason.isNotBlank() && website.matchReason != website.description) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricCyan.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(14.dp)
                    )
                    Text(
                        text = website.matchReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Plain-language description
            Text(
                text = website.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // Key features preview
            if (website.features.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    website.features.take(3).forEach { feature ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MidnightSurfaceHigh,
                            border = BorderStroke(0.75.dp, MidnightBorder)
                        ) {
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.88f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Pricing note
            if (website.pricingNote.isNotBlank()) {
                Text(
                    text = "Pricing: ${website.pricingNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Destination URL preview for Govt services before navigation
            if (website.category == WebsiteCategory.GOVERNMENT_SERVICES) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightSurfaceHigh,
                    border = BorderStroke(0.75.dp, Color(0x40FFC857)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Official destination: ${website.officialUrl}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFD57E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Disabled / Unverified advisory banner
            if (!website.isEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(UnverifiedAmberBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = UnverifiedAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Link temporarily disabled because destination verification failed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = UnverifiedAmber
                    )
                }
            } else if (website.trustStatus == TrustStatus.UNVERIFIED) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(UnverifiedAmberBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = UnverifiedAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Newly discovered site. Verify domain before sharing personal data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = UnverifiedAmber
                    )
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onShowDetails(website) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("details_button_${website.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }

                val isGov = website.category == WebsiteCategory.GOVERNMENT_SERVICES
                Button(
                    onClick = { onOpenWebsite(website) },
                    enabled = website.isEnabled,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = TextOnAccent,
                        disabledContainerColor = MidnightSurfaceHigh,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (website.isEnabled) {
                                Brush.linearGradient(listOf(ElectricCyan, SoftViolet))
                            } else {
                                Brush.linearGradient(listOf(MidnightSurfaceHigh, MidnightSurfaceHigh))
                            }
                        )
                        .testTag("open_website_button_${website.id}")
                ) {
                    Text(
                        text = if (!website.isEnabled) {
                            "Link Disabled"
                        } else if (isGov) {
                            stringResource(R.string.open_official_website)
                        } else {
                            stringResource(R.string.open_website)
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (website.isEnabled) TextOnAccent else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (website.isEnabled) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = TextOnAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
