package com.example.ui.components

import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.SweepGradient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class RgbAnimState(
    val shimmerPhase: Float = 0.5f,
    val beatPulse: Float = 0.85f,
    val perimeterPhase: Float = 0f,
    val rotationAngle: Float = 0f,
    val effectivePulse: Float = 0.88f
)

@Composable
internal fun CarCockpitSkinCanvas(
    skin: CarSkinTheme,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    pulseProvider: () -> Float,
    isPlaying: Boolean,
    enableAmbientWash: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) {
                return@drawWithCache onDrawBehind {}
            }

            // Cache static edge gradients once per size & color
            val topWashBrush = Brush.verticalGradient(
                colors = listOf(primaryColor, Color.Transparent),
                startY = 0f,
                endY = h * 0.28f
            )
            val bottomWashBrush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, accentColor),
                startY = h * 0.72f,
                endY = h
            )
            val leftWashBrush = Brush.horizontalGradient(
                colors = listOf(primaryColor, Color.Transparent),
                startX = 0f,
                endX = w * 0.18f
            )
            val rightWashBrush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, accentColor),
                startX = w * 0.82f,
                endX = w
            )
            val topWashSize = Size(w, h * 0.28f)
            val bottomWashOffset = Offset(0f, h * 0.72f)
            val sideWashSize = Size(w * 0.18f, h)
            val rightWashOffset = Offset(w * 0.82f, 0f)

            // Precompute skin geometry
            val tachLines = if (skin == CarSkinTheme.HYPER_TACH) {
                val cy = h * 0.48f
                val step = 12.dp.toPx()
                val dropY = 10.dp.toPx()
                (0 until 4).map { i ->
                    val yOff = (i - 1.5f) * step
                    Triple(
                        Offset(0f, cy + yOff) to Offset(w * 0.14f, cy + yOff - dropY),
                        Offset(w, cy + yOff) to Offset(w * 0.86f, cy + yOff - dropY),
                        0.14f - i * 0.02f
                    )
                }
            } else emptyList()
            val tachStroke = 1.4.dp.toPx()

            val carbonLines = if (skin == CarSkinTheme.GT_CARBON) {
                val weaveStep = 14.dp.toPx()
                val wingW = w * 0.14f
                val slopeY = 16.dp.toPx()
                val accentOffsetY = 3.dp.toPx()
                val accentEndOffsetY = 14.dp.toPx()
                buildList {
                    var y = h * 0.18f
                    while (y < h * 0.78f) {
                        add(
                            listOf(
                                Offset(0f, y) to Offset(wingW, y + slopeY),
                                Offset(0f, y + accentOffsetY) to Offset(wingW * 0.7f, y + accentEndOffsetY),
                                Offset(w, y) to Offset(w - wingW, y + slopeY),
                                Offset(w, y + accentOffsetY) to Offset(w - wingW * 0.7f, y + accentEndOffsetY)
                            )
                        )
                        y += weaveStep
                    }
                }
            } else emptyList()
            val carbonBaseStroke = 2.dp.toPx()
            val carbonAccentStroke = 1.dp.toPx()

            val hexItems = if (skin == CarSkinTheme.STEALTH_HEX) {
                val hexR = 16.dp.toPx()
                listOf(
                    Offset(w * 0.10f, h * 0.25f),
                    Offset(w * 0.18f, h * 0.29f),
                    Offset(w * 0.90f, h * 0.25f),
                    Offset(w * 0.82f, h * 0.29f),
                    Offset(w * 0.11f, h * 0.68f),
                    Offset(w * 0.89f, h * 0.68f)
                ).mapIndexed { idx, c ->
                    val hexPath = Path()
                    for (v in 0 until 6) {
                        val ang = Math.toRadians((60 * v + 30).toDouble())
                        val vx = c.x + (hexR * cos(ang)).toFloat()
                        val vy = c.y + (hexR * sin(ang)).toFloat()
                        if (v == 0) hexPath.moveTo(vx, vy) else hexPath.lineTo(vx, vy)
                    }
                    hexPath.close()
                    hexPath to (if (idx % 2 == 0) primaryColor else accentColor)
                }
            } else emptyList()
            val hexStroke = Stroke(width = 1.2.dp.toPx())

            val gridBrush = if (skin == CarSkinTheme.CYBER_GRID) {
                Brush.horizontalGradient(listOf(Color.Transparent, primaryColor, accentColor, Color.Transparent))
            } else null
            val gridRows = if (skin == CarSkinTheme.CYBER_GRID) {
                val horizonY = h * 0.66f
                val bottomY = h * 0.94f
                (0..4).map { row ->
                    val t = row / 4f
                    val yPos = horizonY + (bottomY - horizonY) * (t * t)
                    Offset(w * 0.05f, yPos) to Offset(w * 0.95f, yPos)
                }
            } else emptyList()
            val gridRays = if (skin == CarSkinTheme.CYBER_GRID) {
                val horizonY = h * 0.66f
                val bottomY = h * 0.94f
                val vanishX = w / 2f
                val rayShift = 18.dp.toPx()
                (-3..3).map { ray ->
                    Offset(vanishX + ray * rayShift, horizonY) to Offset(vanishX + ray * (w * 0.22f), bottomY)
                }
            } else emptyList()
            val gridRowStroke = 1.dp.toPx()
            val gridRayStroke = 0.9.dp.toPx()

            onDrawBehind {
                val beatPulse = pulseProvider()

                if (enableAmbientWash) {
                    val topWashAlpha = (0.20f * beatPulse).coerceIn(0.06f, 0.36f)
                    val bottomWashAlpha = (0.22f * beatPulse).coerceIn(0.08f, 0.40f)
                    val sideWashAlpha = (0.14f * beatPulse).coerceIn(0.04f, 0.26f)
                    drawRect(brush = topWashBrush, size = topWashSize, alpha = topWashAlpha)
                    drawRect(brush = bottomWashBrush, topLeft = bottomWashOffset, size = topWashSize, alpha = bottomWashAlpha)
                    drawRect(brush = leftWashBrush, size = sideWashSize, alpha = sideWashAlpha)
                    drawRect(brush = rightWashBrush, topLeft = rightWashOffset, size = sideWashSize, alpha = sideWashAlpha)
                }

                when (skin) {
                    CarSkinTheme.PURE_OLED -> Unit
                    CarSkinTheme.HYPER_TACH -> {
                        tachLines.forEach { (leftPair, rightPair, baseAlpha) ->
                            val alpha = (baseAlpha * beatPulse).coerceAtMost(0.32f)
                            drawLine(color = primaryColor.copy(alpha = alpha), start = leftPair.first, end = leftPair.second, strokeWidth = tachStroke)
                            drawLine(color = accentColor.copy(alpha = alpha), start = rightPair.first, end = rightPair.second, strokeWidth = tachStroke)
                        }
                    }
                    CarSkinTheme.GT_CARBON -> {
                        val accentAlpha = (0.16f * beatPulse).coerceAtMost(0.35f)
                        val wingBaseColor = Color(0xFF1F2937).copy(alpha = 0.55f)
                        carbonLines.forEach { pts ->
                            drawLine(color = wingBaseColor, start = pts[0].first, end = pts[0].second, strokeWidth = carbonBaseStroke)
                            drawLine(color = primaryColor.copy(alpha = accentAlpha), start = pts[1].first, end = pts[1].second, strokeWidth = carbonAccentStroke)
                            drawLine(color = wingBaseColor, start = pts[2].first, end = pts[2].second, strokeWidth = carbonBaseStroke)
                            drawLine(color = accentColor.copy(alpha = accentAlpha), start = pts[3].first, end = pts[3].second, strokeWidth = carbonAccentStroke)
                        }
                    }
                    CarSkinTheme.STEALTH_HEX -> {
                        val alpha = (0.28f * beatPulse).coerceAtMost(0.45f)
                        hexItems.forEach { (path, col) ->
                            drawPath(path = path, color = col.copy(alpha = alpha), style = hexStroke)
                        }
                    }
                    CarSkinTheme.CYBER_GRID -> {
                        val gridAlpha = if (isPlaying) (0.30f * beatPulse).coerceAtMost(0.45f) else 0.14f
                        gridBrush?.let { gb ->
                            gridRows.forEach { (s, e) ->
                                drawLine(brush = gb, start = s, end = e, alpha = gridAlpha, strokeWidth = gridRowStroke)
                            }
                        }
                        val rayColor = secondaryColor.copy(alpha = gridAlpha * 0.75f)
                        gridRays.forEach { (s, e) ->
                            drawLine(color = rayColor, start = s, end = e, strokeWidth = gridRayStroke)
                        }
                    }
                }
            }
        }
    )
}

