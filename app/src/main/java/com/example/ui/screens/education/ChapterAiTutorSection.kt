package com.example.ui.screens.education

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiGeneratedLessonPack
import com.example.data.ai.EduAiFetchState
import com.example.data.ai.EduDoubtStreamState
import com.example.data.network.EducationalTopicSample
import com.example.ui.components.LiveTopicDiscoveryCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorCoralBg
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

data class DoubtTurnUi(
    val isUser: Boolean,
    val text: String,
    val badge: String? = null
)

@Composable
fun AiLessonStatusBanner(
    aiFetchState: EduAiFetchState,
    medium: String,
    onGenerateAiLesson: (forceRefresh: Boolean) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenInApp: (String, String) -> Unit
) {
    when (aiFetchState) {
        is EduAiFetchState.Idle -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftVioletContainer,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "AI Teacher Notes & Quiz Generator ($medium)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "Get easy step-by-step explanation, 5 revision notes, real-life example, and 3 interactive MCQs tailored to this chapter. Saved offline on your device after 1st load.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = { onGenerateAiLesson(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftViolet,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Teach Me This Chapter (Gemini AI)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        is EduAiFetchState.Loading -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftVioletContainer,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = SoftViolet,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                    Column {
                        Text(
                            text = "Gemini AI Teacher is writing your lesson...",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = if (aiFetchState.streamedChars > 0) {
                                "Preparing easy notes & MCQs (${aiFetchState.streamedChars} chars)..."
                            } else {
                                "Connecting with automatic flash-lite failover..."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
        is EduAiFetchState.Success -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VerifiedGreenBg,
                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (aiFetchState.fromCache) {
                                "Saved AI Lesson Loaded (0 Quota Used)"
                            } else {
                                "AI Lesson Ready (${aiFetchState.pack.modelUsed})"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = VerifiedGreen
                        )
                        Text(
                            text = "Check Explanation, Notes, Topics & Practice MCQs tabs below.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = { onGenerateAiLesson(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Regenerate AI Lesson",
                            tint = VerifiedGreen
                        )
                    }
                }
            }
        }
        is EduAiFetchState.ErrorWithWebBackup -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = OfficialGoldBg,
                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Gemini Fallback Active — Live Web Study Backup",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = OfficialGold
                            )
                        }
                        Text(
                            text = aiFetchState.aiErrorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        OutlinedButton(
                            onClick = { onGenerateAiLesson(true) },
                            border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Retry Gemini AI", color = OfficialGold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                aiFetchState.webBackup?.let { backup ->
                    LiveTopicDiscoveryCard(
                        sample = backup,
                        isSearchingLive = false,
                        query = backup.title,
                        onOpenInApp = onOpenInApp,
                        onOpenExternal = onOpenUrl
                    )
                }
            }
        }
    }
}

