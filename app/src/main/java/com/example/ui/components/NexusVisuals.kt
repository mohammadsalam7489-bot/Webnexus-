package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightGlass
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.VerifiedGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class WindRibbonSpec(
    val baseYRatio: Float,
    val waveAmpRatio: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float,
    val strokeDp: Float,
    val color: Color
)

private val WindRibbons = listOf(
    WindRibbonSpec(0.16f, 0.030f, 0.0f, 1.0f, 1.3f, VerifiedGreen),
    WindRibbonSpec(0.36f, 0.038f, 0.35f, 1.25f, 1.1f, ElectricCyan),
    WindRibbonSpec(0.60f, 0.034f, 0.68f, 0.92f, 1.4f, SoftViolet),
    WindRibbonSpec(0.84f, 0.032f, 0.25f, 1.15f, 1.1f, ChampagneGold)
)

@Composable
fun MidnightAtmosphereBackground(
    modifier: Modifier = Modifier,
    primaryAccent: Color = ElectricCyan,
    secondaryAccent: Color = SoftViolet,
    surfaceBase: Color = Color(0xFF06070B),
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_breeze")
    val windPhase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wind_phase"
    )
    val glowPulse = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val ribbonPath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceBase)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val phase = windPhase.value
            val pulse = glowPulse.value
            val twoPi = (2.0 * PI).toFloat()

            val primaryCenter = Offset(
                x = w * (0.82f + 0.04f * sin(phase * twoPi)),
                y = h * (0.09f + 0.025f * cos(phase * twoPi))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryAccent.copy(alpha = 0.14f + 0.05f * pulse),
                        Color.Transparent
                    ),
                    center = primaryCenter,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = primaryCenter
            )

            val secondaryCenter = Offset(
                x = w * (0.14f + 0.04f * cos(phase * twoPi)),
                y = h * (0.44f + 0.03f * sin(phase * twoPi))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryAccent.copy(alpha = 0.12f + 0.04f * (1f - pulse)),
                        Color.Transparent
                    ),
                    center = secondaryCenter,
                    radius = w * 0.66f
                ),
                radius = w * 0.66f,
                center = secondaryCenter
            )

            WindRibbons.forEach { spec ->
                val baseY = h * spec.baseYRatio
                val amp = h * spec.waveAmpRatio
                val angleShift = (phase * spec.speedMultiplier + spec.phaseOffset) * twoPi
                val y0 = baseY + amp * sin(angleShift)
                val y1 = baseY - amp * cos(angleShift + 1.1f)
                val y2 = baseY + amp * sin(angleShift + 2.3f)
                val y3 = baseY - amp * cos(angleShift + 3.4f)

                ribbonPath.reset()
                ribbonPath.moveTo(-w * 0.06f, y0)
                ribbonPath.cubicTo(
                    w * 0.28f, y1,
                    w * 0.66f, y2,
                    w * 1.06f, y3
                )

                val sweepX = (((phase * spec.speedMultiplier + spec.phaseOffset) % 1f) * 1.5f - 0.25f) * w
                val ribbonBrush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        spec.color.copy(alpha = 0.08f),
                        spec.color.copy(alpha = 0.22f + 0.06f * pulse),
                        spec.color.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    startX = (sweepX - w * 0.42f),
                    endX = (sweepX + w * 0.42f)
                )

                drawPath(
                    path = ribbonPath,
                    brush = ribbonBrush,
                    style = Stroke(width = spec.strokeDp.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            for (i in 0 until 10) {
                val speed = 0.68f + (i % 4) * 0.22f
                val seedX = (i * 0.149f) % 1f
                val normX = (seedX + phase * speed) % 1f
                val edgeFade = sin(normX * PI).toFloat().coerceIn(0f, 1f)
                val baseY = h * (0.09f + ((i * 0.181f) % 0.82f))
                val driftY = h * 0.022f * sin(phase * twoPi + i * 0.9f)
                val motePos = Offset(normX * w, baseY + driftY)
                val moteColor = if (i % 2 == 0) primaryAccent else secondaryAccent
                val moteRadius = (1.6f + (i % 3) * 0.8f).dp.toPx()

                drawCircle(
                    color = moteColor.copy(alpha = 0.16f * edgeFade),
                    radius = moteRadius * 2.6f,
                    center = motePos
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.42f * edgeFade),
                    radius = moteRadius * 0.65f,
                    center = motePos
                )
            }
        }
        content()
    }
}

/**
 * Live continuously animated Naxora Music brand logo:
 * orbiting neon border rim, gentle crystal breathing pulse, and diagonal glass shimmer.
 */
@Composable
fun LiveNaxoraLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp,
    primaryAccent: Color = ElectricCyan,
    secondaryAccent: Color = SoftViolet,
    contentDescription: String = "Naxora Music"
) {
    val infinite = rememberInfiniteTransition(label = "live_naxora_logo")
    val orbitAngle = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "logo_orbit"
    )
    val breath = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_breath"
    )
    val sheen = infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "logo_sheen"
    )

    val rimBrush = remember(primaryAccent, secondaryAccent) {
        Brush.sweepGradient(
            colors = listOf(
                primaryAccent,
                ChampagneGold,
                secondaryAccent,
                primaryAccent.copy(alpha = 0.45f),
                primaryAccent
            )
        )
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val s = 1f + 0.04f * breath.value
                    scaleX = s
                    scaleY = s
                }
                .drawWithContent {
                    val cornerPx = cornerRadius.toPx()
                    drawRoundRect(
                        color = primaryAccent.copy(alpha = 0.18f + 0.12f * breath.value),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = 4.dp.toPx())
                    )
                    drawContent()
                    val sweep = sheen.value * this.size.width
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(sweep - this.size.width * 0.45f, 0f),
                            end = Offset(sweep + this.size.width * 0.25f, this.size.height)
                        ),
                        cornerRadius = CornerRadius(cornerPx, cornerPx)
                    )
                    rotate(degrees = orbitAngle.value, pivot = center) {
                        drawRoundRect(
                            brush = rimBrush,
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                }
                .clip(RoundedCornerShape(cornerRadius)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.naxora_music_icon_art),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MidnightBorder,
    containerColor: Color = MidnightGlass,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(0.8.dp, borderColor),
        tonalElevation = 1.dp
    ) {
        content()
    }
}
