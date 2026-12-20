package com.example.ui.components.music

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.AssistantPhase
import com.example.voice.VoiceAssistantUiState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Siri-inspired translucent aurora glass orb palette
private val OrbBackdropDeep = Color(0xFF14082E)
private val OrbRimViolet = Color(0xFFCFA7FF)
private val OrbHaloPurple = Color(0xFF7B3EFF)
private val OrbPetalCyan = Color(0xFF5BF2FF)
private val OrbPetalBlue = Color(0xFF427CFF)
private val OrbPetalIndigo = Color(0xFF7A4BFF)
private val OrbPetalMagenta = Color(0xFFFF66E6)
private val OrbPetalPeach = Color(0xFFFFA0F8)

/**
 * Pure-Kotlin helper computing normalized radial spoke amplitudes & bar heights
 * for the Voice Assistant Orb Audio Visualizer across all assistant phases.
 */
object VoiceVisualizerMath {

    fun computeRadialSpokeAmplitude(
        spokeIndex: Int,
        totalSpokes: Int,
        phase: AssistantPhase,
        smoothedRms: Float,
        waveTimeRad: Float
    ): Float {
        val ratio = spokeIndex.toFloat() / totalSpokes.coerceAtLeast(1).toFloat()
        val angle = ratio * 2f * PI.toFloat()
        val harmonic1 = (sin(angle * 3f + waveTimeRad * 2.2f) + 1f) * 0.5f
        val harmonic2 = (cos(angle * 5f - waveTimeRad * 1.6f) + 1f) * 0.5f
        val combinedHarmonic = (harmonic1 * 0.62f + harmonic2 * 0.38f)

        return when (phase) {
            AssistantPhase.LISTENING_COMMAND -> {
                val voiceFloor = 0.20f
                val reactiveLift = (smoothedRms.coerceIn(0f, 1f) * 0.78f) * (0.45f + combinedHarmonic * 0.85f)
                (voiceFloor + reactiveLift).coerceIn(0.18f, 1.0f)
            }
            AssistantPhase.GREETING_SPEAKING,
            AssistantPhase.SPEAKING_RESPONSE -> {
                val speechPulse = 0.35f + combinedHarmonic * 0.55f
                speechPulse.coerceIn(0.25f, 0.95f)
            }
            AssistantPhase.THINKING,
            AssistantPhase.EXECUTING_MUSIC -> {
                (0.22f + harmonic1 * 0.45f).coerceIn(0.2f, 0.75f)
            }
            AssistantPhase.WAKE_LISTENING -> {
                val gentleBreath = 0.14f + smoothedRms.coerceIn(0f, 1f) * 0.35f + harmonic1 * 0.12f
                gentleBreath.coerceIn(0.12f, 0.55f)
            }
            AssistantPhase.ERROR -> 0.18f
            AssistantPhase.IDLE -> 0.10f
        }
    }

    fun computeBarAmplitude(
        barIndex: Int,
        totalBars: Int,
        phase: AssistantPhase,
        smoothedRms: Float,
        waveTimeRad: Float
    ): Float {
        val center = (totalBars - 1) / 2f
        val distFromCenter = if (center > 0f) abs(barIndex - center) / center else 0f
        val envelope = (1f - distFromCenter * 0.65f).coerceIn(0.28f, 1f)
        val ripple = (sin(barIndex * 0.72f + waveTimeRad * 2.8f) + 1f) * 0.5f

        val raw = when (phase) {
            AssistantPhase.LISTENING_COMMAND -> {
                0.18f + (smoothedRms.coerceIn(0f, 1f) * 0.82f + 0.16f) * ripple * envelope
            }
            AssistantPhase.GREETING_SPEAKING,
            AssistantPhase.SPEAKING_RESPONSE -> {
                0.24f + 0.66f * ripple * envelope
            }
            AssistantPhase.THINKING,
            AssistantPhase.EXECUTING_MUSIC -> {
                0.22f + 0.44f * ((sin(barIndex * 0.5f - waveTimeRad * 3.5f) + 1f) * 0.5f) * envelope
            }
            AssistantPhase.WAKE_LISTENING -> {
                0.14f + (smoothedRms.coerceIn(0f, 1f) * 0.35f + 0.1f) * ripple * envelope
            }
            else -> 0.14f * envelope
        }
        return raw.coerceIn(0.12f, 1.0f)
    }
}

