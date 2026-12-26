package x9.phantom.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import x9.phantom.data.repository.AnimationIntensity
import x9.phantom.ui.theme.X9Theme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val baseX: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phaseOffset: Float,
    val colorSlot: Int,
    val alpha: Float
)

@Composable
fun AnimatedAmbientBackground(
    animationIntensity: AnimationIntensity,
    particlesEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = X9Theme.colors
    val shouldAnimate = animationIntensity != AnimationIntensity.LOW

    val infiniteTransition = rememberInfiniteTransition(label = "ambientBg")
    val driftPhase by if (shouldAnimate) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (animationIntensity == AnimationIntensity.HIGH) 18_000 else 24_000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "driftPhase"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.8f) }
    }

    val particlePhase by if (shouldAnimate && particlesEnabled) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "particlePhase"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    val particles = remember {
        val rng = Random(909)
        List(26) {
            AmbientParticle(
                baseX = rng.nextFloat(),
                baseY = rng.nextFloat(),
                radiusDp = 1.4f + rng.nextFloat() * 2.4f,
                speedFactor = 0.6f + rng.nextFloat() * 1.2f,
                phaseOffset = rng.nextFloat() * (2f * PI).toFloat(),
                colorSlot = rng.nextInt(3),
                alpha = 0.16f + rng.nextFloat() * 0.34f
            )
        }
    }

    val activeParticleCount = when {
        !particlesEnabled -> 0
        animationIntensity == AnimationIntensity.HIGH -> particles.size
        animationIntensity == AnimationIntensity.BALANCED -> 12
        else -> 0
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep flowing base gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.bgTop, colors.bgBottom, colors.bgTop)
            )
        )

        // Subtle animated neon orbs (purple, blue, cyan)
        val orb1Center = Offset(
            x = w * (0.20f + 0.14f * cos(driftPhase)),
            y = h * (0.16f + 0.08f * sin(driftPhase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.orbPrimary, Color.Transparent),
                center = orb1Center,
                radius = w * 0.78f
            ),
            center = orb1Center,
            radius = w * 0.78f
        )

        val orb2Center = Offset(
            x = w * (0.84f + 0.11f * sin(driftPhase + 1.4f)),
            y = h * (0.34f + 0.12f * cos(driftPhase * 0.9f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.orbSecondary, Color.Transparent),
                center = orb2Center,
                radius = w * 0.72f
            ),
            center = orb2Center,
            radius = w * 0.72f
        )

        val orb3Center = Offset(
            x = w * (0.48f + 0.22f * cos(driftPhase + 2.6f)),
            y = h * (0.86f + 0.09f * sin(driftPhase + 0.5f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.orbTertiary, Color.Transparent),
                center = orb3Center,
                radius = w * 0.80f
            ),
            center = orb3Center,
            radius = w * 0.80f
        )

        // Ultra-subtle futuristic dot grid
        val step = 36.dp.toPx()
        val dotColor = if (colors.isDark) {
            Color.White.copy(alpha = 0.032f)
        } else {
            colors.accentBlue.copy(alpha = 0.055f)
        }
        var y = step * 0.5f
        while (y < h) {
            var x = step * 0.5f
            while (x < w) {
                drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(x, y))
                x += step
            }
            y += step
        }

        // Ambient floating particles
        val twoPi = (2f * PI).toFloat()
        for (i in 0 until activeParticleCount) {
            val p = particles[i]
            val t = particlePhase * twoPi * p.speedFactor + p.phaseOffset
            val px = ((p.baseX + 0.06f * sin(t)) % 1f + 1f) % 1f * w
            val py = ((p.baseY - particlePhase * 0.25f * p.speedFactor + 0.03f * cos(t)) % 1f + 1f) % 1f * h
            val baseColor = when (p.colorSlot) {
                0 -> colors.accentCyan
                1 -> colors.accentPurple
                else -> colors.accentBlue
            }
            val twinkle = 0.65f + 0.35f * sin(t * 2f)
            val radius = p.radiusDp.dp.toPx()
            drawCircle(
                color = baseColor.copy(alpha = p.alpha * twinkle * colors.glowAlphaMultiplier),
                radius = radius * 2.2f,
                center = Offset(px, py)
            )
            drawCircle(
                color = baseColor.copy(alpha = (p.alpha * 1.4f * twinkle).coerceAtMost(0.85f)),
                radius = radius * 0.7f,
                center = Offset(px, py)
            )
        }
    }
}
