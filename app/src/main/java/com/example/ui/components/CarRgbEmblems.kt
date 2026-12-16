package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unified Car Emblem Renderer:
 * - Renders user-uploaded transparent PNG/photo if active
 * - Renders any of the 21 transparent PNG car logos with neon RGB radial aura
 * - Or renders the 3 sculpted 3D brand vectors (BMW ///M, Mercedes-AMG, Audi Sport RS)
 */
@Composable
fun CarEmblemDisplay(
    edition: CarEdition,
    size: Dp,
    beatPulse: Float,
    shimmerPhase: Float,
    haloPrimary: Color,
    haloAccent: Color,
    glowIntensity: Float = 1.0f,
    motionMode: LogoMotionMode = LogoMotionMode.BEAT_PULSE,
    customGalleryPath: String? = null,
    useGalleryLogo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeMotionScale = when (motionMode) {
        LogoMotionMode.BEAT_PULSE -> 0.96f + 0.08f * beatPulse.coerceIn(0.4f, 1.2f)
        LogoMotionMode.SMOOTH_FLOAT -> 1.0f
        LogoMotionMode.STEADY -> 1.0f
    }
    val floatOffsetY = when (motionMode) {
        LogoMotionMode.SMOOTH_FLOAT -> sin(shimmerPhase * 2f * PI.toFloat()) * 4.5f
        else -> 0f
    }

    Box(
        modifier = modifier
            .size(size + 24.dp)
            .graphicsLayer {
                scaleX = activeMotionScale
                scaleY = activeMotionScale
                translationY = floatOffsetY
            },
        contentAlignment = Alignment.Center
    ) {
        val galleryFile = customGalleryPath?.let(::File)?.takeIf { useGalleryLogo && it.exists() }
        val customDrawable = edition.customDrawableRes

        if (galleryFile != null || customDrawable != null) {
            // Radiant neon halo ring + soft radial aura behind transparent car image
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                val r = (minOf(this.size.width, this.size.height) / 2f) * 0.94f
                val auraAlpha = (0.38f * beatPulse * glowIntensity).coerceIn(0.12f, 0.72f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            haloPrimary.copy(alpha = auraAlpha),
                            haloAccent.copy(alpha = auraAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = r * 1.15f
                    ),
                    radius = r * 1.15f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(haloPrimary, Color.White.copy(alpha = 0.7f), haloAccent, haloPrimary),
                        center = Offset(cx, cy)
                    ),
                    radius = r * 0.96f,
                    center = Offset(cx, cy),
                    alpha = (0.58f * beatPulse * glowIntensity).coerceIn(0.20f, 0.92f),
                    style = Stroke(width = 2.0.dp.toPx())
                )
            }

            if (galleryFile != null) {
                AsyncImage(
                    model = galleryFile,
                    contentDescription = "Custom Car RGB Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * 0.98f)
                )
            } else if (customDrawable != null) {
                Image(
                    painter = painterResource(id = customDrawable),
                    contentDescription = edition.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(size * 0.98f)
                )
            }
        } else {
            when (edition) {
                CarEdition.BMW_M -> BmwEmblemCanvas(size, beatPulse * glowIntensity, haloPrimary, haloAccent)
                CarEdition.MERCEDES_AMG -> MercedesAmgEmblemCanvas(size, beatPulse * glowIntensity, haloPrimary, haloAccent)
                CarEdition.AUDI_RS -> AudiRsEmblemCanvas(size, beatPulse * glowIntensity, haloPrimary, haloAccent)
                else -> BmwEmblemCanvas(size, beatPulse * glowIntensity, haloPrimary, haloAccent)
            }
        }
    }
}

/**
 * 1. BMW ///M Roundel: Sculpted 3D chrome bevel, enamel gloss, Bavarian quadrants + iconic M tri-color wing badge.
 */
