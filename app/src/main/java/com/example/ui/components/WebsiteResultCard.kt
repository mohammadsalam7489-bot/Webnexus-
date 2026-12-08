package com.example.ui.components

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
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UnverifiedAmber
import com.example.ui.theme.UnverifiedAmberBg

@Composable
fun WebsiteResultCard(
    website: WebsiteEntry,
    onOpenWebsite: (WebsiteEntry) -> Unit,
    onShowDetails: (WebsiteEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = Color(website.accentHex)
    val borderColor = when (website.trustStatus) {
        TrustStatus.OFFICIAL -> Color(0x55FFC857)
        TrustStatus.VERIFIED -> MidnightBorderBright
        TrustStatus.AI_DISCOVERED_REACHABLE -> MidnightBorder
        TrustStatus.UNVERIFIED -> UnverifiedAmber.copy(alpha = 0.45f)
    }
    val isGov = website.category == WebsiteCategory.GOVERNMENT_SERVICES

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onShowDetails(website) }
            .testTag("website_card_${website.id}"),
        borderColor = borderColor,
        cornerRadius = 22.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Rich Visual Website Banner with Icon Badge, Name, Domain & Trust Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
            ) {
                Image(
                    painter = painterResource(id = categoryBannerDrawable(website.category)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.16f),
                                    Color(0x55060B18),
                                    MidnightSurface.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                // Top-right trust status pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    TrustStatusPill(status = website.trustStatus)
                }

                // Bottom-left Icon + Title + Clean Domain
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WebsiteMonogramBadge(
                        name = website.name,
                        accentHex = website.accentHex,
                        trustStatus = website.trustStatus,
                        iconKey = website.iconKey,
                        category = website.category,
                        subcategory = website.subcategory,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = website.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = website.domain,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. Concise Body + Primary Action Row (no extra text clutter)
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (website.matchReason.isNotBlank() && website.matchReason != website.description) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricCyan.copy(alpha = 0.08f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = website.matchReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = website.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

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
                            text = "Link disabled pending verification.",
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
                            text = "Check domain before sharing personal data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = UnverifiedAmber
                        )
                    }
                }

                // Compact Info button + wide CTA button (prevents button text truncation)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedIconButton(
                        onClick = { onShowDetails(website) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MidnightBorder),
                        colors = IconButtonDefaults.outlinedIconButtonColors(
                            containerColor = MidnightSurfaceElevated,
                            contentColor = TextSecondary
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("details_button_${website.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Details for ${website.name}",
                            modifier = Modifier.size(20.dp)
                        )
                    }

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
}
