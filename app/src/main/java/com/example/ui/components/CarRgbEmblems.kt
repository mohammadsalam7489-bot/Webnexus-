package com.example.ui.components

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
import androidx.compose.ui.draw.drawWithCache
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
 * Unified Car Emblem Renderer (Battery & GPU Optimized):
 * - Separates animated halo/motion transforms into `graphicsLayer` + `drawWithCache`
 * - Caches static chrome bezels, paths, and gradient shaders per size/color so 0 allocations occur per frame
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
    beatPulseProvider: (() -> Float)? = null,
    shimmerPhaseProvider: (() -> Float)? = null,
    modifier: Modifier = Modifier
) {
    val pulseGetter: () -> Float = beatPulseProvider ?: { beatPulse }
    val shimmerGetter: () -> Float = shimmerPhaseProvider ?: { shimmerPhase }

    Box(
        modifier = modifier
            .size(size + 24.dp)
            .graphicsLayer {
                val livePulse = pulseGetter()
                val liveShimmer = shimmerGetter()
                val activeMotionScale = when (motionMode) {
                    LogoMotionMode.BEAT_PULSE -> 0.96f + 0.08f * livePulse.coerceIn(0.4f, 1.2f)
                    LogoMotionMode.SMOOTH_FLOAT -> 1.0f
                    LogoMotionMode.STEADY -> 1.0f
                }
                val floatOffsetY = when (motionMode) {
                    LogoMotionMode.SMOOTH_FLOAT -> sin(liveShimmer * 2f * PI.toFloat()) * 4.5f
                    else -> 0f
                }
                scaleX = activeMotionScale
                scaleY = activeMotionScale
                translationY = floatOffsetY
            },
        contentAlignment = Alignment.Center
    ) {
        val galleryFile = customGalleryPath?.let(::File)?.takeIf { useGalleryLogo && it.exists() }
        val customDrawable = edition.customDrawableRes

        if (galleryFile != null || customDrawable != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val cx = this.size.width / 2f
                        val cy = this.size.height / 2f
                        val r = (minOf(this.size.width, this.size.height) / 2f) * 0.94f
                        val radialBrush = Brush.radialGradient(
                            colors = listOf(
                                haloPrimary,
                                haloAccent.copy(alpha = 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = r * 1.15f
                        )
                        val sweepBrush = Brush.sweepGradient(
                            colors = listOf(haloPrimary, Color.White.copy(alpha = 0.7f), haloAccent, haloPrimary),
                            center = Offset(cx, cy)
                        )
                        val strokeStyle = Stroke(width = 2.0.dp.toPx())
                        onDrawBehind {
                            val livePulse = pulseGetter()
                            val auraAlpha = (0.38f * livePulse * glowIntensity).coerceIn(0.12f, 0.72f)
                            val ringAlpha = (0.58f * livePulse * glowIntensity).coerceIn(0.20f, 0.92f)
                            drawCircle(
                                brush = radialBrush,
                                radius = r * 1.15f,
                                center = Offset(cx, cy),
                                alpha = auraAlpha
                            )
                            drawCircle(
                                brush = sweepBrush,
                                radius = r * 0.96f,
                                center = Offset(cx, cy),
                                alpha = ringAlpha,
                                style = strokeStyle
                            )
                        }
                    }
            )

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
            val scaledPulseGetter = { pulseGetter() * glowIntensity }
            when (edition) {
                CarEdition.BMW_M -> BmwEmblemCanvas(size, scaledPulseGetter, haloPrimary, haloAccent)
                CarEdition.MERCEDES_AMG -> MercedesAmgEmblemCanvas(size, scaledPulseGetter, haloPrimary, haloAccent)
                CarEdition.AUDI_RS -> AudiRsEmblemCanvas(size, scaledPulseGetter, haloPrimary, haloAccent)
                else -> BmwEmblemCanvas(size, scaledPulseGetter, haloPrimary, haloAccent)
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
    beatPulseProvider: () -> Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp), contentAlignment = Alignment.Center) {
        // Animated outer neon ring only
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val radius = size.toPx() / 2f
                    val sweepBrush = Brush.sweepGradient(
                        colors = listOf(haloPrimary, Color(0xFF1C69D4), haloAccent, haloPrimary),
                        center = Offset(cx, cy)
                    )
                    val ringStroke = Stroke(width = 2.4.dp.toPx())
                    onDrawBehind {
                        drawCircle(
                            brush = sweepBrush,
                            radius = radius * 1.07f,
                            center = Offset(cx, cy),
                            alpha = (0.76f * beatPulseProvider()).coerceIn(0.3f, 0.95f),
                            style = ringStroke
                        )
                    }
                }
        )

        // Cached static 3D roundel art (zero per-frame Path/Brush allocations)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val radius = size.toPx() / 2f
                    val center = Offset(cx, cy)

                    val chromeRim = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                        start = Offset(cx - radius, cy - radius),
                        end = Offset(cx + radius, cy + radius)
                    )
                    val darkDial = Brush.radialGradient(
                        colors = listOf(Color(0xFF1A1F2B), Color(0xFF06080C)),
                        center = center,
                        radius = radius * 0.90f
                    )
                    val innerRadius = radius * 0.62f
                    val innerBevel = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFFFFFFFF)),
                        start = Offset(cx - innerRadius, cy - innerRadius),
                        end = Offset(cx + innerRadius, cy + innerRadius)
                    )
                    val qTopLeft = Offset(cx - innerRadius, cy - innerRadius)
                    val qSize = Size(innerRadius * 2f, innerRadius * 2f)
                    val bavarianBlue = Color(0xFF0066B1)
                    val pearlWhite = Color(0xFFF8FAFC)
                    val crossStroke = 1.8.dp.toPx()
                    val hubRadius = 3.5.dp.toPx()
                    val hubBrush = Brush.radialGradient(
                        listOf(Color(0xFFFFFFFF), Color(0xFF64748B)),
                        center = center,
                        radius = hubRadius
                    )
                    val sheenPath = Path().apply {
                        moveTo(cx - innerRadius * 0.95f, cy)
                        cubicTo(cx - innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.5f, cy - innerRadius * 0.95f, cx + innerRadius * 0.95f, cy)
                        cubicTo(cx + innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.4f, cy - innerRadius * 0.3f, cx - innerRadius * 0.95f, cy)
                        close()
                    }
                    val mY = cy + radius * 0.58f
                    val mH = 11.dp.toPx()
                    val stripeW = 4.2.dp.toPx()
                    val gap = 1.4.dp.toPx()
                    val slant = 4.5.dp.toPx()
                    val baseMStart = cx + radius * 0.22f
                    val mColors = listOf(Color(0xFF00B4D8), Color(0xFF1D4ED8), Color(0xFFFF003C))
                    val mStripes = mColors.mapIndexed { idx, col ->
                        val sx = baseMStart + idx * (stripeW + gap)
                        val p = Path().apply {
                            moveTo(sx + slant, mY)
                            lineTo(sx + slant + stripeW, mY)
                            lineTo(sx + stripeW, mY + mH)
                            lineTo(sx, mY + mH)
                            close()
                        }
                        p to col
                    }

                    onDrawBehind {
                        drawCircle(brush = chromeRim, radius = radius, center = center)
                        drawCircle(color = Color(0xFF1E293B), radius = radius * 0.94f, center = center)
                        drawCircle(brush = darkDial, radius = radius * 0.90f, center = center)
                        drawCircle(brush = innerBevel, radius = innerRadius + 2.8f, center = center)

                        drawArc(color = pearlWhite, startAngle = 270f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
                        drawArc(color = bavarianBlue, startAngle = 0f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
                        drawArc(color = pearlWhite, startAngle = 90f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)
                        drawArc(color = bavarianBlue, startAngle = 180f, sweepAngle = 90f, useCenter = true, topLeft = qTopLeft, size = qSize)

                        drawLine(color = Color(0xFFDCE3EE), start = Offset(cx - innerRadius, cy), end = Offset(cx + innerRadius, cy), strokeWidth = crossStroke)
                        drawLine(color = Color(0xFFDCE3EE), start = Offset(cx, cy - innerRadius), end = Offset(cx, cy + innerRadius), strokeWidth = crossStroke)
                        drawCircle(brush = hubBrush, radius = hubRadius, center = center)
                        drawPath(sheenPath, color = Color.White.copy(alpha = 0.25f))
                        mStripes.forEach { (stripe, col) -> drawPath(stripe, color = col) }
                    }
                }
        )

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
    beatPulseProvider: () -> Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val radius = size.toPx() / 2f
                    val sweepBrush = Brush.sweepGradient(
                        colors = listOf(haloPrimary, Color(0xFFFFFFFF), haloAccent, haloPrimary),
                        center = Offset(cx, cy)
                    )
                    val ringStroke = Stroke(width = 2.4.dp.toPx())
                    onDrawBehind {
                        drawCircle(
                            brush = sweepBrush,
                            radius = radius * 1.07f,
                            center = Offset(cx, cy),
                            alpha = (0.76f * beatPulseProvider()).coerceIn(0.3f, 0.95f),
                            style = ringStroke
                        )
                    }
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val radius = size.toPx() / 2f
                    val center = Offset(cx, cy)

                    val chromeRim = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF334155)),
                        start = Offset(cx - radius, cy - radius),
                        end = Offset(cx + radius, cy + radius)
                    )
                    val darkDial = Brush.radialGradient(
                        colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF06080D)),
                        center = center,
                        radius = radius * 0.90f
                    )
                    val laurelRingStroke = Stroke(width = 1.2.dp.toPx())
                    val tickWidth = 1.1.dp.toPx()
                    val ticks = (0 until 24).map { i ->
                        val ang = Math.toRadians((i * 15).toDouble())
                        val rIn = radius * 0.81f
                        val rOut = radius * 0.87f
                        Offset(cx + (rIn * cos(ang)).toFloat(), cy + (rIn * sin(ang)).toFloat()) to
                            Offset(cx + (rOut * cos(ang)).toFloat(), cy + (rOut * sin(ang)).toFloat())
                    }

                    val starRadius = radius * 0.83f
                    val centerHubR = radius * 0.17f
                    val starBranches = listOf(270f, 30f, 150f).map { deg ->
                        val rad = Math.toRadians(deg.toDouble())
                        val tip = Offset(cx + (starRadius * cos(rad)).toFloat(), cy + (starRadius * sin(rad)).toFloat())
                        val leftRad = Math.toRadians((deg - 90.0))
                        val rightRad = Math.toRadians((deg + 90.0))
                        val leftBase = Offset(cx + (centerHubR * cos(leftRad)).toFloat(), cy + (centerHubR * sin(leftRad)).toFloat())
                        val rightBase = Offset(cx + (centerHubR * cos(rightRad)).toFloat(), cy + (centerHubR * sin(rightRad)).toFloat())

                        val leftPath = Path().apply {
                            moveTo(cx, cy)
                            lineTo(leftBase.x, leftBase.y)
                            lineTo(tip.x, tip.y)
                            close()
                        }
                        val leftBrush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0)),
                            start = leftBase,
                            end = tip
                        )
                        val rightPath = Path().apply {
                            moveTo(cx, cy)
                            lineTo(rightBase.x, rightBase.y)
                            lineTo(tip.x, tip.y)
                            close()
                        }
                        val rightBrush = Brush.linearGradient(
                            colors = listOf(Color(0xFF64748B), Color(0xFF334155)),
                            start = rightBase,
                            end = tip
                        )
                        Triple(leftPath to leftBrush, rightPath to rightBrush, tip)
                    }
                    val spineWidth = 1.5.dp.toPx()
                    val hubBrush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF475569)),
                        center = Offset(cx - 2f, cy - 2f),
                        radius = centerHubR
                    )

                    onDrawBehind {
                        drawCircle(brush = chromeRim, radius = radius, center = center)
                        drawCircle(brush = darkDial, radius = radius * 0.90f, center = center)
                        drawCircle(color = Color(0xFF94A3B8), radius = radius * 0.87f, center = center, style = laurelRingStroke)
                        ticks.forEach { (start, end) ->
                            drawLine(color = Color(0xFFCBD5E1).copy(alpha = 0.55f), start = start, end = end, strokeWidth = tickWidth)
                        }
                        starBranches.forEach { (left, right, tip) ->
                            drawPath(path = left.first, brush = left.second)
                            drawPath(path = right.first, brush = right.second)
                            drawLine(color = Color.White.copy(alpha = 0.96f), start = center, end = tip, strokeWidth = spineWidth)
                        }
                        drawCircle(brush = hubBrush, radius = centerHubR, center = center)
                    }
                }
        )
    }
}