/**
 * Luminous 3D Frosted Glass Sphere Voice Assistant Orb with swirling multi-petal
 * cyan/blue/violet/magenta fluid aurora lobes and central flare, inspired by Siri/modern orb UIs.
 */
@Composable
fun NaxoraVoiceVisualizerOrb(
    phase: AssistantPhase,
    rmsLevel: Float,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val smoothedRms by animateFloatAsState(
        targetValue = rmsLevel.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "orb_smoothed_rms"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "naxora_orb_anim")
    val swirlRotationDeg by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (phase) {
                    AssistantPhase.THINKING, AssistantPhase.EXECUTING_MUSIC -> 2800
                    AssistantPhase.LISTENING_COMMAND -> 4800
                    AssistantPhase.GREETING_SPEAKING, AssistantPhase.SPEAKING_RESPONSE -> 3800
                    else -> 8800
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_swirl_rotation"
    )

    val waveTimeRad by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_wave"
    )

    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_breathe"
    )

    val activeTintBoost = when (phase) {
        AssistantPhase.ERROR -> ErrorCoral
        AssistantPhase.GREETING_SPEAKING,
        AssistantPhase.SPEAKING_RESPONSE -> OrbPetalPeach
        AssistantPhase.THINKING,
        AssistantPhase.EXECUTING_MUSIC -> OrbPetalIndigo
        else -> OrbHaloPurple
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val maxR = this.size.minDimension / 2f

        val pulseScale = when (phase) {
            AssistantPhase.LISTENING_COMMAND -> 0.97f + smoothedRms * 0.08f
            AssistantPhase.GREETING_SPEAKING,
            AssistantPhase.SPEAKING_RESPONSE -> breatheScale * 1.02f
            AssistantPhase.THINKING,
            AssistantPhase.EXECUTING_MUSIC -> breatheScale
            AssistantPhase.WAKE_LISTENING -> 0.98f + (breatheScale - 0.96f) * 0.5f
            else -> 0.96f
        }

        // 1. Soft Outer Ambient Deep-Purple/Violet Halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeTintBoost.copy(alpha = if (phase == AssistantPhase.IDLE) 0.30f else 0.55f),
                    OrbPetalBlue.copy(alpha = 0.20f),
                    Color.Transparent
                ),
                center = center,
                radius = maxR * 1.05f
            ),
            radius = maxR,
            center = center
        )

        val orbR = (maxR * 0.77f * pulseScale).coerceAtMost(maxR * 0.92f)
        val spherePath = Path().apply {
            addOval(
                Rect(
                    left = center.x - orbR,
                    top = center.y - orbR,
                    right = center.x + orbR,
                    bottom = center.y + orbR
                )
            )
        }

        // 2. Dark Cosmic Indigo Glass Sphere Backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF391D74),
                    OrbBackdropDeep,
                    Color(0xFF0A041A)
                ),
                center = Offset(center.x - orbR * 0.14f, center.y - orbR * 0.16f),
                radius = orbR * 1.15f
            ),
            radius = orbR,
            center = center
        )

        // 3. Swirling Translucent Fluid Aurora Petals Clipped Inside Glass Sphere
        clipPath(spherePath) {
            val dynamicEnergy = when (phase) {
                AssistantPhase.LISTENING_COMMAND -> 0.78f + smoothedRms * 0.36f
                AssistantPhase.GREETING_SPEAKING,
                AssistantPhase.SPEAKING_RESPONSE -> 0.85f + sin(waveTimeRad) * 0.14f
                AssistantPhase.THINKING,
                AssistantPhase.EXECUTING_MUSIC -> 0.90f
                else -> 0.74f + sin(waveTimeRad * 0.5f) * 0.06f
            }

            // Petal A: Top-Left Iridescent Cyan -> Violet Feather Lobe
            val cyanAngle = -38f + sin(waveTimeRad) * 14f + swirlRotationDeg * 0.35f
            rotate(degrees = cyanAngle, pivot = center) {
                val pCyan = buildFluidPetalPath(
                    center = center,
                    length = orbR * 0.82f * dynamicEnergy,
                    width = orbR * 0.44f,
                    asymmetry = 0.18f
                )
                drawPath(
                    path = pCyan,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            OrbPetalCyan.copy(alpha = 0.84f),
                            OrbPetalIndigo.copy(alpha = 0.42f)
                        ),
                        start = center,
                        end = Offset(center.x, center.y - orbR * 0.82f)
                    ),
                    blendMode = BlendMode.Screen
                )
            }

            // Petal B: Broad Right Sweeping Electric Blue -> Periwinkle Lobe
            val blueAngle = 52f + cos(waveTimeRad * 0.8f) * 16f - swirlRotationDeg * 0.25f
            rotate(degrees = blueAngle, pivot = center) {
                val pBlue = buildFluidPetalPath(
                    center = center,
                    length = orbR * 0.90f * dynamicEnergy,
                    width = orbR * 0.68f,
                    asymmetry = -0.22f
                )
                drawPath(
                    path = pBlue,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            OrbPetalCyan.copy(alpha = 0.78f),
                            OrbPetalBlue.copy(alpha = 0.74f),
                            OrbPetalIndigo.copy(alpha = 0.35f)
                        ),
                        start = center,
                        end = Offset(center.x, center.y - orbR * 0.88f)
                    ),
                    blendMode = BlendMode.Screen
                )
            }

            // Petal C: Bottom Vibrant Magenta -> Soft Violet Aura Lobe
            val magentaAngle = 168f + sin(waveTimeRad * 1.1f) * 18f + swirlRotationDeg * 0.22f
            rotate(degrees = magentaAngle, pivot = center) {
                val pMagenta = buildFluidPetalPath(
                    center = center,
                    length = orbR * 0.86f * dynamicEnergy,
                    width = orbR * 0.66f,
                    asymmetry = 0.20f
                )
                drawPath(
                    path = pMagenta,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFD6FF).copy(alpha = 0.88f),
                            if (phase == AssistantPhase.ERROR) ErrorCoral.copy(alpha = 0.85f) else OrbPetalMagenta.copy(alpha = 0.80f),
                            OrbPetalIndigo.copy(alpha = 0.38f)
                        ),
                        start = center,
                        end = Offset(center.x, center.y - orbR * 0.84f)
                    ),
                    blendMode = BlendMode.Screen
                )
            }

            // Petal D: Fine Inner Shimmer Feather Leaf (Secondary Highlight)
            val innerFeatherAngle = -72f + cos(waveTimeRad * 1.4f) * 20f + swirlRotationDeg * 0.55f
            rotate(degrees = innerFeatherAngle, pivot = center) {
                val pFeather = buildFluidPetalPath(
                    center = center,
                    length = orbR * 0.68f * (0.9f + smoothedRms * 0.3f),
                    width = orbR * 0.30f,
                    asymmetry = -0.14f
                )
                drawPath(
                    path = pFeather,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.90f),
                            OrbPetalCyan.copy(alpha = 0.72f),
                            OrbPetalBlue.copy(alpha = 0.25f)
                        ),
                        start = center,
                        end = Offset(center.x, center.y - orbR * 0.68f)
                    ),
                    blendMode = BlendMode.Screen
                )
            }

            // 4. Radiant Starburst Core Flare at Petal Convergence
            val coreOrigin = Offset(
                center.x - orbR * 0.03f,
                center.y + orbR * 0.06f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        Color(0xFFCCF9FF).copy(alpha = 0.90f),
                        OrbPetalPeach.copy(alpha = 0.45f),
                        Color.Transparent
                    ),
                    center = coreOrigin,
                    radius = orbR * (0.34f + smoothedRms * 0.14f)
                ),
                radius = orbR * 0.40f,
                center = coreOrigin,
                blendMode = BlendMode.Screen
            )

            // 5. Inner Spherical Rim Glow Shading (Frosted Glass Depth)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.72f to Color.Transparent,
                        0.92f to OrbPetalIndigo.copy(alpha = 0.38f),
                        1.0f to OrbRimViolet.copy(alpha = 0.55f)
                    ),
                    center = center,
                    radius = orbR
                ),
                radius = orbR,
                center = center
            )
        }

        // 6. Crisp Luminous Spherical Outer Glass Rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    OrbRimViolet.copy(alpha = 0.85f),
                    OrbPetalCyan.copy(alpha = 0.75f),
                    Color.White.copy(alpha = 0.88f)
                ),
                start = Offset(center.x - orbR, center.y - orbR),
                end = Offset(center.x + orbR, center.y + orbR)
            ),
            radius = orbR,
            center = center,
            style = Stroke(width = (this.size.minDimension * 0.018f).coerceIn(1.5f, 4.2f))
        )
    }
}

