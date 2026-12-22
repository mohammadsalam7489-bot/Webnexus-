package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.ChristmasCrimson
import com.example.ui.theme.ChristmasFrostCyan
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasHollyGreen
import com.example.ui.theme.ChristmasPine
import com.example.ui.theme.ChristmasSnow
import com.example.ui.theme.ElectricCyan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure Kotlin math for the app-wide idle Winter Frost & Children Snow Play screensaver.
 */
object WinterFrostIdleMath {
    const val IDLE_DELAY_MS: Long = 8_500L
    const val FREEZE_RAMP_MS: Long = 3_600L

    fun computeTargetFreezeFraction(elapsedIdleMs: Long, enabled: Boolean): Float {
        if (!enabled) return 0f
        if (elapsedIdleMs < IDLE_DELAY_MS) return 0f
        val extra = (elapsedIdleMs - IDLE_DELAY_MS).toFloat()
        return (extra / FREEZE_RAMP_MS.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Smooth cyclic progress (0..1) controlling the little house construction stages:
     * 0.00..0.28 -> cabin walls rise
     * 0.28..0.55 -> timber & snow roof built
     * 0.55..0.90 -> warm golden lights glow + chimney smokes peacefully
     * 0.90..1.00 -> gentle sparkle reset
     */
    fun computeHouseStageProgress(loopPhase: Float): Float {
        val wrapped = ((loopPhase % 1f) + 1f) % 1f
        return when {
            wrapped < 0.78f -> (wrapped / 0.55f).coerceIn(0f, 1f)
            wrapped < 0.92f -> 1f
            else -> ((1f - wrapped) / 0.08f).coerceIn(0f, 1f)
        }
    }

    fun shouldAcceptMeltRipple(freezeFraction: Float): Boolean = freezeFraction > 0.04f
}

/**
 * Process-wide interaction tracker shared between MainActivity root window and Sheet DialogWindows
 * so touching anywhere resets the frost immediately without swallowing clicks or swipes.
 */
object AppFrostIdleStateHolder {
    private val _lastInteractionMs = MutableStateFlow(System.currentTimeMillis())
    val lastInteractionMs: StateFlow<Long> = _lastInteractionMs.asStateFlow()

    private val _lastTouchOffset = MutableStateFlow<Offset?>(null)
    val lastTouchOffset: StateFlow<Offset?> = _lastTouchOffset.asStateFlow()

    private val _touchSequence = MutableStateFlow(0)
    val touchSequence: StateFlow<Int> = _touchSequence.asStateFlow()

    fun recordTouch(position: Offset? = null) {
        _lastInteractionMs.value = System.currentTimeMillis()
        if (position != null) {
            _lastTouchOffset.value = position
            _touchSequence.value = _touchSequence.value + 1
        }
    }
}

/**
 * Observes pointer events at [PointerEventPass.Initial] without ever consuming them,
 * ensuring zero impact on child buttons, sliders, lists, or gestures.
 */
fun Modifier.trackFrostTouch(): Modifier = composed {
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val touched = event.changes.any { change ->
                    change.pressed ||
                        change.changedToDownIgnoreConsumed() ||
                        change.position != change.previousPosition
                }
                if (touched) {
                    val pos = event.changes.firstOrNull()?.position
                    AppFrostIdleStateHolder.recordTouch(pos)
                }
            }
        }
    }
}

/**
 * App-wide container wrapper that tracks idle time non-invasively and drapes the glowing
 * Winter Frost + Children Playing / House Building animation on top when idle.
 */