@Composable
fun AiGeneratedMcqsSection(
    pack: AiGeneratedLessonPack,
    selectedAnswers: Map<String, Int>,
    onSelectOption: (String, Int) -> Unit
) {
    if (pack.practiceMcqs.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "AI Teacher Chapter Quiz (${pack.modelUsed})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SoftViolet
        )
        pack.practiceMcqs.forEachIndexed { idx, mcq ->
            val qKey = "ai_mcq_$idx"
            val selectedOpt = selectedAnswers[qKey]
            val hasAnswered = selectedOpt != null
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Q${idx + 1}: ${mcq.question}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    mcq.options.forEachIndexed { optIdx, optText ->
                        val isCorrect = optIdx == mcq.correctIndex
                        val isSelected = selectedOpt == optIdx
                        val (bg, border, txtColor) = when {
                            !hasAnswered -> Triple(MidnightSurfaceHigh, MidnightBorder, TextPrimary)
                            isSelected && isCorrect -> Triple(VerifiedGreenBg, VerifiedGreen, VerifiedGreen)
                            isSelected && !isCorrect -> Triple(ErrorCoralBg, ErrorCoral, ErrorCoral)
                            isCorrect -> Triple(VerifiedGreenBg, VerifiedGreen.copy(alpha = 0.5f), VerifiedGreen)
                            else -> Triple(MidnightSurfaceHigh, MidnightBorder, TextMuted)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = BorderStroke(1.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !hasAnswered) { onSelectOption(qKey, optIdx) }
                        ) {
                            Text(
                                text = "${('A' + optIdx)}. $optText",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = txtColor,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    if (hasAnswered) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MidnightSurfaceHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Explanation: ${mcq.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChapterAiDoubtSection(
    chapterTitle: String,
    medium: String,
    doubtQuery: String,
    onQueryChange: (String) -> Unit,
    doubtHistory: List<DoubtTurnUi>,
    doubtStreamState: EduDoubtStreamState,
    onAskDoubt: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenInApp: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SoftVioletContainer,
            border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SoftViolet, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Ask Your Doubt — AI Tutor ($medium)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
                Text(
                    text = "Koi bhi topic mushkil lage toh poochho (e.g. 'Isko simple Hindi me samjhao' ya 'Important numerical solve karo'). Agar Gemini limit aa jaaye toh automatic Live Web backup chalega.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                OutlinedTextField(
                    value = doubtQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Ask any doubt on $chapterTitle...", color = TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (doubtQuery.isNotBlank()) onAskDoubt(doubtQuery)
                    }),
                    trailingIcon = {
                        IconButton(
                            onClick = { if (doubtQuery.isNotBlank()) onAskDoubt(doubtQuery) },
                            enabled = doubtQuery.isNotBlank() && doubtStreamState !is EduDoubtStreamState.Loading && doubtStreamState !is EduDoubtStreamState.Streaming
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send Doubt",
                                tint = ElectricCyan
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftViolet,
                        unfocusedBorderColor = MidnightBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = MidnightBg,
                        unfocusedContainerColor = MidnightBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Conversation turns
        doubtHistory.forEach { turn ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (turn.isUser) ElectricCyanContainer else MidnightSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (turn.isUser) ElectricCyan.copy(alpha = 0.45f) else MidnightBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (turn.isUser) "You" else (turn.badge ?: "AI Teacher"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (turn.isUser) ElectricCyan else SoftViolet
                    )
                    Text(
                        text = turn.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }

        when (doubtStreamState) {
            is EduDoubtStreamState.Loading -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = SoftViolet, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("AI Teacher is thinking...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
            is EduDoubtStreamState.Streaming -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightSurfaceElevated,
                    border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("AI Teacher (Streaming...)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SoftViolet)
                        Text(doubtStreamState.text, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }
            is EduDoubtStreamState.Error -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = OfficialGoldBg,
                    border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = doubtStreamState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = OfficialGold
                        )
                    }
                }
                doubtStreamState.webBackup?.let { backup ->
                    LiveTopicDiscoveryCard(
                        sample = backup,
                        isSearchingLive = false,
                        query = backup.title,
                        onOpenInApp = onOpenInApp,
                        onOpenExternal = onOpenUrl
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
fun LiveWebBackupChapterCard(
    liveSample: EducationalTopicSample?,
    isFetching: Boolean,
    onOpenUrl: (String) -> Unit,
    onOpenInApp: (String, String) -> Unit
) {
    when {
        isFetching && liveSample == null -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MidnightSurfaceElevated,
                border = BorderStroke(1.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Loading live NCERT/Wikipedia chapter notes...",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
        liveSample != null -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Live Keyless Internet Notes (0 AI Quota Used)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                }
                LiveTopicDiscoveryCard(
                    sample = liveSample,
                    isSearchingLive = isFetching,
                    query = liveSample.title,
                    onOpenInApp = onOpenInApp,
                    onOpenExternal = onOpenUrl
                )
            }
        }
    }
}