private fun buildFluidPetalPath(
    center: Offset,
    length: Float,
    width: Float,
    asymmetry: Float
): Path {
    val tip = Offset(center.x + width * asymmetry * 0.35f, center.y - length)
    val leftCtrl1 = Offset(center.x - width * 0.95f, center.y - length * 0.25f)
    val leftCtrl2 = Offset(center.x - width * 0.85f, center.y - length * 0.95f)
    val rightCtrl1 = Offset(center.x + width * (0.85f + asymmetry), center.y - length * 0.92f)
    val rightCtrl2 = Offset(center.x + width * (0.95f + asymmetry * 0.5f), center.y - length * 0.22f)

    return Path().apply {
        moveTo(center.x, center.y)
        cubicTo(leftCtrl1.x, leftCtrl1.y, leftCtrl2.x, leftCtrl2.y, tip.x, tip.y)
        cubicTo(rightCtrl1.x, rightCtrl1.y, rightCtrl2.x, rightCtrl2.y, center.x, center.y)
        close()
    }
}

/**
 * Horizontal symmetric Audio Visualizer bars reacting live to microphone input
 * and assistant speech cadence.
 */
@Composable
fun NaxoraVoiceReactiveBars(
    phase: AssistantPhase,
    rmsLevel: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 18
) {
    val smoothedRms by animateFloatAsState(
        targetValue = rmsLevel.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bars_rms"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "bars_wave")
    val waveTimeRad by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bars_phase"
    )

    val topColor = when (phase) {
        AssistantPhase.GREETING_SPEAKING,
        AssistantPhase.SPEAKING_RESPONSE -> OrbPetalPeach
        AssistantPhase.ERROR -> ErrorCoral
        else -> OrbPetalCyan
    }
    val bottomColor = when (phase) {
        AssistantPhase.GREETING_SPEAKING,
        AssistantPhase.SPEAKING_RESPONSE -> OrbPetalIndigo
        AssistantPhase.ERROR -> OfficialGold
        else -> OrbPetalMagenta
    }

    Canvas(modifier = modifier.height(30.dp).fillMaxWidth()) {
        val w = this.size.width
        val h = this.size.height
        val slotW = w / barCount.coerceAtLeast(1)
        val barW = (slotW * 0.50f).coerceIn(3f, 7f)

        for (i in 0 until barCount) {
            val amp = VoiceVisualizerMath.computeBarAmplitude(
                barIndex = i,
                totalBars = barCount,
                phase = phase,
                smoothedRms = smoothedRms,
                waveTimeRad = waveTimeRad
            )
            val barH = (h * amp).coerceAtLeast(barW * 1.4f)
            val x = i * slotW + (slotW - barW) / 2f
            val y = (h - barH) / 2f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topColor, bottomColor)),
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
    }
}

