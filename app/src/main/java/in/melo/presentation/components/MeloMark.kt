/*
 * Copyright (C) 2026 Melo Project
 *
 * Licensed under the GNU General Public License, version 3 or later.
 * You may obtain a copy of the License at
 *
 *      https://www.gnu.org/licenses/gpl-3.0.html
 */
package `in`.melo.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import `in`.melo.data.AppIcon
import `in`.melo.presentation.utils.LocalReducedMotion
import `in`.melo.ui.theme.LocalMeloDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MarkAspect = 1.06f

/**
 * KASSET's K-Cassette-Play emblem, tinted from the active [AppIcon]. Doubles as the
 * pull-to-refresh indicator: the two 6-tooth cassette reels spin with pull progress and keep
 * rotating smoothly while refreshing, the central Play triangle glows in the icon's accent,
 * and a diagonal sheen sweeps across the metallic K frame.
 *
 * All geometry paths and base gradients are precomputed via [drawWithCache] so animation
 * frames allocate zero [Path] objects.
 */
@Composable
fun MeloMark(
    refreshing: Boolean,
    pullFraction: () -> Float,
    animate: Boolean,
    height: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val context = LocalContext.current
    val icon by remember(context) { AppIcon.live(context) }.collectAsState()
    val dark = LocalMeloDarkTheme.current
    val (playTop, playBottom) = (icon ?: AppIcon.Default).let { if (dark) it.markDark else it.markLight }
    val reduced = LocalReducedMotion.current || !animate

    val clock = remember { mutableFloatStateOf(0f) }
    var spinning by remember { mutableStateOf(false) }
    val releasedAngle = remember { mutableFloatStateOf(0f) }
    val settle = remember { Animatable(1f) }
    val gleam = remember { Animatable(-1f) }

    LaunchedEffect(refreshing, reduced) {
        if (reduced) {
            spinning = false
            settle.snapTo(1f)
        } else if (refreshing) {
            settle.snapTo(1f)
            spinning = true
            val start = withFrameNanos { it }
            while (true) {
                clock.floatValue = (withFrameNanos { it } - start) / 1_000_000_000f
            }
        } else if (spinning) {
            releasedAngle.floatValue = (clock.floatValue * 220f) % 360f
            spinning = false
            settle.snapTo(0f)
            launch {
                gleam.snapTo(0f)
                gleam.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
                gleam.snapTo(-1f)
            }
            settle.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 220f))
        }
    }

    // One metallic sheen sweep when the emblem comes into view.
    LaunchedEffect(reduced) {
        if (reduced) return@LaunchedEffect
        delay(260)
        gleam.snapTo(0f)
        gleam.animateTo(1f, tween(1050, easing = FastOutSlowInEasing))
        gleam.snapTo(-1f)
    }

    val semantics = if (contentDescription != null) {
        Modifier.clearAndSetSemantics { this.contentDescription = contentDescription; heading() }
    } else {
        Modifier.clearAndSetSemantics {}
    }

    Box(
        modifier
            .height(height)
            .aspectRatio(MarkAspect)
            .then(semantics)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val s = minOf(w, h) / 100f
                val ox = (w - 100f * s) / 2f
                val oy = (h - 100f * s) / 2f

                val framePath = buildKFramePath(ox, oy, s)
                val playPath = buildPlayPath(ox, oy, s)
                val leftCenter = Offset(ox + 26.5f * s, oy + 50f * s)
                val rightCenter = Offset(ox + 81.5f * s, oy + 50f * s)
                val leftReelPath = buildReelPath(11.8f * s, 7.8f * s, 2.5f * s, 2.7f * s)
                val rightReelPath = buildReelPath(11.2f * s, 7.3f * s, 2.35f * s, 2.5f * s)
                val playCenter = Offset(ox + 50f * s, oy + 50f * s)
                val glowRadius = 30f * s

                val frameBrush = if (dark) {
                    Brush.linearGradient(
                        listOf(Color(0xFFFFFFFF), Color(0xFFC5CBD4)),
                        start = Offset(ox, oy),
                        end = Offset(ox + 100f * s, oy + 100f * s),
                    )
                } else {
                    Brush.linearGradient(
                        listOf(Color(0xFF2B2F36), Color(0xFF0E1014)),
                        start = Offset(ox, oy),
                        end = Offset(ox + 100f * s, oy + 100f * s),
                    )
                }

                val playBrush = Brush.linearGradient(
                    listOf(playTop, playBottom),
                    start = Offset(ox + 40f * s, oy + 34f * s),
                    end = Offset(ox + 64f * s, oy + 66f * s),
                )

                val glowBrush = Brush.radialGradient(
                    colors = listOf(playTop, Color.Transparent),
                    center = playCenter,
                    radius = glowRadius,
                )

                onDrawBehind {
                    val pull = if (reduced || spinning) 0f else pullFraction().coerceIn(0f, 1f)
                    val reelAngle = when {
                        reduced -> 0f
                        spinning -> (clock.floatValue * 220f) % 360f
                        settle.isRunning -> lerp(releasedAngle.floatValue, 360f, settle.value)
                        else -> pull * 360f
                    }
                    val sweep = when {
                        gleam.value >= 0f -> gleam.value
                        spinning -> (clock.floatValue / 1.4f) % 1f
                        pull > 0f -> pull
                        else -> -1f
                    }
                    val alpha = if (reduced && refreshing) 0.65f else 1f
                    val glowAlpha = (when {
                        reduced -> 0.22f
                        spinning -> 0.34f + 0.14f * sin(clock.floatValue * 2f * PI.toFloat() / 1.1f)
                        pull > 0f -> 0.20f + 0.28f * pull
                        else -> 0.22f
                    }) * alpha

                    val shineBrush = if (sweep in 0f..1f) {
                        val sx = lerp(-0.35f, 1.35f, sweep) * w
                        Brush.linearGradient(
                            0f to Color.Transparent,
                            0.5f to Color.White.copy(alpha = (if (dark) 0.58f else 0.36f) * alpha),
                            1f to Color.Transparent,
                            start = Offset(sx - w * 0.22f, oy + 100f * s),
                            end = Offset(sx + w * 0.22f, oy),
                        )
                    } else {
                        null
                    }

                    // Soft radial neon glow behind the Play triangle
                    drawCircle(
                        brush = glowBrush,
                        radius = glowRadius,
                        center = playCenter,
                        alpha = glowAlpha,
                    )

                    // Metallic K frame
                    drawPath(framePath, frameBrush, alpha = alpha)
                    if (shineBrush != null) drawPath(framePath, shineBrush)

                    // Left & right spinning 6-tooth cassette reels (precomputed local geometry)
                    withTransform({
                        translate(leftCenter.x, leftCenter.y)
                        rotate(degrees = reelAngle, pivot = Offset.Zero)
                    }) {
                        drawPath(leftReelPath, frameBrush, alpha = alpha)
                    }
                    withTransform({
                        translate(rightCenter.x, rightCenter.y)
                        rotate(degrees = reelAngle, pivot = Offset.Zero)
                    }) {
                        drawPath(rightReelPath, frameBrush, alpha = alpha)
                    }

                    // Central Play triangle
                    drawPath(playPath, playBrush, alpha = alpha)
                    if (shineBrush != null) drawPath(playPath, shineBrush)
                }
            },
    )
}