@Composable
internal fun CenterTachometerRingCanvas(
    bpm: Int,
    pulseProvider: () -> Float,
    isPlaying: Boolean,
    isGtWing: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.drawWithCache {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val gaugeR = (minOf(size.width, size.height) / 2f) - 4.dp.toPx()
            val arcTopLeft = Offset(cx - gaugeR, cy - gaugeR)
            val arcSize = Size(gaugeR * 2f, gaugeR * 2f)
            val bgStroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            val liveStroke = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round)
            val gtStroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            val sweepBrush = Brush.sweepGradient(
                colors = listOf(primaryColor, secondaryColor, accentColor, primaryColor),
                center = Offset(cx, cy)
            )
            val outerR = gaugeR + 3.dp.toPx()
            val outerTopLeft = Offset(cx - outerR, cy - outerR)
            val outerSize = Size(outerR * 2f, outerR * 2f)

            val totalTicks = 24
            val majorStroke = 1.8.dp.toPx()
            val minorStroke = 1.dp.toPx()
            val ticks = (0..totalTicks).map { i ->
                val deg = 135f + (270f / totalTicks) * i
                val rad = Math.toRadians(deg.toDouble())
                val isMajor = i % 3 == 0
                val isRedline = i >= (totalTicks * 0.78f).toInt()
                val innerR = gaugeR - if (isMajor) 12.dp.toPx() else 7.dp.toPx()
                val rOut = gaugeR - 3.dp.toPx()
                val p1 = Offset(cx + (innerR * cos(rad)).toFloat(), cy + (innerR * sin(rad)).toFloat())
                val p2 = Offset(cx + (rOut * cos(rad)).toFloat(), cy + (rOut * sin(rad)).toFloat())
                Triple(p1 to p2, isMajor, isRedline)
            }
            val baseFraction = ((bpm - 65f) / 115f).coerceIn(0.25f, 0.78f)

            onDrawBehind {
                val beatPulse = pulseProvider()
                drawArc(
                    color = Color(0xFF171B24),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = bgStroke
                )

                val liveSweep = 270f * if (isPlaying) {
                    (baseFraction + 0.22f * beatPulse.coerceAtMost(1f)).coerceIn(0.25f, 0.98f)
                } else {
                    0.22f
                }
                drawArc(
                    brush = sweepBrush,
                    startAngle = 135f,
                    sweepAngle = liveSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = liveStroke
                )

                val redlineAlpha = 0.90f * beatPulse.coerceAtMost(1f)
                val redlineCol = accentColor.copy(alpha = redlineAlpha)
                val majorCol = primaryColor.copy(alpha = 0.85f)
                val minorCol = Color.White.copy(alpha = 0.30f)

                ticks.forEach { (pts, isMajor, isRedline) ->
                    drawLine(
                        color = when {
                            isRedline -> redlineCol
                            isMajor -> majorCol
                            else -> minorCol
                        },
                        start = pts.first,
                        end = pts.second,
                        strokeWidth = if (isMajor) majorStroke else minorStroke,
                        cap = StrokeCap.Round
                    )
                }

                if (isGtWing) {
                    val gtAlpha = 0.45f * beatPulse.coerceAtMost(1f)
                    drawArc(
                        color = secondaryColor.copy(alpha = gtAlpha),
                        startAngle = -35f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerSize,
                        style = gtStroke
                    )
                    drawArc(
                        color = primaryColor.copy(alpha = gtAlpha),
                        startAngle = 145f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = outerTopLeft,
                        size = outerSize,
                        style = gtStroke
                    )
                }
            }
        }
    )
}