/**
 * Floating Siri-style On-Screen Listening Orb HUD!
 * Appears automatically on screen whenever user says "Hello Naxora" / "Hey Naxora"
 * or triggers voice, showcasing the glowing translucent 3D glass sphere orb.
 */
@Composable
fun NaxoraFloatingListeningOrbHud(
    visible: Boolean,
    uiState: VoiceAssistantUiState,
    onTapOrb: () -> Unit,
    onOpenFullAssistant: () -> Unit,
    onDismissHud: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.84f, animationSpec = spring(dampingRatio = 0.72f)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.88f),
        modifier = modifier
    ) {
        val phaseLabel = when (uiState.phase) {
            AssistantPhase.GREETING_SPEAKING -> "NAXORA"
            AssistantPhase.LISTENING_COMMAND -> "LISTENING..."
            AssistantPhase.THINKING -> "THINKING..."
            AssistantPhase.EXECUTING_MUSIC -> "PLAYING..."
            AssistantPhase.SPEAKING_RESPONSE -> "SPEAKING"
            AssistantPhase.ERROR -> "TRY AGAIN"
            AssistantPhase.WAKE_LISTENING -> "HELLO NAXORA"
            AssistantPhase.IDLE -> "NAXORA"
        }

        val accentColor = when (uiState.phase) {
            AssistantPhase.LISTENING_COMMAND -> OrbPetalCyan
            AssistantPhase.GREETING_SPEAKING,
            AssistantPhase.SPEAKING_RESPONSE -> OrbPetalPeach
            AssistantPhase.THINKING,
            AssistantPhase.EXECUTING_MUSIC -> SoftViolet
            AssistantPhase.ERROR -> ErrorCoral
            else -> OrbRimViolet
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color(0xF5110726),
                border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.50f)),
                tonalElevation = 10.dp,
                shadowElevation = 20.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("naxora_floating_orb_hud")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Compact Top Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF211145),
                            border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = phaseLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = accentColor
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenFullAssistant,
                                modifier = Modifier.testTag("hud_expand_voice_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInFull,
                                    contentDescription = "Open full voice chat",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = onDismissHud,
                                modifier = Modifier.testTag("hud_close_voice_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss voice orb",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Centerpiece Siri-Style 3D Glowing Fluid Sphere Orb
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onTapOrb
                            )
                            .testTag("naxora_live_listening_orb"),
                        contentAlignment = Alignment.Center
                    ) {
                        NaxoraVoiceVisualizerOrb(
                            phase = uiState.phase,
                            rmsLevel = uiState.micRmsLevel,
                            size = 138.dp
                        )
                    }

                    // Voice-Reactive Horizontal Audio Visualizer
                    NaxoraVoiceReactiveBars(
                        phase = uiState.phase,
                        rmsLevel = uiState.micRmsLevel,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    // Live Speech / Response Text
                    val displayLine = when {
                        uiState.phase == AssistantPhase.LISTENING_COMMAND && uiState.partialTranscript.isNotBlank() ->
                            "\"${uiState.partialTranscript}\""
                        else -> uiState.statusHeadline
                    }
                    Text(
                        text = displayLine,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (uiState.phase == AssistantPhase.ERROR) ErrorCoral else TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    val isBusy = uiState.phase == AssistantPhase.LISTENING_COMMAND ||
                        uiState.phase == AssistantPhase.SPEAKING_RESPONSE ||
                        uiState.phase == AssistantPhase.GREETING_SPEAKING
                    if (isBusy) {
                        Surface(
                            onClick = onTapOrb,
                            shape = RoundedCornerShape(999.dp),
                            color = MidnightSurfaceHigh,
                            border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hud_stop_voice_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "Stop",
                                    tint = ErrorCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Stop",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ErrorCoral
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}