/** Builds a cassette reel (ring + 6 teeth) centered at the origin so it can rotate with zero allocations. */
private fun buildReelPath(
    outerR: Float,
    innerR: Float,
    toothLen: Float,
    toothW: Float,
): Path {
    val ring = Path().apply {
        fillType = PathFillType.EvenOdd
        addOval(Rect(-outerR, -outerR, outerR, outerR))
        addOval(Rect(-innerR, -innerR, innerR, innerR))
    }
    val teeth = Path().apply {
        val halfW = toothW / 2f
        val rOut = innerR + 0.45f
        val rIn = innerR - toothLen
        for (i in 0 until 6) {
            val rad = (i * 60.0 + 30.0) * (PI / 180.0)
            val ca = cos(rad).toFloat()
            val sa = sin(rad).toFloat()
            val px = -sa
            val py = ca
            moveTo(rOut * ca - halfW * px, rOut * sa - halfW * py)
            lineTo(rIn * ca - halfW * 0.88f * px, rIn * sa - halfW * 0.88f * py)
            lineTo(rIn * ca + halfW * 0.88f * px, rIn * sa + halfW * 0.88f * py)
            lineTo(rOut * ca + halfW * px, rOut * sa + halfW * py)
            close()
        }
    }
    return Path().apply {
        fillType = PathFillType.EvenOdd
        addPath(ring)
        // Teeth are drawn as solid separate subpaths; keep ring even-odd with union via non-zero helper
    }.let {
        // Combine into a single cached path using separate Path.op(Union) for clean even-odd tooth fill
        Path().apply {
            op(ring, teeth, androidx.compose.ui.graphics.PathOperation.Union)
        }
    }
}