@Composable
fun CarFullPerimeterRgbLaserCanvas(
    shimmerPhase: Float,
    beatPulse: Float,
    perimeterPhase: Float,
    rotationAngle: Float,
    edgeColors: List<Color>,
    glowIntensity: Float,
    modifier: Modifier = Modifier,
    enableAmbientWash: Boolean = true,
    enableCometTrails: Boolean = true,
    animStateProvider: State<RgbAnimState>? = null
) {
    val shaderMatrix = remember { Matrix() }
    val sweepPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            style = AndroidPaint.Style.STROKE
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }
    }

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) {
                return@drawWithCache onDrawBehind {}
            }

            val centerOffset = Offset(w / 2f, h / 2f)
            val palette = if (edgeColors.size >= 2) {
                if (edgeColors.first() != edgeColors.last()) edgeColors + edgeColors.first() else edgeColors
            } else {
                listOf(Color(0xFF00F7FF), Color(0xFF1C69D4), Color(0xFFFF003C), Color(0xFF00F7FF))
            }
            val tlColor = palette.first()
            val trColor = palette.getOrElse(1) { palette.first() }
            val blColor = palette.getOrElse(palette.size / 2) { palette.last() }
            val brColor = palette.getOrElse((palette.size - 2).coerceAtLeast(0)) { palette.last() }

            // Cache corner spotlight brushes
            val cornerSpotlightRadius = (minOf(w, h) * 0.44f).coerceAtLeast(150f)
            val cachedCornerWashes = listOf(
                Offset(0f, 0f) to tlColor,
                Offset(w, 0f) to trColor,
                Offset(0f, h) to blColor,
                Offset(w, h) to brColor
            ).map { (origin, col) ->
                val brush = Brush.radialGradient(
                    colors = listOf(col, col.copy(alpha = 0.34f), Color.Transparent),
                    center = origin,
                    radius = cornerSpotlightRadius
                )
                origin to brush
            }

            val cornerR = 26.dp.toPx()
            val strokeInset = 8.dp.toPx()
            val rectPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(strokeInset, strokeInset, w - strokeInset, h - strokeInset),
                        cornerRadius = CornerRadius(cornerR, cornerR)
                    )
                )
            }
            val androidRectPath = rectPath.asAndroidPath()

            // Cache SweepGradient shaders (rotated via local Matrix instead of reallocating!)
            val colorInts = palette.map { it.toArgb() }.toIntArray()
            val rotatingSweepShader = SweepGradient(centerOffset.x, centerOffset.y, colorInts, null)
            val counterColors = intArrayOf(
                palette.first().copy(alpha = 0.95f).toArgb(),
                Color.White.copy(alpha = 0.85f).toArgb(),
                palette[palette.size / 2].toArgb(),
                Color.White.copy(alpha = 0.85f).toArgb(),
                palette.first().copy(alpha = 0.95f).toArgb()
            )
            val counterShader = SweepGradient(centerOffset.x, centerOffset.y, counterColors, null)

            val laserCoreWidth = 3.6.dp.toPx()
            val counterCoreWidth = 5.2.dp.toPx()
            val auraBase = 34.dp.toPx()
            val auraMin = 24.dp.toPx()
            val auraMax = 46.dp.toPx()
            val midBase = 12.dp.toPx()
            val midMin = 9.dp.toPx()
            val midMax = 18.dp.toPx()

            val straightTopBottom = (w - 2 * cornerR - 2 * strokeInset).coerceAtLeast(10f)
            val straightLeftRight = (h - 2 * cornerR - 2 * strokeInset).coerceAtLeast(10f)
            val cornerArcLen = (0.5f * PI.toFloat() * cornerR)
            val totalPerimeter = 2 * straightTopBottom + 2 * straightLeftRight + 4 * cornerArcLen

            fun getPerimeterPoint(fraction: Float): Offset {
                var d = (fraction.mod(1.0f) + 1.0f).mod(1.0f) * totalPerimeter
                val halfTop = straightTopBottom / 2f
                if (d < halfTop) return Offset(centerOffset.x + d, strokeInset)
                d -= halfTop
                if (d < cornerArcLen) {
                    val ang = -PI.toFloat() / 2f + (d / cornerArcLen) * (PI.toFloat() / 2f)
                    return Offset((w - strokeInset - cornerR) + cornerR * cos(ang), (strokeInset + cornerR) + cornerR * sin(ang))
                }
                d -= cornerArcLen
                if (d < straightLeftRight) return Offset(w - strokeInset, strokeInset + cornerR + d)
                d -= straightLeftRight
                if (d < cornerArcLen) {
                    val ang = (d / cornerArcLen) * (PI.toFloat() / 2f)
                    return Offset((w - strokeInset - cornerR) + cornerR * cos(ang), (h - strokeInset - cornerR) + cornerR * sin(ang))
                }
                d -= cornerArcLen
                if (d < straightTopBottom) return Offset(w - strokeInset - cornerR - d, h - strokeInset)
                d -= straightTopBottom
                if (d < cornerArcLen) {
                    val ang = PI.toFloat() / 2f + (d / cornerArcLen) * (PI.toFloat() / 2f)
                    return Offset((strokeInset + cornerR) + cornerR * cos(ang), (h - strokeInset - cornerR) + cornerR * sin(ang))
                }
                d -= cornerArcLen
                if (d < straightLeftRight) return Offset(strokeInset, h - strokeInset - cornerR - d)
                d -= straightLeftRight
                if (d < cornerArcLen) {
                    val ang = PI.toFloat() + (d / cornerArcLen) * (PI.toFloat() / 2f)
                    return Offset((strokeInset + cornerR) + cornerR * cos(ang), (strokeInset + cornerR) + cornerR * sin(ang))
                }
                d -= cornerArcLen
                return Offset(strokeInset + cornerR + d, strokeInset)
            }

            val cornerCenters = listOf(
                Offset(strokeInset + cornerR * 0.72f, strokeInset + cornerR * 0.72f) to tlColor,
                Offset(w - strokeInset - cornerR * 0.72f, strokeInset + cornerR * 0.72f) to trColor,
                Offset(strokeInset + cornerR * 0.72f, h - strokeInset - cornerR * 0.72f) to blColor,
                Offset(w - strokeInset - cornerR * 0.72f, h - strokeInset - cornerR * 0.72f) to brColor
            )
            val cometColor1 = palette.first()
            val cometColor2 = palette.getOrElse(palette.size / 2) { palette.last() }
            val cometGlowR = 18.dp.toPx()
            val cometCoreR = 4.6.dp.toPx()
            val trailBaseR = 11.dp.toPx()
            val trailStepR = 1.6.dp.toPx()
            val sparkBaseR = 4.5.dp.toPx()

            onDrawBehind {
                val live = animStateProvider?.value
                val liveShimmer = live?.shimmerPhase ?: shimmerPhase
                val livePulse = live?.effectivePulse ?: beatPulse
                val livePerim = live?.perimeterPhase ?: perimeterPhase
                val liveAngle = live?.rotationAngle ?: rotationAngle

                val clampedPulse = livePulse.coerceIn(0.62f, 1.45f)

                if (enableAmbientWash) {
                    val spotlightAlpha = (0.26f * clampedPulse * glowIntensity).coerceIn(0.14f, 0.44f)
                    cachedCornerWashes.forEach { (origin, brush) ->
                        drawCircle(
                            brush = brush,
                            radius = cornerSpotlightRadius,
                            center = origin,
                            alpha = spotlightAlpha
                        )
                    }
                }

                // Rotate cached SweepGradient in-place
                shaderMatrix.reset()
                shaderMatrix.setRotate(liveAngle, centerOffset.x, centerOffset.y)
                rotatingSweepShader.setLocalMatrix(shaderMatrix)

                drawIntoCanvas { canvas ->
                    val nc = canvas.nativeCanvas
                    sweepPaint.shader = rotatingSweepShader

                    if (enableAmbientWash) {
                        sweepPaint.strokeWidth = (auraBase * (0.85f + 0.22f * clampedPulse)).coerceIn(auraMin, auraMax)
                        sweepPaint.alpha = ((0.46f * clampedPulse * glowIntensity).coerceIn(0.24f, 0.78f) * 255f).toInt()
                        nc.drawPath(androidRectPath, sweepPaint)
                    }

                    sweepPaint.strokeWidth = (midBase * (0.85f + 0.20f * clampedPulse)).coerceIn(midMin, midMax)
                    sweepPaint.alpha = ((0.84f * clampedPulse * glowIntensity).coerceIn(0.52f, 1.0f) * 255f).toInt()
                    nc.drawPath(androidRectPath, sweepPaint)

                    sweepPaint.strokeWidth = laserCoreWidth
                    sweepPaint.alpha = 255
                    nc.drawPath(androidRectPath, sweepPaint)

                    if (enableAmbientWash) {
                        val shimmerMod = 0.84f + 0.16f * sin(liveShimmer * 2f * PI.toFloat())
                        shaderMatrix.reset()
                        shaderMatrix.setRotate(-liveAngle * 0.65f, centerOffset.x, centerOffset.y)
                        counterShader.setLocalMatrix(shaderMatrix)
                        sweepPaint.shader = counterShader
                        sweepPaint.strokeWidth = counterCoreWidth
                        sweepPaint.alpha = ((0.44f * clampedPulse * shimmerMod * glowIntensity).coerceAtMost(0.78f) * 255f).toInt()
                        nc.drawPath(androidRectPath, sweepPaint)
                    }
                }

                if (enableCometTrails) {
                    val comet1Pt = getPerimeterPoint(livePerim)
                    val cometGlowAlpha = (0.60f * clampedPulse * glowIntensity).coerceAtMost(0.88f)
                    drawCircle(color = cometColor1, radius = cometGlowR * (0.8f + 0.3f * clampedPulse), center = comet1Pt, alpha = cometGlowAlpha)
                    drawCircle(color = Color.White, radius = cometCoreR, center = comet1Pt, alpha = 0.98f)
                    for (step in 1..4) {
                        val trailPt = getPerimeterPoint(livePerim - step * 0.018f)
                        val trailAlpha = ((0.50f - step * 0.10f) * clampedPulse * glowIntensity).coerceAtLeast(0.08f)
                        drawCircle(color = cometColor1, radius = trailBaseR - step * trailStepR, center = trailPt, alpha = trailAlpha)
                    }

                    val comet2Pt = getPerimeterPoint(1f - livePerim)
                    drawCircle(color = cometColor2, radius = cometGlowR * (0.8f + 0.3f * clampedPulse), center = comet2Pt, alpha = cometGlowAlpha)
                    drawCircle(color = Color.White, radius = cometCoreR, center = comet2Pt, alpha = 0.98f)
                    for (step in 1..4) {
                        val trailPt = getPerimeterPoint(1f - livePerim + step * 0.018f)
                        val trailAlpha = ((0.50f - step * 0.10f) * clampedPulse * glowIntensity).coerceAtLeast(0.08f)
                        drawCircle(color = cometColor2, radius = trailBaseR - step * trailStepR, center = trailPt, alpha = trailAlpha)
                    }
                }

                val sparkR = sparkBaseR * (0.78f + 0.32f * clampedPulse.coerceAtMost(1.3f))
                val sparkGlowAlpha = (0.48f * clampedPulse * glowIntensity).coerceAtMost(0.80f)
                cornerCenters.forEach { (pt, col) ->
                    drawCircle(color = col, radius = sparkR * 2.8f, center = pt, alpha = sparkGlowAlpha)
                    drawCircle(color = Color.White, radius = sparkR, center = pt, alpha = 0.94f)
                }
            }
        }
    )
}

