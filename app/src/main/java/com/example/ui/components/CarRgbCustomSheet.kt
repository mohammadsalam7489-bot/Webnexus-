package com.example.ui.components

import android.net.Uri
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CarRgbCustomSheet(
    config: CarRgbCustomization,
    openedFromActiveShow: Boolean = false,
    onUpdateConfig: (CarRgbCustomization) -> Unit,
    onLaunchRgbShow: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val pickLogoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedPath = CarRgbPrefsStore.importCustomLogoFromUri(context, uri)
            if (savedPath != null) {
                onUpdateConfig(
                    config.copy(
                        customGalleryLogoPath = savedPath,
                        useGalleryLogo = true
                    )
                )
            }
        }
    }

    val previewPrimary = when (config.colorPreset) {
        RgbColorPreset.AUTO_MOOD -> config.edition.primaryColor
        RgbColorPreset.CUSTOM_PICK -> Color(config.customPrimaryHex)
        else -> config.colorPreset.primary ?: config.edition.primaryColor
    }
    val previewAccent = when (config.colorPreset) {
        RgbColorPreset.AUTO_MOOD -> config.edition.accentColor
        RgbColorPreset.CUSTOM_PICK -> Color(config.customAccentHex)
        else -> config.colorPreset.accent ?: config.edition.accentColor
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightBg,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("car_rgb_custom_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = previewPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Car RGB Studio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary
                    )
                    Text(
                        text = "BMW, Mercedes, Audi + 21 Transparent Logos",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("car_rgb_custom_close_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Customizer", tint = TextPrimary)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Live Preview Stage (Pure OLED Black)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black,
                    border = BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(previewPrimary, previewAccent))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CarEmblemDisplay(
                            edition = config.edition,
                            size = (72f * config.logoScale.coerceIn(0.8f, 1.2f)).dp,
                            beatPulse = 0.92f,
                            shimmerPhase = 0.5f,
                            haloPrimary = previewPrimary,
                            haloAccent = previewAccent,
                            glowIntensity = config.glowIntensity,
                            motionMode = config.motionMode,
                            customGalleryPath = config.customGalleryLogoPath,
                            useGalleryLogo = config.useGalleryLogo
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = config.customBadgeText.trim().ifBlank {
                                    if (config.useGalleryLogo) "MY CUSTOM LOGO" else config.edition.badgeLabel
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${config.skin.title} • ${config.colorPreset.title} • ${config.motionMode.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = previewPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Size ${(config.logoScale * 100).roundToInt()}% • Glow ${(config.glowIntensity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                // 2. Signature Brands (ONLY BMW, Mercedes, Audi)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Signature Brands (BMW • Mercedes • Audi)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CarEdition.brandEditions.forEach { brand ->
                            val selected = !config.useGalleryLogo && config.edition == brand
                            Surface(
                                onClick = {
                                    onUpdateConfig(
                                        config.copy(
                                            edition = brand,
                                            useGalleryLogo = false
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) brand.primaryColor.copy(alpha = 0.16f) else MidnightSurfaceElevated,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) brand.primaryColor else MidnightBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("custom_brand_${brand.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    CarEmblemDisplay(
                                        edition = brand,
                                        size = 42.dp,
                                        beatPulse = 0.9f,
                                        shimmerPhase = 0.5f,
                                        haloPrimary = brand.primaryColor,
                                        haloAccent = brand.accentColor,
                                        motionMode = LogoMotionMode.STEADY
                                    )
                                    Text(
                                        text = brand.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 10.5.sp
                                        ),
                                        color = if (selected) brand.primaryColor else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Transparent Car Logos + User Gallery Upload
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Transparent Car Logos (${CarEdition.customLogoEditions.size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        OutlinedButton(
                            onClick = {
                                pickLogoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, previewPrimary.copy(alpha = 0.7f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pick_custom_gallery_logo_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = "Pick Custom PNG from Gallery",
                                tint = previewPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add PNG",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = previewPrimary
                            )
                        }
                    }

                    // Show user's own uploaded image card if available
                    val galleryFile = config.customGalleryLogoPath?.let(::File)?.takeIf { it.exists() }
                    if (galleryFile != null) {
                        Surface(
                            onClick = { onUpdateConfig(config.copy(useGalleryLogo = true)) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (config.useGalleryLogo) previewPrimary.copy(alpha = 0.16f) else MidnightSurfaceElevated,
                            border = BorderStroke(
                                1.2.dp,
                                if (config.useGalleryLogo) previewPrimary else MidnightBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = galleryFile,
                                        contentDescription = "Your Custom Logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "My Uploaded PNG / Photo",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (config.useGalleryLogo) "Active on RGB Show" else "Tap to activate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (config.useGalleryLogo) previewPrimary else TextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        runCatching { galleryFile.delete() }
                                        onUpdateConfig(config.copy(customGalleryLogoPath = null, useGalleryLogo = false))
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove Custom Photo",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // 2-row scrollable horizontal gallery of all 21 transparent car PNGs
                    val pairs = CarEdition.customLogoEditions.chunked(2)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(pairs, key = { it.first().id }) { colItems ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                colItems.forEach { car ->
                                    val selected = !config.useGalleryLogo && config.edition == car
                                    Surface(
                                        onClick = {
                                            onUpdateConfig(
                                                config.copy(
                                                    edition = car,
                                                    useGalleryLogo = false
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) car.primaryColor.copy(alpha = 0.16f) else Color(0xFF0A0D14),
                                        border = BorderStroke(
                                            1.2.dp,
                                            if (selected) car.primaryColor else MidnightBorder
                                        ),
                                        modifier = Modifier
                                            .width(96.dp)
                                            .minimumInteractiveComponentSize()
                                            .testTag("custom_logo_${car.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.Black),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                car.customDrawableRes?.let { resId ->
                                                    Image(
                                                        painter = painterResource(id = resId),
                                                        contentDescription = car.title,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(50.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = car.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                    fontSize = 10.sp
                                                ),
                                                color = if (selected) car.primaryColor else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. RGB Color Presets & Custom Mix Swatches
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = previewPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "RGB Neon Theme",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RgbColorPreset.entries.forEach { preset ->
                            val selected = config.colorPreset == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateConfig(config.copy(colorPreset = preset)) },
                                label = { Text(preset.title, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = previewPrimary.copy(alpha = 0.2f),
                                    selectedLabelColor = previewPrimary,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = previewPrimary
                                )
                            )
                        }
                    }

                    // Primary & Accent Custom Swatch Pickers
                    Text(
                        text = "Primary Neon Color",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(carRgbNeonSwatches, key = { "pri_${it.first}" }) { (name, hex) ->
                            val isSelected = config.colorPreset == RgbColorPreset.CUSTOM_PICK && config.customPrimaryHex == hex
                            ColorSwatchDot(
                                color = Color(hex),
                                contentDescription = "Primary $name",
                                selected = isSelected,
                                onClick = {
                                    onUpdateConfig(
                                        config.copy(
                                            colorPreset = RgbColorPreset.CUSTOM_PICK,
                                            customPrimaryHex = hex
                                        )
                                    )
                                }
                            )
                        }
                    }

                    Text(
                        text = "Secondary / Corner Accent Color",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(carRgbNeonSwatches, key = { "acc_${it.first}" }) { (name, hex) ->
                            val isSelected = config.colorPreset == RgbColorPreset.CUSTOM_PICK && config.customAccentHex == hex
                            ColorSwatchDot(
                                color = Color(hex),
                                contentDescription = "Accent $name",
                                selected = isSelected,
                                onClick = {
                                    onUpdateConfig(
                                        config.copy(
                                            colorPreset = RgbColorPreset.CUSTOM_PICK,
                                            customAccentHex = hex
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                // 5. Cockpit Skin, Logo Size, Glow & Motion
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Cockpit Skin & Motion",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CarSkinTheme.entries.forEach { skin ->
                            val selected = config.skin == skin
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateConfig(config.copy(skin = skin)) },
                                label = { Text(skin.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = previewAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = previewAccent,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LogoMotionMode.entries.forEach { mode ->
                            val selected = config.motionMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateConfig(config.copy(motionMode = mode)) },
                                label = { Text(mode.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = previewPrimary.copy(alpha = 0.18f),
                                    selectedLabelColor = previewPrimary,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    // Size Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Logo Size", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("${(config.logoScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = previewPrimary)
                    }
                    Slider(
                        value = config.logoScale,
                        onValueChange = { onUpdateConfig(config.copy(logoScale = it)) },
                        valueRange = 0.75f..1.45f,
                        colors = SliderDefaults.colors(
                            thumbColor = previewPrimary,
                            activeTrackColor = previewPrimary,
                            inactiveTrackColor = MidnightSurface
                        )
                    )

                    // Glow Intensity Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("RGB Glow Power", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text("${(config.glowIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = previewAccent)
                    }
                    Slider(
                        value = config.glowIntensity,
                        onValueChange = { onUpdateConfig(config.copy(glowIntensity = it)) },
                        valueRange = 0.4f..1.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = previewAccent,
                            activeTrackColor = previewAccent,
                            inactiveTrackColor = MidnightSurface
                        )
                    )

                    // Battery & Power Mode Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Battery & OLED Power Mode",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = config.powerMode.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = previewPrimary
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RgbPowerMode.entries.forEach { mode ->
                            val selected = config.powerMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateConfig(config.copy(powerMode = mode)) },
                                label = { Text(mode.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = previewPrimary.copy(alpha = 0.2f),
                                    selectedLabelColor = previewPrimary,
                                    containerColor = MidnightSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MidnightBorder,
                                    selectedBorderColor = previewPrimary
                                ),
                                modifier = Modifier.testTag("car_rgb_power_${mode.id}")
                            )
                        }
                    }

                    // Custom HUD Name / Plate
                    OutlinedTextField(
                        value = config.customBadgeText,
                        onValueChange = { onUpdateConfig(config.copy(customBadgeText = it.take(28))) },
                        label = { Text("Custom Car Tag / Name (Optional)") },
                        placeholder = { Text(config.edition.badgeLabel) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = previewPrimary,
                            unfocusedBorderColor = MidnightBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("car_rgb_custom_badge_input")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Bottom Primary CTA
            Surface(
                color = MidnightSurface,
                border = BorderStroke(0.7.dp, MidnightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = if (openedFromActiveShow) onDismiss else onLaunchRgbShow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = previewPrimary,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(50.dp)
                        .testTag("car_rgb_launch_show_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (openedFromActiveShow) "Apply & Return to RGB Show" else "Launch Full-Screen RGB Show",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchDot(
    color: Color,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = color,
            border = BorderStroke(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.3f)
            ),
            modifier = Modifier.size(30.dp)
        ) {
            if (selected) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = contentDescription,
                        tint = if (color == Color(0xFFF8FAFC) || color == Color(0xFFFFD700) || color == Color(0xFF76FF03)) Color.Black else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