private fun buildKFramePath(ox: Float, oy: Float, s: Float): Path {
    fun px(x: Float) = ox + x * s
    fun py(y: Float) = oy + y * s
    val arcRect = Rect(px(8f), py(31f), px(46f), py(69f))
    return Path().apply {
        // Left C-bracket pillar cradling the left reel with bottom diagonal notch
        moveTo(px(4f), py(18f))
        quadraticTo(px(4f), py(8f), px(14f), py(8f))
        lineTo(px(39f), py(8f))
        lineTo(px(39f), py(31f))
        lineTo(px(27f), py(31f))
        arcTo(rect = arcRect, startAngleDegrees = -90f, sweepAngleDegrees = -180f, forceMoveTo = false)
        lineTo(px(39f), py(69f))
        lineTo(px(39f), py(77f))
        lineTo(px(25f), py(77f))
        lineTo(px(17f), py(92f))
        lineTo(px(14f), py(92f))
        quadraticTo(px(4f), py(92f), px(4f), py(82f))
        close()

        // Lower trapezoid foot next to notch
        moveTo(px(27f), py(81f))
        lineTo(px(39f), py(81f))
        lineTo(px(39f), py(92f))
        lineTo(px(21f), py(92f))
        close()

        // Upper thin accent blade
        moveTo(px(41f), py(35f))
        lineTo(px(69f), py(8f))
        lineTo(px(75f), py(8f))
        lineTo(px(47f), py(35f))
        close()

        // Upper main K arm
        moveTo(px(49f), py(38f))
        lineTo(px(79f), py(8f))
        lineTo(px(96f), py(8f))
        lineTo(px(63f), py(40f))
        close()

        // Lower thin accent blade
        moveTo(px(41f), py(65f))
        lineTo(px(69f), py(92f))
        lineTo(px(75f), py(92f))
        lineTo(px(47f), py(65f))
        close()

        // Lower main K arm
        moveTo(px(49f), py(62f))
        lineTo(px(79f), py(92f))
        lineTo(px(96f), py(92f))
        lineTo(px(63f), py(60f))
        close()
    }
}

private fun buildPlayPath(ox: Float, oy: Float, s: Float): Path {
    fun px(x: Float) = ox + x * s
    fun py(y: Float) = oy + y * s
    return Path().apply {
        moveTo(px(41f), py(38.5f))
        quadraticTo(px(41f), py(34.5f), px(44.5f), py(36.6f))
        lineTo(px(61f), py(47.4f))
        quadraticTo(px(64f), py(50f), px(61f), py(52.6f))
        lineTo(px(44.5f), py(63.4f))
        quadraticTo(px(41f), py(65.5f), px(41f), py(61.5f))
        close()
    }
}
