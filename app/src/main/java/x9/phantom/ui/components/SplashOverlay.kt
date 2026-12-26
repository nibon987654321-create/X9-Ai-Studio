package x9.phantom.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import x9.phantom.R
import x9.phantom.ui.theme.ElectricPurple
import x9.phantom.ui.theme.HyperBlue
import x9.phantom.ui.theme.NeonCyan
import x9.phantom.ui.theme.OrbitronFontFamily
import x9.phantom.ui.theme.VoidBlack

@Composable
fun SplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.65f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringRotation = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            ringRotation.animateTo(
                360f,
                animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
            )
        }
        launch {
            delay(180)
            textAlpha.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            delay(120)
            progress.animateTo(1f, animationSpec = tween(1050, easing = FastOutSlowInEasing))
        }
        delay(1320)
        overlayAlpha.animateTo(0f, animationSpec = tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .background(
                Brush.verticalGradient(
                    colors = listOf(VoidBlack, Color(0xFF0A0D1E), VoidBlack)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(156.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val glowRadius = size.minDimension * 0.50f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.25f * logoAlpha.value),
                                ElectricPurple.copy(alpha = 0.14f * logoAlpha.value),
                                Color.Transparent
                            )
                        ),
                        radius = glowRadius
                    )
                    rotate(ringRotation.value) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    NeonCyan,
                                    HyperBlue,
                                    ElectricPurple,
                                    Color.Transparent
                                )
                            ),
                            startAngle = 0f,
                            sweepAngle = 290f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    rotate(-ringRotation.value * 0.7f) {
                        drawArc(
                            color = ElectricPurple.copy(alpha = 0.45f),
                            startAngle = 40f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(
                                size.width - 20.dp.toPx(),
                                size.height - 20.dp.toPx()
                            ),
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Image(
                    painter = painterResource(id = R.drawable.x9_calc_icon_1798313096207),
                    contentDescription = stringResource(R.string.cd_app_logo),
                    modifier = Modifier
                        .size(92.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                        .clip(RoundedCornerShape(24.dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(NeonCyan, Color.White, ElectricPurple)
                    )
                ),
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.developer_credit),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = NeonCyan.copy(alpha = 0.78f),
                    letterSpacing = 2.2.sp,
                    fontSize = 11.sp
                ),
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Sleek neon loading rail
            Canvas(
                modifier = Modifier
                    .size(width = 160.dp, height = 4.dp)
                    .alpha(textAlpha.value)
            ) {
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(HyperBlue, NeonCyan, ElectricPurple)
                    ),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width * progress.value, size.height / 2f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
