package x9.phantom.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import x9.phantom.data.repository.AnimationIntensity
import x9.phantom.ui.theme.ElectricPurple
import x9.phantom.ui.theme.HyperBlue
import x9.phantom.ui.theme.NeonCyan
import x9.phantom.ui.theme.SpaceGroteskFontFamily
import x9.phantom.ui.theme.X9Theme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class CalcButtonKind {
    NUMBER,
    OPERATOR,
    CLEAR,
    DELETE,
    PERCENT,
    SIGN,
    EQUALS
}

private data class BurstParticle(
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val colorSlot: Int
)

@Composable
fun FuturisticCalcButton(
    label: String,
    kind: CalcButtonKind,
    testTag: String,
    contentDescription: String,
    animationIntensity: AnimationIntensity,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    isActiveOperator: Boolean = false,
    onClick: () -> Unit
) {
    val colors = X9Theme.colors
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    // Independent animation state per button
    val scale = remember { Animatable(1f) }
    val glowAlpha = remember { Animatable(0f) }
    val borderFlash = remember { Animatable(0f) }
    val rippleProgress = remember { Animatable(1f) }
    val colorMix = remember { Animatable(0f) }
    val sweepRotation = remember { Animatable(0f) }
    val deleteSlideX = remember { Animatable(0f) }
    val acSweepProgress = remember { Animatable(0f) }
    val percentRingProgress = remember { Animatable(1f) }
    val signFlipDeg = remember { Animatable(0f) }
    val particleProgress = remember { Animatable(1f) }
    val equalsShockwave = remember { Animatable(1f) }

    var lastTapOffset by remember { mutableStateOf<Offset?>(null) }

    val cornerShape = RoundedCornerShape(
        when (kind) {
            CalcButtonKind.EQUALS -> 26.dp
            CalcButtonKind.CLEAR, CalcButtonKind.DELETE, CalcButtonKind.PERCENT, CalcButtonKind.SIGN -> 22.dp
            else -> 24.dp
        }
    )

    val burstParticles = remember(kind, label) {
        val count = when (kind) {
            CalcButtonKind.EQUALS -> 16
            CalcButtonKind.CLEAR, CalcButtonKind.OPERATOR, CalcButtonKind.PERCENT -> 10
            CalcButtonKind.DELETE -> 8
            else -> 6
        }
        List(count) { idx ->
            val angle = (idx.toFloat() / count) * (2f * PI).toFloat() + (idx % 2) * 0.14f
            BurstParticle(
                angleRad = angle,
                distanceFactor = 0.52f + (idx % 3) * 0.16f,
                radiusDp = if (kind == CalcButtonKind.EQUALS) 2.8f + (idx % 2) * 1.4f else 1.9f + (idx % 2) * 0.9f,
                colorSlot = idx % 3
            )
        }
    }

    val accentColor = when (kind) {
        CalcButtonKind.CLEAR -> colors.accentDanger
        CalcButtonKind.DELETE -> colors.accentWarning
        CalcButtonKind.OPERATOR -> colors.accentPurple
        CalcButtonKind.PERCENT -> colors.accentCyan
        CalcButtonKind.SIGN -> colors.accentBlue
        CalcButtonKind.EQUALS -> colors.accentCyan
        CalcButtonKind.NUMBER -> colors.accentCyan
    }

    val secondaryAccent = when (kind) {
        CalcButtonKind.CLEAR -> Color(0xFFFF8FAB)
        CalcButtonKind.DELETE -> colors.accentPurple
        CalcButtonKind.OPERATOR -> colors.accentBlue
        CalcButtonKind.PERCENT -> colors.accentPurple
        CalcButtonKind.SIGN -> colors.accentCyan
        CalcButtonKind.EQUALS -> colors.accentPurple
        CalcButtonKind.NUMBER -> colors.accentBlue
    }

    val baseFillColor = when (kind) {
        CalcButtonKind.CLEAR -> colors.accentDanger.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
        CalcButtonKind.DELETE -> colors.functionKeyBg
        CalcButtonKind.PERCENT -> colors.functionKeyBg
        CalcButtonKind.SIGN -> colors.functionKeyBg
        CalcButtonKind.OPERATOR -> if (isActiveOperator) {
            colors.accentPurple.copy(alpha = if (colors.isDark) 0.34f else 0.24f)
        } else {
            colors.operatorKeyBg
        }
        CalcButtonKind.EQUALS -> Color.Transparent
        CalcButtonKind.NUMBER -> colors.numberKeyBg
    }

    val textColor = when (kind) {
        CalcButtonKind.CLEAR -> if (colors.isDark) Color(0xFFFF6E91) else colors.accentDanger
        CalcButtonKind.DELETE -> if (colors.isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
        CalcButtonKind.PERCENT -> colors.accentCyan
        CalcButtonKind.SIGN -> if (colors.isDark) Color(0xFF93C5FD) else colors.accentBlue
        CalcButtonKind.OPERATOR -> if (colors.isDark) Color(0xFFE9D5FF) else colors.accentPurple
        CalcButtonKind.EQUALS -> Color.White
        CalcButtonKind.NUMBER -> colors.textPrimary
    }

    fun firePressDown() {
        val pressTarget = when {
            animationIntensity == AnimationIntensity.LOW -> 0.94f
            kind == CalcButtonKind.EQUALS -> 0.86f
            kind == CalcButtonKind.CLEAR -> 0.89f
            else -> 0.90f
        }
        scope.launch {
            scale.animateTo(
                pressTarget,
                animationSpec = tween(durationMillis = 65, easing = FastOutSlowInEasing)
            )
        }
        if (animationIntensity != AnimationIntensity.LOW) {
            scope.launch {
                colorMix.animateTo(1f, animationSpec = tween(durationMillis = 70))
            }
            scope.launch {
                glowAlpha.animateTo(1f, animationSpec = tween(durationMillis = 70))
            }
        }
    }

    fun fireClickBurst() {
        if (hapticsEnabled) {
            haptic.performHapticFeedback(
                if (kind == CalcButtonKind.EQUALS || kind == CalcButtonKind.CLEAR) {
                    HapticFeedbackType.LongPress
                } else {
                    HapticFeedbackType.TextHandleMove
                }
            )
        }

        // Spring bounce back (bigger bounce for Equals!)
        scope.launch {
            if (animationIntensity == AnimationIntensity.LOW) {
                scale.snapTo(0.94f)
                scale.animateTo(1f, animationSpec = tween(durationMillis = 150))
            } else {
                val targetOvershoot = if (kind == CalcButtonKind.EQUALS) 0.85f else 0.90f
                scale.snapTo(targetOvershoot)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = if (kind == CalcButtonKind.EQUALS) {
                            Spring.DampingRatioLowBouncy
                        } else {
                            Spring.DampingRatioMediumBouncy
                        },
                        stiffness = if (kind == CalcButtonKind.EQUALS) {
                            Spring.StiffnessMediumLow
                        } else {
                            Spring.StiffnessMedium
                        }
                    )
                )
            }
        }

        if (animationIntensity == AnimationIntensity.LOW) {
            scope.launch {
                colorMix.snapTo(0.85f)
                colorMix.animateTo(0f, animationSpec = tween(180))
            }
            return
        }

        // Glow + color flash + border highlight
        scope.launch {
            glowAlpha.snapTo(1f)
            glowAlpha.animateTo(
                0f,
                animationSpec = tween(
                    durationMillis = when (kind) {
                        CalcButtonKind.EQUALS -> 580
                        CalcButtonKind.CLEAR -> 520
                        else -> 360
                    },
                    easing = FastOutSlowInEasing
                )
            )
        }
        scope.launch {
            borderFlash.snapTo(1f)
            borderFlash.animateTo(0f, animationSpec = tween(durationMillis = 420))
        }
        scope.launch {
            colorMix.snapTo(1f)
            colorMix.animateTo(0f, animationSpec = tween(durationMillis = 320))
        }
        scope.launch {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                1f,
                animationSpec = tween(
                    durationMillis = if (kind == CalcButtonKind.EQUALS) 520 else 360,
                    easing = FastOutSlowInEasing
                )
            )
        }

        // Specialized per-button signature animations
        when (kind) {
            CalcButtonKind.CLEAR -> {
                scope.launch {
                    acSweepProgress.snapTo(0f)
                    acSweepProgress.animateTo(1f, animationSpec = tween(480, easing = FastOutSlowInEasing))
                }
            }

            CalcButtonKind.DELETE -> {
                scope.launch {
                    deleteSlideX.snapTo(0f)
                    deleteSlideX.animateTo(-14f, animationSpec = tween(90, easing = FastOutSlowInEasing))
                    deleteSlideX.animateTo(
                        0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }

            CalcButtonKind.OPERATOR -> {
                scope.launch {
                    sweepRotation.animateTo(
                        targetValue = sweepRotation.value + 360f,
                        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                    )
                }
            }

            CalcButtonKind.PERCENT -> {
                scope.launch {
                    percentRingProgress.snapTo(0f)
                    percentRingProgress.animateTo(1f, animationSpec = tween(460, easing = FastOutSlowInEasing))
                }
            }

            CalcButtonKind.SIGN -> {
                scope.launch {
                    signFlipDeg.animateTo(
                        targetValue = signFlipDeg.value + 180f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }

            CalcButtonKind.EQUALS -> {
                scope.launch {
                    equalsShockwave.snapTo(0f)
                    equalsShockwave.animateTo(1f, animationSpec = tween(620, easing = FastOutSlowInEasing))
                }
                scope.launch {
                    sweepRotation.animateTo(
                        targetValue = sweepRotation.value + 360f,
                        animationSpec = tween(durationMillis = 680, easing = LinearEasing)
                    )
                }
            }

            CalcButtonKind.NUMBER -> Unit
        }

        // Particle burst (enabled on High intensity for all keys, and Balanced for Equals/Clear)
        val allowParticles = (animationIntensity == AnimationIntensity.HIGH && kind != CalcButtonKind.NUMBER) ||
            (animationIntensity == AnimationIntensity.HIGH && label in listOf("0", "7", "9")) ||
            (animationIntensity == AnimationIntensity.BALANCED && (kind == CalcButtonKind.EQUALS || kind == CalcButtonKind.CLEAR))
        if (allowParticles) {
            scope.launch {
                particleProgress.snapTo(0f)
                particleProgress.animateTo(
                    1f,
                    animationSpec = tween(
                        durationMillis = if (kind == CalcButtonKind.EQUALS) 560 else 400,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        }
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .drawBehind {
                // Soft outer neon halo glow radiating behind the key
                val g = glowAlpha.value
                if (g > 0.01f && animationIntensity != AnimationIntensity.LOW) {
                    val expand = if (kind == CalcButtonKind.EQUALS) 10.dp.toPx() * g else 6.dp.toPx() * g
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = (if (kind == CalcButtonKind.EQUALS) 0.56f else 0.42f) * g * colors.glowAlphaMultiplier),
                                secondaryAccent.copy(alpha = 0.16f * g * colors.glowAlphaMultiplier),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension * 0.85f + expand
                        ),
                        topLeft = Offset(-expand, -expand),
                        size = Size(size.width + expand * 2f, size.height + expand * 2f),
                        cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx())
                    )
                }

                // Equals dual expanding shockwave ring outside button
                val sw = equalsShockwave.value
                if (kind == CalcButtonKind.EQUALS && sw < 0.99f) {
                    val pad = 18.dp.toPx() * sw
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = (1f - sw) * 0.72f),
                                ElectricPurple.copy(alpha = (1f - sw) * 0.72f)
                            )
                        ),
                        topLeft = Offset(-pad, -pad),
                        size = Size(size.width + pad * 2f, size.height + pad * 2f),
                        cornerRadius = CornerRadius(28.dp.toPx() + pad * 0.4f, 28.dp.toPx() + pad * 0.4f),
                        style = Stroke(width = (3.dp.toPx() * (1f - sw)).coerceAtLeast(0.5f))
                    )
                }
            }
            .testTag(testTag)
            .semantics {
                this.contentDescription = contentDescription
            }
            .pointerInput(animationIntensity) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull()
                        if (change != null && change.pressed && !change.previousPressed) {
                            lastTapOffset = change.position
                            firePressDown()
                        } else if (change != null && !change.pressed && change.previousPressed) {
                            // Let clickable handle the click; reset scale smoothly if dragged off
                            scope.launch {
                                if (scale.value < 0.98f) {
                                    scale.animateTo(
                                        1f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                                if (colorMix.value > 0.01f) {
                                    colorMix.animateTo(0f, animationSpec = tween(220))
                                }
                            }
                        }
                    }
                }
            }
            .clip(cornerShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    fireClickBurst()
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Button glass / gradient surface + animations on Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val cornerPx = if (kind == CalcButtonKind.EQUALS) 26.dp.toPx() else 24.dp.toPx()
            val cr = CornerRadius(cornerPx, cornerPx)

            // 1. Base surface fill with smooth color transition on click
            if (kind == CalcButtonKind.EQUALS) {
                val eqBrush = Brush.linearGradient(
                    colors = listOf(
                        lerp(HyperBlue, NeonCyan, colorMix.value * 0.45f),
                        lerp(ElectricPurple, Color(0xFFE066FF), colorMix.value * 0.35f),
                        lerp(Color(0xFF00B4D8), NeonCyan, colorMix.value * 0.55f)
                    ),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
                drawRoundRect(brush = eqBrush, cornerRadius = cr)
                // Glossy upper specular sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        endY = h * 0.55f
                    ),
                    cornerRadius = cr
                )
            } else {
                val targetActiveFill = accentColor.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
                val fill = lerp(baseFillColor, targetActiveFill, colorMix.value)
                drawRoundRect(color = fill, cornerRadius = cr)
                // Glass top highlight sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.10f else 0.55f),
                            Color.Transparent
                        ),
                        endY = h * 0.52f
                    ),
                    cornerRadius = cr
                )
            }

            // 2. AC smooth crimson fade wave
            val acP = acSweepProgress.value
            if (kind == CalcButtonKind.CLEAR && acP > 0.01f && acP < 0.99f) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentDanger.copy(alpha = 0.65f * (1f - acP)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.maxDimension * (0.2f + acP * 0.9f)
                    ),
                    cornerRadius = cr
                )
            }

            // 3. Percentage radial pulse ring
            val pctP = percentRingProgress.value
            if (kind == CalcButtonKind.PERCENT && pctP < 0.99f) {
                val r = (size.minDimension * 0.18f) + (size.minDimension * 0.44f * pctP)
                drawCircle(
                    color = accentColor.copy(alpha = (1f - pctP) * 0.72f),
                    radius = r,
                    center = center,
                    style = Stroke(width = (3.dp.toPx() * (1f - pctP)).coerceAtLeast(0.8f))
                )
            }

            // 4. Touch-coordinate expanding ripple light pulse
            val rp = rippleProgress.value
            if (rp < 0.99f) {
                val origin = lastTapOffset ?: center
                val rippleRadius = size.maxDimension * (0.14f + 0.96f * rp)
                val rippleColor = if (kind == CalcButtonKind.EQUALS) Color.White else accentColor
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            rippleColor.copy(alpha = (1f - rp) * 0.34f),
                            rippleColor.copy(alpha = (1f - rp) * 0.12f),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = rippleRadius
                    ),
                    center = origin,
                    radius = rippleRadius
                )
            }

            // 5. Border highlight (with rotating neon sweep for Operators & Equals!)
            val bf = borderFlash.value
            val baseBorderColor = when {
                kind == CalcButtonKind.EQUALS -> Color.White.copy(alpha = 0.45f)
                kind == CalcButtonKind.CLEAR -> colors.accentDanger.copy(alpha = 0.42f)
                kind == CalcButtonKind.OPERATOR && isActiveOperator -> colors.accentCyan.copy(alpha = 0.85f)
                kind == CalcButtonKind.OPERATOR -> colors.accentPurple.copy(alpha = 0.42f)
                else -> colors.glassBorderSubtle
            }
            val borderStrokeWidth = (1.1.dp.toPx() + 1.4.dp.toPx() * bf)

            if ((kind == CalcButtonKind.OPERATOR || kind == CalcButtonKind.EQUALS) && bf > 0.04f) {
                rotate(degrees = sweepRotation.value, pivot = center) {
                    drawRoundRect(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                NeonCyan.copy(alpha = 0.95f * bf),
                                ElectricPurple.copy(alpha = 0.95f * bf),
                                HyperBlue.copy(alpha = 0.80f * bf),
                                Color.Transparent
                            ),
                            center = center
                        ),
                        cornerRadius = cr,
                        style = Stroke(width = borderStrokeWidth)
                    )
                }
            } else {
                val activeBorder = lerp(baseBorderColor, accentColor.copy(alpha = 0.92f), bf)
                drawRoundRect(
                    color = activeBorder,
                    cornerRadius = cr,
                    style = Stroke(width = borderStrokeWidth)
                )
            }

            // 6. Subtle neon micro-particle burst
            val pp = particleProgress.value
            if (pp < 0.99f) {
                val burstAlpha = (1f - pp)
                for (particle in burstParticles) {
                    val dist = size.minDimension * particle.distanceFactor * (0.18f + pp * 0.72f)
                    val px = center.x + cos(particle.angleRad) * dist
                    val py = center.y + sin(particle.angleRad) * dist
                    val pColor = when (particle.colorSlot) {
                        0 -> if (kind == CalcButtonKind.EQUALS) Color.White else accentColor
                        1 -> secondaryAccent
                        else -> colors.accentCyan
                    }
                    drawCircle(
                        color = pColor.copy(alpha = burstAlpha * 0.9f),
                        radius = particle.radiusDp.dp.toPx() * (1f - pp * 0.4f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Foreground label / icon with unique motion transforms
        when (kind) {
            CalcButtonKind.DELETE -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier
                        .size(24.dp)
                        .offset { IntOffset(deleteSlideX.value.dp.roundToPx(), 0) }
                )
            }

            CalcButtonKind.SIGN -> {
                Text(
                    text = label,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 23.sp,
                    color = textColor,
                    modifier = Modifier.graphicsLayer {
                        rotationY = signFlipDeg.value
                    }
                )
            }

            else -> {
                Text(
                    text = label,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = when (kind) {
                        CalcButtonKind.EQUALS, CalcButtonKind.OPERATOR -> FontWeight.Bold
                        CalcButtonKind.CLEAR -> FontWeight.SemiBold
                        else -> FontWeight.Medium
                    },
                    fontSize = when (kind) {
                        CalcButtonKind.EQUALS -> 34.sp
                        CalcButtonKind.OPERATOR -> 30.sp
                        CalcButtonKind.CLEAR -> 20.sp
                        CalcButtonKind.PERCENT -> 24.sp
                        else -> 26.sp
                    },
                    color = textColor
                )
            }
        }
    }
}