@Composable
fun BmwEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val radius = size.toPx() / 2f

            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(haloPrimary, Color(0xFF1C69D4), haloAccent, haloPrimary),
                    center = Offset(cx, cy)
                ),
                radius = radius * 1.07f,
                center = Offset(cx, cy),
                alpha = (0.76f * beatPulse).coerceIn(0.3f, 0.95f),
                style = Stroke(width = 2.4.dp.toPx())
            )

            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                    start = Offset(cx - radius, cy - radius),
                    end = Offset(cx + radius, cy + radius)
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(color = Color(0xFF1E293B), radius = radius * 0.94f, center = Offset(cx, cy))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A1F2B), Color(0xFF06080C)),
                    center = Offset(cx, cy),
                    radius = radius * 0.90f
                ),
                radius = radius * 0.90f,
                center = Offset(cx, cy)
            )

            val innerRadius = radius * 0.62f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFFFFFFFF)),
                    start = Offset(cx - innerRadius, cy - innerRadius),
                    end = Offset(cx + innerRadius, cy + innerRadius)
                ),
                radius = innerRadius + 2.8f,
                center = Offset(cx, cy)
            )

            val qTopLeft = Offset(cx - innerRadius, cy - innerRadius)
            val qSize = Size(innerRadius * 2f, innerRadius * 2f)
            val bavarianBlue = Color(0xFF0066B1)
            val pearlWhite = Color(0xFFF8FAFC)

            drawArc(color = pearlWhite, startAngle = 270f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            drawArc(color = bavarianBlue, startAngle = 0f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            drawArc(color = pearlWhite, startAngle = 90f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
            drawArc(color = bavarianBlue, startAngle = 180f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)

            drawLine(color = Color(0xFFDCE3EE), start = Offset(cx - innerRadius, cy), end = Offset(cx + innerRadius, cy), strokeWidth = 1.8.dp.toPx())
            drawLine(color = Color(0xFFDCE3EE), start = Offset(cx, cy - innerRadius), end = Offset(cx, cy + innerRadius), strokeWidth = 1.8.dp.toPx())
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFFFFF), Color(0xFF64748B)), center = Offset(cx, cy), radius = 3.5.dp.toPx()),
                radius = 3.5.dp.toPx(),
                center = Offset(cx, cy)
            )

            val sheenPath = Path().apply {
                moveTo(cx - innerRadius * 0.95f, cy)
                cubicTo(cx - innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.95f, cy)
                cubicTo(cx + innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.95f, cy)
                close()
            }
            drawPath(sheenPath, color = Color.White.copy(alpha = 0.25f))

            val mY = cy + radius * 0.58f
            val mH = 11.dp.toPx()
            val stripeW = 4.2.dp.toPx()
            val gap = 1.4.dp.toPx()
            val slant = 4.5.dp.toPx()
            val baseMStart = cx + radius * 0.22f
            val mColors = listOf(Color(0xFF00B4D8), Color(0xFF1D4ED8), Color(0xFFFF003C))
            mColors.forEachIndexed { idx, col ->
                val sx = baseMStart + idx * (stripeW + gap)
                val stripe = Path().apply {
                    moveTo(sx + slant, mY)
                    lineTo(sx + slant + stripeW, mY)
                    lineTo(sx + stripeW, mY + mH)
                    lineTo(sx, mY + mH)
                    close()
                }
                drawPath(stripe, color = col)
            }
        }

        if (size >= 80.dp) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("B", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp), color = Color.White)
                Text("M", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp), color = Color.White, modifier = Modifier.offset(y = (-2).dp))
                Text("W", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp), color = Color.White)
            }
        }
    }
}

/**
 * 2. Mercedes-AMG: 3D Faceted Chrome Star + Laurel Wreath ticks & dual-tone titanium sheen.
 */