@Composable
fun WinterFrostIdleBox(
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.trackFrostTouch()
    ) {
        content()
        WinterFrostIdleOverlay(
            enabled = enabled,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Drop-in frost & winter playground wrapper for ModalBottomSheet content (uses matchParentSize
 * so it wraps sheet content height naturally without expanding collapsed sheets).
 */
@Composable
fun WinterFrostSheetBox(
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.trackFrostTouch()
    ) {
        content()
        WinterFrostIdleOverlay(
            enabled = enabled,
            modifier = Modifier.matchParentSize()
        )
    }
}

private data class FrostFlakeSeed(
    val xRatio: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val swayDp: Float,
    val isCrystal: Boolean,
    val alpha: Float
)

/**
 * Non-blocking icy frost perimeter + falling snow + animated children building a snow house
 * and snowman along the bottom snowbank whenever user is idle, smoothly melting on any tap.
 */
@Composable
fun WinterFrostIdleOverlay(
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lastTouchMs by AppFrostIdleStateHolder.lastInteractionMs.collectAsStateWithLifecycle()
    val lastTouchPos by AppFrostIdleStateHolder.lastTouchOffset.collectAsStateWithLifecycle()
    val touchSeq by AppFrostIdleStateHolder.touchSequence.collectAsStateWithLifecycle()

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(enabled) {
        while (isActive) {
            nowMs = System.currentTimeMillis()
            delay(320L)
        }
    }

    val targetFreeze = WinterFrostIdleMath.computeTargetFreezeFraction(
        elapsedIdleMs = (nowMs - lastTouchMs).coerceAtLeast(0L),
        enabled = enabled
    )

    val freeze by animateFloatAsState(
        targetValue = targetFreeze,
        animationSpec = if (targetFreeze > 0.01f) {
            tween(durationMillis = 1_600, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 580, easing = FastOutSlowInEasing)
        },
        label = "winter_frost_freeze"
    )

    val meltRipple = remember { Animatable(0f) }
    LaunchedEffect(touchSeq) {
        if (touchSeq > 0 && WinterFrostIdleMath.shouldAcceptMeltRipple(freeze)) {
            meltRipple.snapTo(0.01f)
            meltRipple.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
            meltRipple.snapTo(0f)
        }
    }

    if (freeze <= 0.005f && meltRipple.value <= 0.01f) return

    val flakes = remember {
        List(32) { idx ->
            FrostFlakeSeed(
                xRatio = ((idx * 41 + 11) % 97) / 97f,
                yOffset = ((idx * 59 + 19) % 100) / 100f,
                speed = 0.65f + (idx % 4) * 0.16f,
                sizeDp = 1.8f + (idx % 3) * 0.9f,
                swayDp = 7f + (idx % 4) * 3.5f,
                isCrystal = idx % 3 == 0,
                alpha = 0.34f + (idx % 4) * 0.12f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "winter_frost_scene")
    val snowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 13_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_drift_phase"
    )
    val playCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "kids_play_cycle"
    )

    val hillPath = remember { Path() }
    val roofPath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("winter_frost_idle_overlay")
    ) {
        val w = size.width
        val h = size.height
        val twoPi = (2.0 * PI).toFloat()

        if (freeze > 0.005f) {
            // 1. Full-Screen Translucent Frozen Glass Sheet (keeps tabs, icons & songs clearly legible behind ice)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFCFF2FF).copy(alpha = 0.24f * freeze),
                        Color(0xFFB3E8FF).copy(alpha = 0.17f * freeze),
                        Color(0xFFDFF7FF).copy(alpha = 0.22f * freeze)
                    )
                ),
                size = size
            )

            // Diagonal frozen glass specular sheen across the full screen
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f * freeze),
                        Color.Transparent,
                        ChristmasFrostCyan.copy(alpha = 0.10f * freeze),
                        Color.Transparent,
                        Color.White.copy(alpha = 0.12f * freeze)
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h)
                ),
                size = size
            )

            // Deeper frosted perimeter vignette so edges look thickly frozen while center tabs stay sharp
            val cornerRadius = maxOf(w, h) * 0.85f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFE3F9FF).copy(alpha = 0.05f * freeze),
                        Color(0xFF9DE6FF).copy(alpha = 0.14f * freeze),
                        ChristmasFrostCyan.copy(alpha = 0.26f * freeze),
                        ChristmasSnow.copy(alpha = 0.36f * freeze)
                    ),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = cornerRadius
                ),
                size = size
            )

            // Delicate hairline ice fractures & crystalline sparkles scattered across the glass
            val crystalCount = 12
            for (cIdx in 0 until crystalCount) {
                val cx = w * (((cIdx * 29 + 17) % 86) + 7) / 100f
                val cy = h * (((cIdx * 37 + 13) % 74) + 8) / 100f
                val starR = (5f + (cIdx % 4) * 2.5f).dp.toPx() * freeze
                val starAlpha = (0.16f + (cIdx % 3) * 0.06f) * freeze
                for (arm in 0 until 3) {
                    val ang = arm * (PI / 3.0) + cIdx * 0.4
                    val dx = (cos(ang) * starR).toFloat()
                    val dy = (sin(ang) * starR).toFloat()
                    drawLine(
                        color = ChristmasSnow.copy(alpha = starAlpha),
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy),
                        strokeWidth = 0.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Top icy rim frost bar
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ChristmasSnow.copy(alpha = 0.34f * freeze),
                        ChristmasFrostCyan.copy(alpha = 0.16f * freeze),
                        Color.Transparent
                    )
                ),
                topLeft = Offset.Zero,
                size = Size(w, 84.dp.toPx() * freeze.coerceAtLeast(0.35f))
            )

            // Delicate top hanging icicles
            val icicleCount = 16
            val stepX = w / icicleCount.toFloat()
            for (i in 0 until icicleCount) {
                val ix = (i + 0.5f) * stepX
                val icicleLen = ((11f + (i * 19 % 19)) * freeze).dp.toPx()
                val icicleHalf = 4.2.dp.toPx()
                val tipPath = Path().apply {
                    moveTo(ix - icicleHalf, 0f)
                    lineTo(ix + icicleHalf, 0f)
                    lineTo(ix, icicleLen)
                    close()
                }
                drawPath(
                    path = tipPath,
                    brush = Brush.verticalGradient(
                        listOf(
                            ChristmasSnow.copy(alpha = 0.58f * freeze),
                            ChristmasFrostCyan.copy(alpha = 0.22f * freeze)
                        )
                    )
                )
            }

            // 2. Branching Crystal Frost Ferns growing from all 4 corners + side rims
            val branchLen = (minOf(w, h) * 0.25f) * freeze
            drawCornerFrostBranch(Offset(0f, 0f), 0.25f, 1.32f, branchLen, freeze)
            drawCornerFrostBranch(Offset(w, 0f), 1.80f, 2.90f, branchLen, freeze)
            drawCornerFrostBranch(Offset(0f, h), -1.25f, -0.30f, branchLen * 0.92f, freeze)
            drawCornerFrostBranch(Offset(w, h), -2.90f, -1.85f, branchLen * 0.92f, freeze)
            drawCornerFrostBranch(Offset(0f, h * 0.45f), -0.65f, 0.65f, branchLen * 0.55f, freeze * 0.8f)
            drawCornerFrostBranch(Offset(w, h * 0.45f), 2.48f, 3.78f, branchLen * 0.55f, freeze * 0.8f)

            // 3. Drifting Snowflakes
            flakes.forEachIndexed { idx, flake ->
                val py = (flake.yOffset + snowPhase * flake.speed) % 1f
                val y = py * (h + 24.dp.toPx()) - 12.dp.toPx()
                val sway = sin(py * twoPi * 2f + idx * 0.9f) * flake.swayDp.dp.toPx()
                val x = (flake.xRatio * w + sway).coerceIn(4f, w - 4f)
                val r = flake.sizeDp.dp.toPx()
                val alpha = (flake.alpha * freeze).coerceIn(0f, 0.72f)
                if (flake.isCrystal) {
                    val col = ChristmasFrostCyan.copy(alpha = alpha)
                    for (b in 0 until 3) {
                        val a = b * (PI / 3.0) + snowPhase * 2.0 + idx
                        val dx = (cos(a) * r * 1.9f).toFloat()
                        val dy = (sin(a) * r * 1.9f).toFloat()
                        drawLine(
                            color = col,
                            start = Offset(x - dx, y - dy),
                            end = Offset(x + dx, y + dy),
                            strokeWidth = 1.1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                } else {
                    drawCircle(
                        color = ChristmasSnow.copy(alpha = alpha),
                        radius = r,
                        center = Offset(x, y)
                    )
                }
            }

            // 4. Bottom Snowy Hills + Children Playing & Building Cozy Winter House
            val groundTopY = h - (106.dp.toPx() * freeze)
            val baseGroundY = h + 8.dp.toPx()

            // Back snow hill
            hillPath.reset()
            hillPath.moveTo(0f, baseGroundY)
            hillPath.lineTo(0f, groundTopY + 26.dp.toPx())
            hillPath.quadraticTo(w * 0.28f, groundTopY + 4.dp.toPx(), w * 0.56f, groundTopY + 20.dp.toPx())
            hillPath.quadraticTo(w * 0.80f, groundTopY + 34.dp.toPx(), w, groundTopY + 12.dp.toPx())
            hillPath.lineTo(w, baseGroundY)
            hillPath.close()
            drawPath(
                path = hillPath,
                brush = Brush.verticalGradient(
                    listOf(
                        ChristmasFrostCyan.copy(alpha = 0.20f * freeze),
                        Color(0xFFCFF3FF).copy(alpha = 0.28f * freeze)
                    )
                )
            )

            // Front translucent snowy yard mound (lets bottom tabs & icons show clearly behind)
            hillPath.reset()
            hillPath.moveTo(0f, baseGroundY)
            hillPath.lineTo(0f, groundTopY + 38.dp.toPx())
            hillPath.quadraticTo(w * 0.22f, groundTopY + 22.dp.toPx(), w * 0.48f, groundTopY + 34.dp.toPx())
            hillPath.quadraticTo(w * 0.78f, groundTopY + 44.dp.toPx(), w, groundTopY + 26.dp.toPx())
            hillPath.lineTo(w, baseGroundY)
            hillPath.close()
            drawPath(
                path = hillPath,
                brush = Brush.verticalGradient(
                    listOf(
                        ChristmasSnow.copy(alpha = 0.36f * freeze),
                        ChristmasFrostCyan.copy(alpha = 0.28f * freeze)
                    )
                )
            )

            val sceneAlpha = freeze.coerceIn(0f, 1f)
            val yardY = groundTopY + 34.dp.toPx()
            val houseBuild = WinterFrostIdleMath.computeHouseStageProgress(playCycle)

            // Cozy Mini Pine Tree on far left
            drawSnowPineTree(
                baseCenter = Offset(w * 0.11f, yardY - 2.dp.toPx()),
                height = 38.dp.toPx(),
                alpha = sceneAlpha
            )

            // Animated 3-Tier Snowman being built by kids (Left-Center)
            val snowmanProgress = ((playCycle * 1.45f) % 1.25f).coerceIn(0.25f, 1f)
            val snowmanBase = Offset(w * 0.26f, yardY + 2.dp.toPx())
            val waveBob = sin(playCycle * twoPi * 4f) * 2.5.dp.toPx()
            drawPlayfulSnowman(snowmanBase, snowmanProgress, waveBob, sceneAlpha)

            // Child 2 rolling snow / decorating the snowman
            drawSnowChild(
                feet = Offset(w * 0.34f, yardY + 5.dp.toPx()),
                coatColor = ChristmasHollyGreen,
                beanieColor = ChristmasGold,
                scarfColor = ChristmasCrimson,
                jumpOffsetY = -kotlin.math.abs(sin(playCycle * twoPi * 3f)) * 4.dp.toPx(),
                armAngle = -0.5f + sin(playCycle * twoPi * 5f) * 0.45f,
                alpha = sceneAlpha
            )

            // Child 3 jumping & tossing tiny snowballs in the air (Middle Yard)
            val child3Jump = -kotlin.math.abs(sin(playCycle * twoPi * 2.5f)) * 7.5.dp.toPx()
            val child3Pos = Offset(w * 0.50f, yardY + 4.dp.toPx())
            drawSnowChild(
                feet = child3Pos,
                coatColor = ElectricCyan,
                beanieColor = ChristmasCrimson,
                scarfColor = ChristmasGold,
                jumpOffsetY = child3Jump,
                armAngle = -0.8f + cos(playCycle * twoPi * 4f) * 0.6f,
                alpha = sceneAlpha
            )
            // Sparkling snowballs tossed in arc between Child 2 & Child 3
            val ballT = (playCycle * 3f) % 1f
            val ballX = w * (0.37f + ballT * 0.13f)
            val ballY = (yardY - 18.dp.toPx()) - sin(ballT * PI.toFloat()) * 22.dp.toPx()
            drawCircle(
                color = ChristmasSnow.copy(alpha = 0.88f * sceneAlpha),
                radius = 3.2.dp.toPx(),
                center = Offset(ballX, ballY)
            )

            // Cozy House Under Construction on Right-Center
            val houseCenterX = w * 0.74f
            drawBuildingSnowHouse(
                baseCenter = Offset(houseCenterX, yardY + 3.dp.toPx()),
                roofPath = roofPath,
                buildProgress = houseBuild,
                smokePhase = (playCycle * 2f) % 1f,
                alpha = sceneAlpha
            )

            // Child 1 (Builder Kid) placing timber/snow blocks beside the house
            val builderBob = -kotlin.math.abs(sin(playCycle * twoPi * 4f)) * 3.5.dp.toPx()
            drawSnowChild(
                feet = Offset(w * 0.62f, yardY + 5.dp.toPx()),
                coatColor = ChristmasCrimson,
                beanieColor = ChristmasSnow,
                scarfColor = ChristmasFrostCyan,
                jumpOffsetY = builderBob,
                armAngle = -0.35f + sin(playCycle * twoPi * 6f) * 0.5f,
                alpha = sceneAlpha
            )

            // Snow pine tree on right edge
            drawSnowPineTree(
                baseCenter = Offset(w * 0.90f, yardY),
                height = 34.dp.toPx(),
                alpha = sceneAlpha
            )
        }

        // 5. Warm Golden-Ice Melt Ripple at exact tap spot
        val touchCenter = lastTouchPos
        val rippleProgress = meltRipple.value
        if (touchCenter != null && rippleProgress > 0.01f) {
            val rAlpha = (1f - rippleProgress).coerceIn(0f, 1f)
            val radius = (18.dp.toPx() + rippleProgress * 92.dp.toPx())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ChristmasGold.copy(alpha = 0.34f * rAlpha),
                        ChristmasFrostCyan.copy(alpha = 0.22f * rAlpha),
                        Color.Transparent
                    ),
                    center = touchCenter,
                    radius = radius
                ),
                radius = radius,
                center = touchCenter
            )
            drawCircle(
                color = ChristmasSnow.copy(alpha = 0.55f * rAlpha),
                radius = radius * 0.82f,
                center = touchCenter,
                style = Stroke(width = 2.dp.toPx() * rAlpha)
            )
        }
    }
}