@Composable
internal fun CarEditionBadge(
    badgeTitle: String,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    skinLabel: String
) {
    val borderBrush = remember(primaryColor, secondaryColor, accentColor) {
        Brush.horizontalGradient(
            listOf(
                primaryColor.copy(alpha = 0.85f),
                secondaryColor.copy(alpha = 0.90f),
                accentColor.copy(alpha = 0.85f)
            )
        )
    }
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = Color(0xFF0C0E14),
        border = BorderStroke(0.85.dp, borderBrush)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 20.dp, height = 11.dp)
                    .drawWithCache {
                        val slant = 3.5.dp.toPx()
                        val stripeW = 3.6.dp.toPx()
                        val gap = 1.6.dp.toPx()
                        val stripes = listOf(primaryColor, secondaryColor, accentColor).mapIndexed { idx, col ->
                            val x0 = idx * (stripeW + gap)
                            val p = Path().apply {
                                moveTo(x0 + slant, 0f)
                                lineTo(x0 + slant + stripeW, 0f)
                                lineTo(x0 + stripeW, size.height)
                                lineTo(x0, size.height)
                                close()
                            }
                            p to col
                        }
                        onDrawBehind {
                            stripes.forEach { (p, col) -> drawPath(p, color = col) }
                        }
                    }
            )

            Text(
                text = "$badgeTitle • $skinLabel",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp
                ),
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
