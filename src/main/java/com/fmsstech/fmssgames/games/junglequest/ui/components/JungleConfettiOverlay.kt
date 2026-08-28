package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.theme.GameCanvasPalette
import kotlin.math.sin
import kotlin.random.Random

private const val PARTICLE_COUNT = 70
private const val FALL_DURATION_MILLIS = 4200

private enum class ConfettiShape { RECT, CIRCLE }

private class ConfettiParticle(
    val xFraction: Float,
    val phase: Float,
    val driftAmplitudeDp: Float,
    val driftFrequency: Float,
    val rotationSpeed: Float,
    val sizeDp: Float,
    val color: Color,
    val shape: ConfettiShape
)

private fun randomParticle(random: Random): ConfettiParticle = ConfettiParticle(
    xFraction = random.nextFloat(),
    phase = random.nextFloat(),
    driftAmplitudeDp = 14f + random.nextFloat() * 18f,
    driftFrequency = 0.6f + random.nextFloat() * 1.2f,
    rotationSpeed = (if (random.nextBoolean()) 1f else -1f) * (1f + random.nextFloat() * 2f),
    sizeDp = 6f + random.nextFloat() * 6f,
    color = GameCanvasPalette[random.nextInt(GameCanvasPalette.size)],
    shape = if (random.nextBoolean()) ConfettiShape.RECT else ConfettiShape.CIRCLE
)

/**
 * Endless, seamless confetti rain for the finale screen — skipped entirely
 * under [reducedMotion] (the celebration is still conveyed by the mascot's
 * dance pose and result text, just without motion).
 */
@Composable
fun JungleConfettiOverlay(reducedMotion: Boolean, modifier: Modifier = Modifier) {
    if (reducedMotion) return

    val particles = remember { List(PARTICLE_COUNT) { index -> randomParticle(Random(index * 97 + 13)) } }
    val transition = rememberInfiniteTransition(label = "jungleConfetti")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(FALL_DURATION_MILLIS, easing = LinearEasing)),
        label = "jungleConfettiTime"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val marginPx = 24.dp.toPx()
        particles.forEach { particle ->
            val local = (time + particle.phase) % 1f
            val y = local * (size.height + marginPx * 2f) - marginPx
            val drift = sin((local + particle.phase) * 2f * Math.PI.toFloat() * particle.driftFrequency) *
                particle.driftAmplitudeDp.dp.toPx()
            val x = particle.xFraction * size.width + drift
            val particleSizePx = particle.sizeDp.dp.toPx()
            val rotationDegrees = local * 360f * particle.rotationSpeed

            rotate(degrees = rotationDegrees, pivot = Offset(x, y)) {
                when (particle.shape) {
                    ConfettiShape.RECT -> drawRect(
                        color = particle.color,
                        topLeft = Offset(x - particleSizePx / 2f, y - particleSizePx * 0.3f),
                        size = Size(particleSizePx, particleSizePx * 0.6f)
                    )
                    ConfettiShape.CIRCLE -> drawCircle(
                        color = particle.color,
                        radius = particleSizePx / 2f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
