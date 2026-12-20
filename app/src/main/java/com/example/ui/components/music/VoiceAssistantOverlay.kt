package com.example.ui.components.music

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MusicTrack
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import com.example.voice.AssistantPhase
import com.example.voice.VoiceAssistantUiState
import com.example.voice.context.VoiceTurn
import com.example.voice.context.VoiceTurnRole
import com.example.voice.stt.VoiceLanguageOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAssistantOverlay(
    uiState: VoiceAssistantUiState,
    hasMicPermission: Boolean,
    onToggleWakeWord: (Boolean) -> Unit,
    onSelectLanguage: (VoiceLanguageOption) -> Unit,
    onTapOrb: () -> Unit,
    onSubmitText: (String) -> Unit,
    onPlayAttachedTrack: (MusicTrack) -> Unit,
    onClearConversation: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var typedInput by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()
    val turns = uiState.conversationState.turns

    LaunchedEffect(turns.size, uiState.partialTranscript) {
        if (turns.isNotEmpty()) {
            chatListState.animateScrollToItem((turns.size - 1).coerceAtLeast(0))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurfaceElevated,
        contentColor = TextPrimary,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 520.dp, max = 720.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar: Branding + Clear + Dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NaxoraVoiceVisualizerOrb(
                        phase = uiState.phase,
                        rmsLevel = uiState.micRmsLevel,
                        size = 48.dp
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "NAXORA VOICE",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ElectricCyanContainer,
                                border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "13+ LANGUAGES",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = uiState.statusHeadline,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.phase == AssistantPhase.ERROR) ErrorCoral else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (turns.isNotEmpty()) {
                        IconButton(
                            onClick = onClearConversation,
                            modifier = Modifier.testTag("voice_clear_chat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Clear conversation",
                                tint = TextSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("voice_overlay_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Naxora Voice",
                            tint = TextPrimary
                        )
                    }
                }
            }

            // Hands-Free "Hey Naxora" Wake Word Control (Foreground Service for Home Screen)
            val context = androidx.compose.ui.platform.LocalContext.current
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (uiState.isWakeWordActive) VerifiedGreenBg else MidnightSurfaceHigh,
                border = BorderStroke(
                    1.dp,
                    if (uiState.isWakeWordActive) VerifiedGreen.copy(alpha = 0.7f) else MidnightBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "\"Hey Naxora\" Hands-Free",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (uiState.isWakeWordActive) VerifiedGreen else TextPrimary
                            )
                            Text(
                                text = if (!hasMicPermission) {
                                    "Allow mic permission to activate anytime"
                                } else if (uiState.isWakeWordActive) {
                                    "Active on Home Screen (keep notification ON)"
                                } else {
                                    "OFF for stutter-free music • Turn ON when needed"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Switch(
                            checked = uiState.isWakeWordActive,
                            onCheckedChange = onToggleWakeWord,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TextOnAccent,
                                checkedTrackColor = VerifiedGreen,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = MidnightBg
                            ),
                            modifier = Modifier.testTag("voice_wake_word_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Note: Android OS restricts screen-off wake word to built-in Google Assistant.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            maxLines = 2
                        )
                        androidx.compose.material3.OutlinedButton(
                            onClick = {
                                runCatching {
                                    val intent = android.content.Intent(
                                        android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                                    ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MidnightBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_battery_fix_btn")
                        ) {
                            Text(
                                text = "Keep Alive",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }

            // Multilingual Selector Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(VoiceLanguageOption.entries, key = { it.name }) { lang ->
                    val selected = uiState.selectedLanguage == lang
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang.shortLabel, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyanContainer,
                            selectedLabelColor = ElectricCyan,
                            containerColor = MidnightSurfaceHigh,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MidnightBorder,
                            selectedBorderColor = ElectricCyan.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }

            // Centerpiece Reactive Listening Orb + Audio Visualizer when active
            val showCenterVisualizer = uiState.phase == AssistantPhase.LISTENING_COMMAND ||
                uiState.phase == AssistantPhase.GREETING_SPEAKING ||
                uiState.phase == AssistantPhase.SPEAKING_RESPONSE ||
                uiState.phase == AssistantPhase.THINKING ||
                uiState.phase == AssistantPhase.EXECUTING_MUSIC

            AnimatedVisibility(
                visible = showCenterVisualizer,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = androidx.compose.ui.graphics.Color(0xFF14082E),
                    border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.48f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NaxoraVoiceVisualizerOrb(
                            phase = uiState.phase,
                            rmsLevel = uiState.micRmsLevel,
                            size = 116.dp
                        )
                        NaxoraVoiceReactiveBars(
                            phase = uiState.phase,
                            rmsLevel = uiState.micRmsLevel,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        if (uiState.partialTranscript.isNotBlank() && uiState.phase == AssistantPhase.LISTENING_COMMAND) {
                            Text(
                                text = "\"${uiState.partialTranscript}\"",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }

            // Conversation Feed
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MidnightSurface)
                    .padding(10.dp)
            ) {
                if (turns.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Just speak naturally — no fixed commands needed!",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        val samplePrompts = listOf(
                            "\"Hey Naxora, please play a party song by Yo Yo Honey Singh.\"",
                            "\"Koi Punjabi gaana chalao.\"",
                            "\"Mujhe Arijit Singh ke sad songs sunne hain.\"",
                            "\"I want some party music.\" (Multi-turn conversation!)",
                            "\"Agla gaana chalao\" / \"Volume thoda kam karo\""
                        )
                        samplePrompts.forEach { sample ->
                            Surface(
                                onClick = {
                                    val cleanSample = sample.substringBefore(" (").trim().trim('"')
                                    onSubmitText(cleanSample)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightSurfaceElevated,
                                border = BorderStroke(0.8.dp, MidnightBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = chatListState,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(turns, key = { it.id }) { turn ->
                            VoiceTurnBubble(
                                turn = turn,
                                onPlayTrack = onPlayAttachedTrack
                            )
                        }
                    }
                }
            }

            // Pending Clarification Suggestion Chips (for multi-turn conversation)
            val pendingOpts = uiState.conversationState.pendingOptions
            if (pendingOpts.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(pendingOpts) { option ->
                        Surface(
                            onClick = { onSubmitText(option) },
                            shape = RoundedCornerShape(999.dp),
                            color = SoftVioletContainer,
                            border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.7f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Quick Action Chips
            val quickVoicePrompts = remember {
                listOf(
                    "Party music",
                    "Punjabi hits",
                    "Arijit sad songs",
                    "Discover Weekly",
                    "Next song",
                    "Volume down"
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickVoicePrompts) { prompt ->
                    Surface(
                        onClick = { onSubmitText(prompt) },
                        shape = RoundedCornerShape(999.dp),
                        color = MidnightSurfaceHigh,
                        border = BorderStroke(0.8.dp, MidnightBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Bottom Input Bar + Giant Voice Orb CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, MidnightBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                            if (typedInput.isEmpty()) {
                                Text(
                                    text = "Ask Naxora or type song / mood...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = typedInput,
                                onValueChange = { typedInput = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                cursorBrush = SolidColor(ElectricCyan),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = {
                                    if (typedInput.isNotBlank()) {
                                        val msg = typedInput
                                        typedInput = ""
                                        onSubmitText(msg)
                                    }
                                }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voice_text_input")
                            )
                        }
                        IconButton(
                            onClick = {
                                if (typedInput.isNotBlank()) {
                                    val msg = typedInput
                                    typedInput = ""
                                    onSubmitText(msg)
                                }
                            },
                            modifier = Modifier.testTag("voice_text_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send voice text prompt",
                                tint = if (typedInput.isNotBlank()) ElectricCyan else TextMuted
                            )
                        }
                    }
                }

                val isBusyOrListening = uiState.phase == AssistantPhase.LISTENING_COMMAND ||
                    uiState.phase == AssistantPhase.SPEAKING_RESPONSE ||
                    uiState.phase == AssistantPhase.GREETING_SPEAKING
                Surface(
                    onClick = onTapOrb,
                    shape = CircleShape,
                    color = if (isBusyOrListening) ErrorCoral else ElectricCyan,
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("voice_orb_talk_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isBusyOrListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isBusyOrListening) "Stop listening" else "Talk to Naxora",
                            tint = TextOnAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceTurnBubble(
    turn: VoiceTurn,
    onPlayTrack: (MusicTrack) -> Unit
) {
    val isUser = turn.role == VoiceTurnRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) ElectricCyanContainer else MidnightSurfaceElevated,
            border = BorderStroke(
                0.8.dp,
                if (isUser) ElectricCyan.copy(alpha = 0.55f) else MidnightBorder
            ),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isUser) "You" else "Naxora",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (isUser) ElectricCyan else VerifiedGreen
                    )
                    turn.statusBadge?.let { badge ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = VerifiedGreenBg
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = VerifiedGreen,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = turn.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )

                turn.attachedTrack?.let { track ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightBg)
                            .clickable { onPlayTrack(track) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = VerifiedGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play track",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
