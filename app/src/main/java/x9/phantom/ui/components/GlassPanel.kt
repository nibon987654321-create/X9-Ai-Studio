package x9.phantom.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import x9.phantom.ui.theme.X9Theme

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    fillColor: Color = X9Theme.colors.glassFill,
    accentGlow: Color = X9Theme.colors.accentCyan,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = X9Theme.colors
    val topHighlight = if (colors.isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }
    val bottomTint = if (colors.isDark) {
        accentGlow.copy(alpha = 0.04f)
    } else {
        accentGlow.copy(alpha = 0.06f)
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            if (colors.isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.9f),
            accentGlow.copy(alpha = if (colors.isDark) 0.34f else 0.28f),
            colors.accentPurple.copy(alpha = if (colors.isDark) 0.20f else 0.16f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillColor)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topHighlight, Color.Transparent, bottomTint)
                )
            )
            .border(width = borderWidth, brush = borderBrush, shape = shape),
        content = content
    )
}
