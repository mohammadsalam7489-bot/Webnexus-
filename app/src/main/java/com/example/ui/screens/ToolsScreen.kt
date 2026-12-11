package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GovtGuidesData
import com.example.data.local.GovtTaskGuide
import com.example.data.network.LinkCheckResult
import com.example.data.network.LinkVerifier
import com.example.ui.components.GlassCard
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorCoralBg
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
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
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg
import com.example.util.CompressedMediaResult
import com.example.util.DeviceImageCompressor
import com.example.util.LinkSafetyReport
import com.example.util.LinkSafetyVerdict
import com.example.util.ScamLinkAnalyzer
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class DeviceToolTab(val label: String) {
    SCAM_CHECKER("Scam Check"),
    PHOTO_COMPRESSOR("Photo & PDF KB"),
    DOC_GUIDES("Form Guides")
}

@Composable
fun ToolsScreen(
    initialTab: DeviceToolTab = DeviceToolTab.SCAM_CHECKER,
    onOpenOfficialUrl: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var activeTool by rememberSaveable(initialTab) { mutableStateOf(initialTab) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar + Privacy Badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MidnightSurfaceElevated)
                            .testTag("tools_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "On-Device Utility Kit",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "100% Local Processing • Zero Cloud Storage",
                            style = MaterialTheme.typography.labelMedium,
                            color = VerifiedGreen
                        )
                    }
                }
            }

            // Tool Switcher Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DeviceToolTab.entries.forEach { tab ->
                        val selected = activeTool == tab
                        val accent = when (tab) {
                            DeviceToolTab.SCAM_CHECKER -> ElectricCyan
                            DeviceToolTab.PHOTO_COMPRESSOR -> SoftViolet
                            DeviceToolTab.DOC_GUIDES -> OfficialGold
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { activeTool = tab },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.16f),
                                selectedLabelColor = accent,
                                containerColor = MidnightSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MidnightBorder,
                                selectedBorderColor = accent.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tool_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (activeTool) {
                DeviceToolTab.SCAM_CHECKER -> item {
                    ScamCheckerSection(onOpenSafeUrl = onOpenOfficialUrl)
                }

                DeviceToolTab.PHOTO_COMPRESSOR -> item {
                    MediaCompressorSection()
                }

                DeviceToolTab.DOC_GUIDES -> {
                    items(GovtGuidesData.guides, key = { it.id }) { guide ->
                        GovtGuideExpandableCard(
                            guide = guide,
                            onOpenOfficialPortal = onOpenOfficialUrl,
                            onOpenCompressor = { activeTool = DeviceToolTab.PHOTO_COMPRESSOR }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScamCheckerSection(
    onOpenSafeUrl: (String) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val verifier = remember { LinkVerifier() }

    var inputUrl by rememberSaveable { mutableStateOf("") }
    var report by remember { mutableStateOf<LinkSafetyReport?>(null) }
    var isProbingLive by remember { mutableStateOf(false) }
    var liveProbeResult by remember { mutableStateOf<LinkCheckResult?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(borderColor = ElectricCyan.copy(alpha = 0.35f)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ElectricCyanContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Scam & Phishing Link Scanner",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Paste WhatsApp/SMS links before opening. Nothing is saved.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, MidnightBorderBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (inputUrl.isEmpty()) {
                                Text(
                                    text = "Paste link (e.g. https://uidai.gov.in or SMS link)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            BasicTextField(
                                value = inputUrl,
                                onValueChange = {
                                    inputUrl = it
                                    liveProbeResult = null
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                cursorBrush = SolidColor(ElectricCyan),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        report = ScamLinkAnalyzer.analyze(inputUrl)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("scam_link_input")
                            )
                        }
                        if (inputUrl.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    inputUrl = ""
                                    report = null
                                    liveProbeResult = null
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear URL",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    val pasted = cm?.primaryClip?.getItemAt(0)?.text?.toString().orEmpty().trim()
                                    if (pasted.isNotBlank()) {
                                        inputUrl = pasted
                                        report = ScamLinkAnalyzer.analyze(pasted)
                                        liveProbeResult = null
                                    } else {
                                        Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = "Paste copied link",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Test Official UIDAI" to "https://uidai.gov.in/",
                        "Test Fake PM-Kisan" to "http://pm-kisan-free-money.tk/claim.apk",
                        "Test Shortener" to "https://bit.ly/kyc-update-alert"
                    ).forEach { (label, sample) ->
                        Surface(
                            onClick = {
                                inputUrl = sample
                                liveProbeResult = null
                                report = ScamLinkAnalyzer.analyze(sample)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MidnightSurfaceElevated,
                            border = BorderStroke(1.dp, MidnightBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        liveProbeResult = null
                        report = ScamLinkAnalyzer.analyze(inputUrl)
                    },
                    enabled = inputUrl.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("scam_link_scan_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scan Link on Device",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        report?.let { res ->
            val (bg, fg, icon) = when (res.verdict) {
                LinkSafetyVerdict.OFFICIAL_SAFE -> Triple(VerifiedGreenBg, VerifiedGreen, Icons.Rounded.VerifiedUser)
                LinkSafetyVerdict.LIKELY_SAFE -> Triple(ElectricCyanContainer, ElectricCyan, Icons.Rounded.CheckCircle)
                LinkSafetyVerdict.CAUTION -> Triple(OfficialGoldBg, OfficialGold, Icons.Rounded.Warning)
                LinkSafetyVerdict.HIGH_RISK -> Triple(ErrorCoralBg, ErrorCoral, Icons.Rounded.Dangerous)
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scam_link_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = fg)
                        Column {
                            Text(
                                text = res.verdict.label,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = fg
                            )
                            if (res.host.isNotBlank()) {
                                Text(
                                    text = "Domain: ${res.host}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Text(
                        text = res.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )

                    if (res.checks.isNotEmpty()) {
                        HorizontalDivider(color = fg.copy(alpha = 0.25f))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            res.checks.forEach { check ->
                                Text(
                                    text = "• $check",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (res.verdict != LinkSafetyVerdict.HIGH_RISK && res.normalizedUrl.startsWith("https://")) {
                            OutlinedButton(
                                onClick = {
                                    if (!isProbingLive) {
                                        scope.launch {
                                            isProbingLive = true
                                            liveProbeResult = verifier.verifyLiveReachability(res.normalizedUrl)
                                            isProbingLive = false
                                        }
                                    }
                                },
                                border = BorderStroke(1.dp, fg.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                if (isProbingLive) {
                                    CircularProgressIndicator(
                                        color = fg,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text("Check Live Redirect", color = fg, maxLines = 1)
                                }
                            }
                        }

                        if (res.verdict == LinkSafetyVerdict.OFFICIAL_SAFE) {
                            Button(
                                onClick = { onOpenSafeUrl(res.normalizedUrl) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VerifiedGreen,
                                    contentColor = TextOnAccent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Open Safely", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    liveProbeResult?.let { probe ->
                        Text(
                            text = buildString {
                                append("Live Probe: ")
                                append(if (probe.isReachable) "Reachable" else "Unverified / Blocked")
                                if (probe.httpCode != null) append(" (HTTP ${probe.httpCode})")
                                if (probe.finalHost.isNotBlank()) append(" -> ${probe.finalHost}")
                                if (probe.unexpectedRedirect) append(" [WARNING: Redirected to different host!]")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (probe.unexpectedRedirect) ErrorCoral else TextPrimary
                        )
                    }
                }
            }
        }
    }
}

private data class CompressorPreset(
    val label: String,
    val targetKb: Int,
    val isPdf: Boolean
)

private val COMPRESSOR_PRESETS = listOf(
    CompressorPreset("Photo (45 KB)", 45, false),
    CompressorPreset("Sign (18 KB)", 18, false),
    CompressorPreset("ID JPG (95 KB)", 95, false),
    CompressorPreset("Form PDF (180 KB)", 180, true)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MediaCompressorSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var targetKbSlider by rememberSaveable { mutableFloatStateOf(45f) }
    var outputAsPdf by rememberSaveable { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<CompressedMediaResult?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            statusMessage = null
        }
    }

    // Zero-permission SAF fallback for Android 7-9 (API 24-28)
    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destUri ->
        val data = result?.compressedBytes
        if (destUri != null && data != null) {
            scope.launch {
                runCatching {
                    DeviceImageCompressor.writeBytesToUri(context, destUri, data)
                }.onSuccess {
                    statusMessage = "Saved directly to your selected folder."
                }.onFailure { err ->
                    statusMessage = err.message ?: "Save failed."
                }
            }
        }
    }

    // Re-compress automatically when image or slider/mode changes
    LaunchedEffect(selectedUri, targetKbSlider, outputAsPdf) {
        val uri = selectedUri ?: return@LaunchedEffect
        isProcessing = true
        runCatching {
            val kb = targetKbSlider.roundToInt().coerceIn(10, 400)
            if (outputAsPdf) {
                DeviceImageCompressor.createPdfFromImageUri(context, uri, kb)
            } else {
                DeviceImageCompressor.compressImageToTargetKb(context, uri, kb)
            }
        }.onSuccess { res ->
            result = res
        }.onFailure { err ->
            statusMessage = err.message ?: "Unable to compress image."
        }
        isProcessing = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassCard(borderColor = SoftViolet.copy(alpha = 0.4f)) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SoftViolet.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Compress,
                            contentDescription = null,
                            tint = SoftViolet
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline Photo & Form PDF KB Resizer",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Runs 100% in phone memory — your photos never leave your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftViolet,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_photo_for_compress")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedUri == null) "Select Photo / Signature" else "Pick Another Image",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Text(
                    text = "Quick Form Presets",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    COMPRESSOR_PRESETS.forEach { preset ->
                        val isActive = targetKbSlider.roundToInt() == preset.targetKb && outputAsPdf == preset.isPdf
                        FilterChip(
                            selected = isActive,
                            onClick = {
                                targetKbSlider = preset.targetKb.toFloat()
                                outputAsPdf = preset.isPdf
                            },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoftViolet.copy(alpha = 0.2f),
                                selectedLabelColor = SoftViolet,
                                containerColor = MidnightSurfaceHigh,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Target Max Size",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "${targetKbSlider.roundToInt()} KB (${if (outputAsPdf) "PDF" else "JPG"})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SoftViolet
                        )
                    }
                    Slider(
                        value = targetKbSlider,
                        onValueChange = { targetKbSlider = it },
                        valueRange = 10f..350f,
                        colors = SliderDefaults.colors(
                            thumbColor = SoftViolet,
                            activeTrackColor = SoftViolet
                        )
                    )
                }
            }
        }

        if (isProcessing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MidnightSurfaceElevated)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    color = SoftViolet,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Compressing on your device…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        } else {
            result?.let { out ->
                val previewBitmap = remember(out.compressedBytes, out.isPdf) {
                    if (out.isPdf) null
                    else BitmapFactory.decodeByteArray(out.compressedBytes, 0, out.compressedBytes.size)?.asImageBitmap()
                }

                GlassCard(borderColor = VerifiedGreen.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (out.isPdf) "Compressed PDF Ready" else "Compressed JPG Ready",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = VerifiedGreen
                                )
                                Text(
                                    text = buildString {
                                        if (out.originalKb > 0) append("${out.originalKb} KB -> ")
                                        append("${out.compressedKb} KB • ${out.width}x${out.height}px")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VerifiedGreenBg
                            ) {
                                Text(
                                    text = "${out.compressedKb} KB",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = VerifiedGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap,
                                contentDescription = "Compressed photo preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MidnightSurfaceHigh)
                            )
                        } else if (out.isPdf) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MidnightSurfaceHigh)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    tint = OfficialGold,
                                    modifier = Modifier.size(34.dp)
                                )
                                Column {
                                    Text(
                                        text = "A4 Single-Page Document PDF",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Sized cleanly for sarkari & exam form uploads (${out.compressedKb} KB)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val ext = if (out.isPdf) "pdf" else "jpg"
                                val fileName = "WebNexus_${out.compressedKb}KB_${System.currentTimeMillis()}.$ext"
                                scope.launch {
                                    runCatching {
                                        DeviceImageCompressor.saveToDeviceMediaStoreIfSupported(
                                            context = context,
                                            bytes = out.compressedBytes,
                                            fileName = fileName,
                                            isPdf = out.isPdf
                                        )
                                    }.onSuccess { savedUri ->
                                        if (savedUri != null) {
                                            val folder = if (out.isPdf) "Downloads/WebNexus" else "Pictures/WebNexus"
                                            statusMessage = "Saved to $folder/$fileName"
                                        } else {
                                            createDocLauncher.launch(fileName)
                                        }
                                    }.onFailure { err ->
                                        statusMessage = err.message ?: "Failed to save file."
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VerifiedGreen,
                                contentColor = TextOnAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_compressed_file_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (out.isPdf) "Save PDF to Phone" else "Save JPG to Gallery",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        statusMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = ElectricCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GovtGuideExpandableCard(
    guide: GovtTaskGuide,
    onOpenOfficialPortal: (String) -> Unit,
    onOpenCompressor: () -> Unit
) {
    var expanded by rememberSaveable(guide.id) { mutableStateOf(false) }
    val checkedDocs = remember { mutableStateMapOf<Int, Boolean>() }

    GlassCard(borderColor = OfficialGold.copy(alpha = 0.35f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .minimumInteractiveComponentSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(OfficialGoldBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FactCheck,
                        contentDescription = null,
                        tint = OfficialGold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = guide.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = OfficialGold
                )
            }

            if (expanded) {
                HorizontalDivider(color = MidnightBorder)

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElectricCyanContainer,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = guide.photoSpec,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }

                Text(
                    text = "Required Documents (Tap to check off locally)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = OfficialGold
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    guide.requiredDocs.forEachIndexed { index, doc ->
                        val isChecked = checkedDocs[index] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { checkedDocs[index] = !isChecked }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isChecked) VerifiedGreen else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = doc,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isChecked) VerifiedGreen else TextPrimary
                            )
                        }
                    }
                }

                Text(
                    text = "Simple Apply Steps",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guide.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    text = guide.helplineNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedGreen
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenCompressor,
                        border = BorderStroke(1.dp, SoftViolet.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Resize Photo", color = SoftViolet, maxLines = 1)
                    }
                    Button(
                        onClick = { onOpenOfficialPortal(guide.officialPortalUrl) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OfficialGold,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Official Site", maxLines = 1)
                    }
                }
            }
        }
    }
}
