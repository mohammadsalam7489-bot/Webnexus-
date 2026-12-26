package com.example.ui.components.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.update.GitHubReleaseInfo
import com.example.data.update.GitHubUpdateLogic
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

/**
 * Clean M3 dialog alerting the user when a newer Naxora Music APK release is live on GitHub,
 * with direct link buttons for instant download or opening the full GitHub release page.
 */
@Composable
fun UpdateAvailableDialog(
    release: GitHubReleaseInfo,
    currentVersion: String,
    onDownloadUpdate: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onDismissLater: () -> Unit
) {
    val currentDisplay = GitHubUpdateLogic.formatDisplayVersion(currentVersion)
    val latestDisplay = GitHubUpdateLogic.formatDisplayVersion(release.tagName)

    Dialog(onDismissRequest = onDismissLater) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1B1B1F),
            border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("github_update_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(VerifiedGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "New update available",
                            tint = VerifiedGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "New Update Available",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentDisplay,
                                fontSize = 12.5.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "→",
                                fontSize = 12.5.sp,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = VerifiedGreen.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = latestDisplay,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerifiedGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF25252B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (release.publishedAt.isNotBlank()) {
                                "What's new • ${release.publishedAt}"
                            } else {
                                "What's new"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerifiedGreen
                        )
                        Text(
                            text = release.notes,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFFE6E6EA)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDownloadUpdate,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerifiedGreen,
                            contentColor = TextOnAccent
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("github_update_download_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (release.apkDownloadUrl != null) "Download Latest APK" else "Get Latest Update",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp
                        )
                    }

                    if (release.apkDownloadUrl != null) {
                        OutlinedButton(
                            onClick = onOpenReleasePage,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("github_update_open_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "View on GitHub Releases",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = onDismissLater,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("github_update_later_btn")
                        ) {
                            Text(
                                text = "Later",
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