/**
 * 3. Audi RS: 4 Intertwined 3D Chrome Rings + Glowing Audi Sport red rhombus.
 */
@Composable
fun AudiRsEmblemCanvas(
    size: Dp,
    beatPulseProvider: () -> Float,
    haloPrimary: Color,
    haloAccent: Color
) {
    Box(modifier = Modifier.size(size + 20.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val radius = size.toPx() / 2f
                    val sweepBrush = Brush.sweepGradient(
                        colors = listOf(haloAccent, Color(0xFFFFFFFF), haloPrimary, haloAccent),
                        center = Offset(cx, cy)
                    )
                    val ringStroke = Stroke(width = 2.3.dp.toPx())
                    onDrawBehind {
                        drawCircle(
                            brush = sweepBrush,
                            radius = radius * 1.07f,
                            center = Offset(cx, cy),
                            alpha = (0.76f * beatPulseProvider()).coerceIn(0.3f, 0.95f),
                            style = ringStroke
                        )
                    }
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val radius = size.toPx() / 2f
                    val ringR = radius * 0.33f
                    val ringSpacing = ringR * 1.34f
                    val ringStartX = cx - (1.5f * ringSpacing)
                    val ringY = cy - radius * 0.14f
                    val strokeW = (radius * 0.055f).coerceAtLeast(1.8.dp.toPx())
                    val ringStroke = Stroke(width = strokeW)
                    val highlightStroke = Stroke(width = 1.2.dp.toPx())
                    val shadowDx = 1.dp.toPx()
                    val shadowDy = 1.5.dp.toPx()
                    val ringItems = (0 until 4).map { i ->
                        val ringX = ringStartX + (i * ringSpacing)
                        val brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFFF8FAFC), Color(0xFF475569)),
                            start = Offset(ringX - ringR, ringY - ringR),
                            end = Offset(ringX + ringR, ringY + ringR)
                        )
                        Triple(ringX, brush, Offset(ringX - ringR, ringY - ringR))
                    }
                    val ringArcSize = Size(ringR * 2f, ringR * 2f)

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
                    val rhombusBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFF3366), Color(0xFFFF0044), Color(0xFFB91C1C)),
                        start = Offset(rhombX, rhombY),
                        end = Offset(rhombX + rhombW, rhombY + rhombH)
                    )
                    val rhombusBorder = Stroke(width = 1.dp.toPx())

                    onDrawBehind {
                        ringItems.forEach { (ringX, brush, arcTopLeft) ->
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.6f),
                                radius = ringR,
                                center = Offset(ringX + shadowDx, ringY + shadowDy),
                                style = ringStroke
                            )
                            drawCircle(
                                brush = brush,
                                radius = ringR,
                                center = Offset(ringX, ringY),
                                style = ringStroke
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = 200f,
                                sweepAngle = 70f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = ringArcSize,
                                style = highlightStroke
                            )
                        }
                        drawPath(path = rhombus, brush = rhombusBrush)
                        drawPath(path = rhombus, color = Color.White.copy(alpha = 0.55f), style = rhombusBorder)
                    }
                }
        )
    }
}
