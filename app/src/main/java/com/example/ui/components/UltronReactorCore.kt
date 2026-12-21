package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.UltronRedBright
import com.example.ui.theme.UltronRedGlow
import com.example.ui.theme.UltronRedPrimary
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated Ultron Arc Reactor Core:
 * Features counter-rotating mechanical notched rings, HUD angle ticks,
 * pulsating energy core with radial bloom, floating spark particles, and audio reactive waves.
 */
@Composable
fun UltronReactorCore(
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    isSpeaking: Boolean = false,
    isListening: Boolean = false,
    onClick: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "UltronReactorAnimation")

    // Outer ring clockwise rotation
    val outerRotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OuterRingRotation"
    )

    // Inner ring counter-clockwise rotation
    val innerRotation = infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "InnerRingRotation"
    )

    // Core energy breathing pulse
    val corePulse = infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking || isListening) 550 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "CorePulse"
    )

    // Fast particle flux
    val particlePhase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ParticlePhase"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension / 2f * 0.90f

            // 1. Draw outer glowing ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        UltronRedGlow.copy(alpha = if (isListening) 0.65f else 0.35f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.25f
                ),
                radius = baseRadius * 1.25f,
                center = center
            )

            // 2. Outer Rotating Segmented Track
            rotate(degrees = outerRotation.value, pivot = center) {
                drawOuterNotchedRing(center, baseRadius)
            }

            // 3. Middle Counter-Rotating Gear Ring
            rotate(degrees = innerRotation.value, pivot = center) {
                drawMiddleGearRing(center, baseRadius * 0.76f)
            }

            // 4. Floating Holographic Cybernetic Particles
            drawFloatingEnergyParticles(center, baseRadius * 0.45f, baseRadius * 0.85f, particlePhase.value)

            // 5. Reactive Frequency Wave Bars (when speaking or listening)
            if (isSpeaking || isListening) {
                drawAudioFrequencyBars(center, baseRadius * 0.86f, corePulse.value)
            }

            // 6. Central Pulsating Energy Core
            drawCentralReactorCore(center, baseRadius * 0.42f * corePulse.value, isListening)

            // 7. Core HUD Reticle Crosshairs
            drawReticleMarks(center, baseRadius * 0.22f)
        }
    }
}

private fun DrawScope.drawOuterNotchedRing(center: Offset, radius: Float) {
    // Thin base boundary
    drawCircle(
        color = UltronRedPrimary.copy(alpha = 0.40f),
        radius = radius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )

    // Segmented neon arcs
    val segmentCount = 6
    val arcSpan = 40f
    for (i in 0 until segmentCount) {
        val startAngle = i * (360f / segmentCount)
        drawArc(
            color = UltronRedBright,
            startAngle = startAngle,
            sweepAngle = arcSpan,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    // Outer tick marks
    val tickCount = 24
    for (i in 0 until tickCount) {
        val angle = Math.toRadians((i * (360.0 / tickCount)))
        val innerR = radius - (if (i % 6 == 0) 14.dp.toPx() else 7.dp.toPx())
        val outerR = radius
        val p1 = Offset(center.x + (cos(angle) * innerR).toFloat(), center.y + (sin(angle) * innerR).toFloat())
        val p2 = Offset(center.x + (cos(angle) * outerR).toFloat(), center.y + (sin(angle) * outerR).toFloat())
        drawLine(
            color = if (i % 6 == 0) UltronRedBright else UltronRedPrimary.copy(alpha = 0.5f),
            start = p1,
            end = p2,
            strokeWidth = if (i % 6 == 0) 2.5.dp.toPx() else 1.5.dp.toPx()
        )
    }
}

private fun DrawScope.drawMiddleGearRing(center: Offset, radius: Float) {
    drawCircle(
        color = Color(0xFF1E1E2C),
        radius = radius,
        center = center,
        style = Stroke(width = 7.dp.toPx())
    )

    // Glowing red slots
    val slots = 12
    for (i in 0 until slots) {
        val startAngle = i * (360f / slots)
        drawArc(
            color = UltronRedPrimary.copy(alpha = 0.85f),
            startAngle = startAngle,
            sweepAngle = 14f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawFloatingEnergyParticles(center: Offset, innerRadius: Float, outerRadius: Float, phase: Float) {
    val particleCount = 14
    for (i in 0 until particleCount) {
        val baseAngle = (i * (360f / particleCount))
        val currentAngle = Math.toRadians((baseAngle + (phase * 60f)).toDouble())
        val dist = innerRadius + ((outerRadius - innerRadius) * ((phase + (i.toFloat() / particleCount)) % 1f))
        val px = center.x + (cos(currentAngle) * dist).toFloat()
        val py = center.y + (sin(currentAngle) * dist).toFloat()
        val alpha = (1f - ((dist - innerRadius) / (outerRadius - innerRadius))).coerceIn(0.2f, 1f)

        drawCircle(
            color = UltronRedBright.copy(alpha = alpha),
            radius = (1.5f + (i % 3) * 1f).dp.toPx(),
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawAudioFrequencyBars(center: Offset, radius: Float, pulse: Float) {
    val barCount = 32
    for (i in 0 until barCount) {
        val angle = Math.toRadians((i * (360.0 / barCount)))
        val barHeight = ((sin((i * 1.5f + pulse * 4f).toDouble()) + 1.2) * 8.dp.toPx()).toFloat()
        val startR = radius
        val endR = radius + barHeight

        val p1 = Offset(center.x + (cos(angle) * startR).toFloat(), center.y + (sin(angle) * startR).toFloat())
        val p2 = Offset(center.x + (cos(angle) * endR).toFloat(), center.y + (sin(angle) * endR).toFloat())

        drawLine(
            color = UltronRedBright.copy(alpha = 0.8f),
            start = p1,
            end = p2,
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCentralReactorCore(center: Offset, radius: Float, isIntense: Boolean) {
    // Multi-layer glowing core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF8A80),
                UltronRedBright,
                UltronRedPrimary,
                Color(0xFF8B0000),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.35f
        ),
        radius = radius * 1.35f,
        center = center
    )

    // Solid inner core eye
    drawCircle(
        color = if (isIntense) Color(0xFFFFD5D9) else Color(0xFFFF5252),
        radius = radius * 0.48f,
        center = center
    )

    // Inner mechanical iris
    drawCircle(
        color = Color(0xFF0F0E17),
        radius = radius * 0.24f,
        center = center
    )
    drawCircle(
        color = Color(0xFFFFFFFF),
        radius = radius * 0.10f,
        center = center
    )
}

private fun DrawScope.drawReticleMarks(center: Offset, markRadius: Float) {
    // 4 crosshair lines
    val length = 6.dp.toPx()
    drawLine(UltronRedBright.copy(alpha = 0.7f), Offset(center.x - markRadius, center.y), Offset(center.x - markRadius + length, center.y), 2.dp.toPx())
    drawLine(UltronRedBright.copy(alpha = 0.7f), Offset(center.x + markRadius - length, center.y), Offset(center.x + markRadius, center.y), 2.dp.toPx())
    drawLine(UltronRedBright.copy(alpha = 0.7f), Offset(center.x, center.y - markRadius), Offset(center.x, center.y - markRadius + length), 2.dp.toPx())
    drawLine(UltronRedBright.copy(alpha = 0.7f), Offset(center.x, center.y + markRadius - length), Offset(center.x, center.y + markRadius), 2.dp.toPx())
}