private fun DrawScope.drawCornerFrostBranch(
    origin: Offset,
    startAngleRad: Float,
    endAngleRad: Float,
    length: Float,
    alphaFactor: Float
) {
    if (length <= 4f) return
    val rays = 5
    for (i in 0 until rays) {
        val t = i.toFloat() / (rays - 1).coerceAtLeast(1)
        val angle = startAngleRad + (endAngleRad - startAngleRad) * t
        val rayLen = length * (0.72f + (i % 2) * 0.28f)
        val ex = origin.x + cos(angle) * rayLen
        val ey = origin.y + sin(angle) * rayLen
        drawLine(
            color = ChristmasFrostCyan.copy(alpha = 0.42f * alphaFactor),
            start = origin,
            end = Offset(ex, ey),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Tiny sub-feathers along each frost ray
        for (step in listOf(0.42f, 0.70f)) {
            val mx = origin.x + cos(angle) * (rayLen * step)
            val my = origin.y + sin(angle) * (rayLen * step)
            val subLen = rayLen * 0.22f
            for (dir in listOf(-0.62f, 0.62f)) {
                drawLine(
                    color = ChristmasSnow.copy(alpha = 0.40f * alphaFactor),
                    start = Offset(mx, my),
                    end = Offset(mx + cos(angle + dir) * subLen, my + sin(angle + dir) * subLen),
                    strokeWidth = 0.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawSnowPineTree(
    baseCenter: Offset,
    height: Float,
    alpha: Float
) {
    val trunkW = height * 0.14f
    val trunkH = height * 0.20f
    drawRect(
        color = Color(0xFF6B4423).copy(alpha = 0.85f * alpha),
        topLeft = Offset(baseCenter.x - trunkW * 0.5f, baseCenter.y - trunkH),
        size = Size(trunkW, trunkH)
    )
    for (tier in 0..2) {
        val bottomY = baseCenter.y - trunkH * 0.8f - tier * (height * 0.22f)
        val topY = bottomY - height * 0.34f
        val halfW = height * (0.34f - tier * 0.07f)
        val path = Path().apply {
            moveTo(baseCenter.x, topY)
            lineTo(baseCenter.x - halfW, bottomY)
            lineTo(baseCenter.x + halfW, bottomY)
            close()
        }
        drawPath(path = path, color = ChristmasPine.copy(alpha = 0.88f * alpha))
        // Snow dusting on pine branch tip
        drawLine(
            color = ChristmasSnow.copy(alpha = 0.78f * alpha),
            start = Offset(baseCenter.x - halfW * 0.65f, bottomY - (bottomY - topY) * 0.36f),
            end = Offset(baseCenter.x, topY),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawPlayfulSnowman(
    baseCenter: Offset,
    progress: Float,
    armWaveOffsetPx: Float,
    alpha: Float
) {
    val bottomR = 11.dp.toPx()
    val midR = 8.2.dp.toPx()
    val headR = 5.8.dp.toPx()

    val bottomCenter = Offset(baseCenter.x, baseCenter.y - bottomR * 0.85f)
    drawCircle(
        color = ChristmasSnow.copy(alpha = 0.92f * alpha),
        radius = bottomR,
        center = bottomCenter
    )
    if (progress > 0.42f) {
        val midCenter = Offset(baseCenter.x, bottomCenter.y - bottomR - midR * 0.55f)
        drawCircle(
            color = ChristmasSnow.copy(alpha = 0.95f * alpha),
            radius = midR,
            center = midCenter
        )
        // Festive red scarf
        drawRoundRect(
            color = ChristmasCrimson.copy(alpha = 0.92f * alpha),
            topLeft = Offset(midCenter.x - midR * 0.75f, midCenter.y - midR * 0.95f),
            size = Size(midR * 1.5f, 3.2.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Twig arms
        drawLine(
            color = Color(0xFF5C3A21).copy(alpha = 0.85f * alpha),
            start = Offset(midCenter.x - midR * 0.7f, midCenter.y),
            end = Offset(midCenter.x - midR - 7.dp.toPx(), midCenter.y - 4.dp.toPx() + armWaveOffsetPx),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF5C3A21).copy(alpha = 0.85f * alpha),
            start = Offset(midCenter.x + midR * 0.7f, midCenter.y),
            end = Offset(midCenter.x + midR + 7.dp.toPx(), midCenter.y - 4.dp.toPx() - armWaveOffsetPx),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        if (progress > 0.65f) {
            val headCenter = Offset(baseCenter.x, midCenter.y - midR - headR * 0.62f)
            drawCircle(
                color = ChristmasSnow.copy(alpha = 0.97f * alpha),
                radius = headR,
                center = headCenter
            )
            // Coal eyes & carrot nose
            drawCircle(Color(0xFF1F242D).copy(alpha = alpha), radius = 1.dp.toPx(), center = Offset(headCenter.x - 2.dp.toPx(), headCenter.y - 1.2.dp.toPx()))
            drawCircle(Color(0xFF1F242D).copy(alpha = alpha), radius = 1.dp.toPx(), center = Offset(headCenter.x + 2.dp.toPx(), headCenter.y - 1.2.dp.toPx()))
            drawLine(
                color = Color(0xFFFF7A2F).copy(alpha = alpha),
                start = headCenter,
                end = Offset(headCenter.x + 4.5.dp.toPx(), headCenter.y + 0.6.dp.toPx()),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Mini top hat
            drawRect(
                color = Color(0xFF1E222B).copy(alpha = 0.92f * alpha),
                topLeft = Offset(headCenter.x - 4.2.dp.toPx(), headCenter.y - headR - 5.dp.toPx()),
                size = Size(8.4.dp.toPx(), 5.5.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFF1E222B).copy(alpha = 0.95f * alpha),
                topLeft = Offset(headCenter.x - 6.2.dp.toPx(), headCenter.y - headR - 1.dp.toPx()),
                size = Size(12.4.dp.toPx(), 2.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawBuildingSnowHouse(
    baseCenter: Offset,
    roofPath: Path,
    buildProgress: Float,
    smokePhase: Float,
    alpha: Float
) {
    val houseW = 54.dp.toPx()
    val fullWallH = 30.dp.toPx()
    val wallBuild = (buildProgress / 0.50f).coerceIn(0.20f, 1f)
    val wallH = fullWallH * wallBuild
    val leftX = baseCenter.x - houseW * 0.5f
    val wallTopY = baseCenter.y - wallH

    // Cabin wooden walls rising from snowbank
    drawRoundRect(
        color = Color(0xFF8C5332).copy(alpha = 0.92f * alpha),
        topLeft = Offset(leftX, wallTopY),
        size = Size(houseW, wallH),
        cornerRadius = CornerRadius(3.dp.toPx())
    )
    // Cozy wood door
    if (wallBuild > 0.65f) {
        drawRoundRect(
            color = Color(0xFF4E2A17).copy(alpha = 0.94f * alpha),
            topLeft = Offset(baseCenter.x - 5.dp.toPx(), baseCenter.y - 16.dp.toPx()),
            size = Size(10.dp.toPx(), 16.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
        // Warm glowing golden window once mostly constructed
        val glowAlpha = ((buildProgress - 0.60f) / 0.35f).coerceIn(0.15f, 1f)
        drawRoundRect(
            color = ChristmasGold.copy(alpha = 0.88f * glowAlpha * alpha),
            topLeft = Offset(baseCenter.x + 10.dp.toPx(), wallTopY + 9.dp.toPx()),
            size = Size(10.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
    }

    // Pitched snowy roof + chimney rising after walls
    if (buildProgress > 0.42f) {
        val roofReveal = ((buildProgress - 0.42f) / 0.38f).coerceIn(0f, 1f)
        val peakY = wallTopY - (20.dp.toPx() * roofReveal)
        // Brick chimney
        val chimX = baseCenter.x + 12.dp.toPx()
        drawRect(
            color = Color(0xFFA94438).copy(alpha = 0.90f * roofReveal * alpha),
            topLeft = Offset(chimX, peakY + 2.dp.toPx()),
            size = Size(6.dp.toPx(), 13.dp.toPx())
        )

        roofPath.reset()
        roofPath.moveTo(leftX - 5.dp.toPx(), wallTopY + 2.dp.toPx())
        roofPath.lineTo(baseCenter.x, peakY)
        roofPath.lineTo(leftX + houseW + 5.dp.toPx(), wallTopY + 2.dp.toPx())
        roofPath.close()
        drawPath(
            path = roofPath,
            color = Color(0xFF45281C).copy(alpha = 0.94f * roofReveal * alpha)
        )
        // Thick snow cap atop the roof
        drawLine(
            color = ChristmasSnow.copy(alpha = 0.94f * roofReveal * alpha),
            start = Offset(leftX - 4.dp.toPx(), wallTopY + 1.dp.toPx()),
            end = Offset(baseCenter.x, peakY),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ChristmasSnow.copy(alpha = 0.94f * roofReveal * alpha),
            start = Offset(baseCenter.x, peakY),
            end = Offset(leftX + houseW + 4.dp.toPx(), wallTopY + 1.dp.toPx()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Warm puffing chimney smoke once house is cozy
        if (buildProgress > 0.72f) {
            for (p in 0..2) {
                val pPhase = (smokePhase + p * 0.33f) % 1f
                val puffY = peakY - 4.dp.toPx() - pPhase * 18.dp.toPx()
                val puffX = chimX + 3.dp.toPx() + sin(pPhase * 5f) * 3.dp.toPx()
                val puffAlpha = (1f - pPhase) * 0.45f * alpha
                drawCircle(
                    color = ChristmasSnow.copy(alpha = puffAlpha),
                    radius = (2.2f + pPhase * 3f).dp.toPx(),
                    center = Offset(puffX, puffY)
                )
            }
        }
    }
}

private fun DrawScope.drawSnowChild(
    feet: Offset,
    coatColor: Color,
    beanieColor: Color,
    scarfColor: Color,
    jumpOffsetY: Float,
    armAngle: Float,
    alpha: Float
) {
    val bodyBaseY = feet.y + jumpOffsetY
    val bootOffset = 2.6.dp.toPx()
    // Little boots
    drawCircle(Color(0xFF2B2320).copy(alpha = alpha), radius = 2.2.dp.toPx(), center = Offset(feet.x - bootOffset, bodyBaseY))
    drawCircle(Color(0xFF2B2320).copy(alpha = alpha), radius = 2.2.dp.toPx(), center = Offset(feet.x + bootOffset, bodyBaseY))

    // Legs / snow pants
    drawLine(
        color = Color(0xFF273447).copy(alpha = 0.92f * alpha),
        start = Offset(feet.x - bootOffset, bodyBaseY - 1.dp.toPx()),
        end = Offset(feet.x - 1.5.dp.toPx(), bodyBaseY - 7.dp.toPx()),
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF273447).copy(alpha = 0.92f * alpha),
        start = Offset(feet.x + bootOffset, bodyBaseY - 1.dp.toPx()),
        end = Offset(feet.x + 1.5.dp.toPx(), bodyBaseY - 7.dp.toPx()),
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Puffy winter jacket
    val torsoCenter = Offset(feet.x, bodyBaseY - 11.5.dp.toPx())
    drawRoundRect(
        color = coatColor.copy(alpha = 0.95f * alpha),
        topLeft = Offset(torsoCenter.x - 5.2.dp.toPx(), torsoCenter.y - 6.dp.toPx()),
        size = Size(10.4.dp.toPx(), 11.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx())
    )

    // Playful swinging arms + mittens
    val armLen = 6.8.dp.toPx()
    val lHand = Offset(torsoCenter.x - 4.5.dp.toPx() - cos(armAngle) * armLen, torsoCenter.y - 1.dp.toPx() + sin(armAngle) * armLen)
    val rHand = Offset(torsoCenter.x + 4.5.dp.toPx() + cos(armAngle) * armLen, torsoCenter.y - 1.dp.toPx() - sin(armAngle) * armLen)
    drawLine(coatColor.copy(alpha = 0.92f * alpha), Offset(torsoCenter.x - 4.dp.toPx(), torsoCenter.y - 2.dp.toPx()), lHand, 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawLine(coatColor.copy(alpha = 0.92f * alpha), Offset(torsoCenter.x + 4.dp.toPx(), torsoCenter.y - 2.dp.toPx()), rHand, 2.4.dp.toPx(), cap = StrokeCap.Round)
    drawCircle(scarfColor.copy(alpha = alpha), radius = 1.8.dp.toPx(), center = lHand)
    drawCircle(scarfColor.copy(alpha = alpha), radius = 1.8.dp.toPx(), center = rHand)

    // Cozy scarf
    drawRoundRect(
        color = scarfColor.copy(alpha = 0.95f * alpha),
        topLeft = Offset(torsoCenter.x - 4.5.dp.toPx(), torsoCenter.y - 6.8.dp.toPx()),
        size = Size(9.dp.toPx(), 2.6.dp.toPx()),
        cornerRadius = CornerRadius(1.3.dp.toPx())
    )

    // Head + Beanie + Pom-pom
    val headCenter = Offset(feet.x, torsoCenter.y - 9.8.dp.toPx())
    drawCircle(
        color = Color(0xFFFFD8BE).copy(alpha = 0.96f * alpha),
        radius = 4.5.dp.toPx(),
        center = headCenter
    )
    // Rosy cheeks
    drawCircle(Color(0xFFFF8AA1).copy(alpha = 0.55f * alpha), radius = 1.1.dp.toPx(), center = Offset(headCenter.x - 2.dp.toPx(), headCenter.y + 0.8.dp.toPx()))
    drawCircle(Color(0xFFFF8AA1).copy(alpha = 0.55f * alpha), radius = 1.1.dp.toPx(), center = Offset(headCenter.x + 2.dp.toPx(), headCenter.y + 0.8.dp.toPx()))

    // Beanie hat
    drawArc(
        color = beanieColor.copy(alpha = 0.96f * alpha),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - 4.8.dp.toPx(), headCenter.y - 5.2.dp.toPx()),
        size = Size(9.6.dp.toPx(), 6.8.dp.toPx())
    )
    drawCircle(
        color = ChristmasSnow.copy(alpha = 0.96f * alpha),
        radius = 1.7.dp.toPx(),
        center = Offset(headCenter.x, headCenter.y - 5.5.dp.toPx())
    )
}