@Composable
fun MercedesAmgEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = size.toPx() / 2f

        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(haloPrimary, Color(0xFFFFFFFF), haloAccent, haloPrimary),
                center = Offset(cx, cy)
            ),
            radius = radius * 1.07f,
            center = Offset(cx, cy),
            alpha = (0.76f * beatPulse).coerceIn(0.3f, 0.95f),
            style = Stroke(width = 2.4.dp.toPx())
        )

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                start = Offset(cx - radius, cy - radius),
                end = Offset(cx + radius, cy + radius)
            ),
            radius = radius,
            center = Offset(cx, cy)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF06080D)),
                center = Offset(cx, cy),
                radius = radius * 0.90f
            ),
            radius = radius * 0.90f,
            center = Offset(cx, cy)
        )

        drawCircle(
            color = Color(0xFF94A3B8),
            radius = radius * 0.87f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
        for (i in 0 until 24) {
            val ang = Math.toRadians((i * 15).toDouble())
            val rIn = radius * 0.81f
            val rOut = radius * 0.87f
            drawLine(
                color = Color(0xFFCBD5E1).copy(alpha = 0.55f),
                start = Offset(cx + (rIn * cos(ang)).toFloat(), cy + (rIn * sin(ang)).toFloat()),
                end = Offset(cx + (rOut * cos(ang)).toFloat(), cy + (rOut * sin(ang)).toFloat()),
                strokeWidth = 1.1.dp.toPx()
            )
        }

        val starRadius = radius * 0.83f
        val angles = listOf(270f, 30f, 150f)
        val centerHubR = radius * 0.17f

        angles.forEach { deg ->
            val rad = Math.toRadians(deg.toDouble())
            val tipX = cx + (starRadius * cos(rad)).toFloat()
            val tipY = cy + (starRadius * sin(rad)).toFloat()
            val leftRad = Math.toRadians((deg - 90.0))
            val rightRad = Math.toRadians((deg + 90.0))

            val leftBaseX = cx + (centerHubR * cos(leftRad)).toFloat()
            val leftBaseY = cy + (centerHubR * sin(leftRad)).toFloat()
            val rightBaseX = cx + (centerHubR * cos(rightRad)).toFloat()
            val rightBaseY = cy + (centerHubR * sin(rightRad)).toFloat()

            val leftPath = Path().apply {
                moveTo(cx, cy)
                lineTo(leftBaseX, leftBaseY)
                lineTo(tipX, tipY)
                close()
            }
            drawPath(
                path = leftPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0)),
                    start = Offset(leftBaseX, leftBaseY),
                    end = Offset(tipX, tipY)
                )
            )

            val rightPath = Path().apply {
                moveTo(cx, cy)
                lineTo(rightBaseX, rightBaseY)
                lineTo(tipX, tipY)
                close()
            }
            drawPath(
                path = rightPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF64748B), Color(0xFF334155)),
                    start = Offset(rightBaseX, rightBaseY),
                    end = Offset(tipX, tipY)
                )
            )

            drawLine(color = Color.White.copy(alpha = 0.96f), start = Offset(cx, cy), end = Offset(tipX, tipY), strokeWidth = 1.5.dp.toPx())
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF475569)),
                center = Offset(cx - 2f, cy - 2f),
                radius = centerHubR
            ),
            radius = centerHubR,
            center = Offset(cx, cy)
        )
    }
}

/**
 * 3. Audi RS: 4 Intertwined 3D Chrome Rings + Glowing Audi Sport red rhombus.
 */
@Composable
fun AudiRsEmblemCanvas(
    size: Dp,
    beatPulse: Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Canvas(modifier = Modifier.size(size + 20.dp)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val radius = size.toPx() / 2f

        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(haloAccent, Color(0xFFFFFFFF), haloPrimary, haloAccent),
                center = Offset(cx, cy)
            ),
            radius = radius * 1.07f,
            center = Offset(cx, cy),
            alpha = (0.76f * beatPulse).coerceIn(0.3f, 0.95f),
            style = Stroke(width = 2.3.dp.toPx())
        )

        val ringR = radius * 0.33f
        val ringSpacing = ringR * 1.34f
        val ringStartX = cx - (1.5f * ringSpacing)
        val ringY = cy - radius * 0.14f
        val strokeW = (radius * 0.055f).coerceAtLeast(1.8.dp.toPx())

        for (i in 0 until 4) {
            val ringX = ringStartX + (i * ringSpacing)
            drawCircle(
                color = Color.Black.copy(alpha = 0.6f),
                radius = ringR,
                center = Offset(ringX + 1.dp.toPx(), ringY + 1.5.dp.toPx()),
                style = Stroke(width = strokeW)
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFF8FAFC), Color(0xFF475569)),
                    start = Offset(ringX - ringR, ringY - ringR),
                    end = Offset(ringX + ringR, ringY + ringR)
                ),
                radius = ringR,
                center = Offset(ringX, ringY),
                style = Stroke(width = strokeW)
            )
            drawArc(
                color = Color.White,
                startAngle = 200f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(ringX - ringR, ringY - ringR),
                size = Size(ringR * 2f, ringR * 2f),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        val rhombW = radius * 0.34f
        val rhombH = radius * 0.20f
        val rhombSlant = radius * 0.11f
        val rhombX = cx - rhombW * 0.55f
        val rhombY = cy + ringR + radius * 0.05f

        val rhombus = Path().apply {
            moveTo(rhombX + rhombSlant, rhombY)
            lineTo(rhombX + rhombSlant + rhombW, rhombY)
            lineTo(rhombX + rhombW, rhombY + rhombH)
            lineTo(rhombX, rhombY + rhombH)
            close()
        }
        drawPath(
            path = rhombus,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF3366), Color(0xFFFF0044), Color(0xFFB91C1C)),
                start = Offset(rhombX, rhombY),
                end = Offset(rhombX + rhombW, rhombY + rhombH)
            )
        )
        drawPath(path = rhombus, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
    }
}
