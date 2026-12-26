package x9.phantom.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class X9ExtendedColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val glassFill: Color,
    val glassFillElevated: Color,
    val glassBorder: Color,
    val glassBorderSubtle: Color,
    val numberKeyBg: Color,
    val functionKeyBg: Color,
    val operatorKeyBg: Color,
    val accentCyan: Color,
    val accentPurple: Color,
    val accentBlue: Color,
    val accentDanger: Color,
    val accentWarning: Color,
    val accentSuccess: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val glowAlphaMultiplier: Float
)

val DarkX9Colors = X9ExtendedColors(
    isDark = true,
    bgTop = VoidBlack,
    bgBottom = NebulaDark,
    orbPrimary = ElectricPurple.copy(alpha = 0.28f),
    orbSecondary = HyperBlue.copy(alpha = 0.25f),
    orbTertiary = NeonCyan.copy(alpha = 0.18f),
    glassFill = GlassDarkFill,
    glassFillElevated = GlassDarkFillElevated,
    glassBorder = GlassDarkBorder,
    glassBorderSubtle = GlassDarkBorderSubtle,
    numberKeyBg = NumberKeyDark,
    functionKeyBg = FunctionKeyDark,
    operatorKeyBg = OperatorKeyDark,
    accentCyan = NeonCyan,
    accentPurple = ElectricPurple,
    accentBlue = HyperBlue,
    accentDanger = CrimsonGlow,
    accentWarning = AmberPulse,
    accentSuccess = EmeraldMatrix,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textTertiary = TextTertiaryDark,
    glowAlphaMultiplier = 1.0f
)

val LightX9Colors = X9ExtendedColors(
    isDark = false,
    bgTop = PrismWhite,
    bgBottom = PrismBgEnd,
    orbPrimary = PrismOrbPurple.copy(alpha = 0.55f),
    orbSecondary = PrismOrbBlue.copy(alpha = 0.55f),
    orbTertiary = PrismOrbCyan.copy(alpha = 0.50f),
    glassFill = GlassLightFill,
    glassFillElevated = GlassLightFillElevated,
    glassBorder = GlassLightBorder,
    glassBorderSubtle = GlassLightBorderSubtle,
    numberKeyBg = NumberKeyLight,
    functionKeyBg = FunctionKeyLight,
    operatorKeyBg = OperatorKeyLight,
    accentCyan = LightCyanAccent,
    accentPurple = LightPurpleAccent,
    accentBlue = LightBlueAccent,
    accentDanger = LightCrimsonAccent,
    accentWarning = Color(0xFFD97706),
    accentSuccess = Color(0xFF059669),
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textTertiary = TextTertiaryLight,
    glowAlphaMultiplier = 0.55f
)

val LocalX9Colors = staticCompositionLocalOf { DarkX9Colors }

private val X9Shapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun X9CalculatorTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val target = if (darkTheme) DarkX9Colors else LightX9Colors
    val animSpec = tween<Color>(durationMillis = 360)

    val animatedX9 = X9ExtendedColors(
        isDark = darkTheme,
        bgTop = animateColorAsState(target.bgTop, animSpec, label = "bgTop").value,
        bgBottom = animateColorAsState(target.bgBottom, animSpec, label = "bgBottom").value,
        orbPrimary = animateColorAsState(target.orbPrimary, animSpec, label = "orbPrimary").value,
        orbSecondary = animateColorAsState(target.orbSecondary, animSpec, label = "orbSecondary").value,
        orbTertiary = animateColorAsState(target.orbTertiary, animSpec, label = "orbTertiary").value,
        glassFill = animateColorAsState(target.glassFill, animSpec, label = "glassFill").value,
        glassFillElevated = animateColorAsState(target.glassFillElevated, animSpec, label = "glassFillElevated").value,
        glassBorder = animateColorAsState(target.glassBorder, animSpec, label = "glassBorder").value,
        glassBorderSubtle = animateColorAsState(target.glassBorderSubtle, animSpec, label = "glassBorderSubtle").value,
        numberKeyBg = animateColorAsState(target.numberKeyBg, animSpec, label = "numberKeyBg").value,
        functionKeyBg = animateColorAsState(target.functionKeyBg, animSpec, label = "functionKeyBg").value,
        operatorKeyBg = animateColorAsState(target.operatorKeyBg, animSpec, label = "operatorKeyBg").value,
        accentCyan = animateColorAsState(target.accentCyan, animSpec, label = "accentCyan").value,
        accentPurple = animateColorAsState(target.accentPurple, animSpec, label = "accentPurple").value,
        accentBlue = animateColorAsState(target.accentBlue, animSpec, label = "accentBlue").value,
        accentDanger = animateColorAsState(target.accentDanger, animSpec, label = "accentDanger").value,
        accentWarning = animateColorAsState(target.accentWarning, animSpec, label = "accentWarning").value,
        accentSuccess = animateColorAsState(target.accentSuccess, animSpec, label = "accentSuccess").value,
        textPrimary = animateColorAsState(target.textPrimary, animSpec, label = "textPrimary").value,
        textSecondary = animateColorAsState(target.textSecondary, animSpec, label = "textSecondary").value,
        textTertiary = animateColorAsState(target.textTertiary, animSpec, label = "textTertiary").value,
        glowAlphaMultiplier = target.glowAlphaMultiplier
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = animatedX9.accentCyan,
            onPrimary = VoidBlack,
            secondary = animatedX9.accentPurple,
            onSecondary = TextPrimaryDark,
            tertiary = animatedX9.accentBlue,
            background = animatedX9.bgTop,
            onBackground = animatedX9.textPrimary,
            surface = animatedX9.glassFill,
            onSurface = animatedX9.textPrimary,
            surfaceVariant = animatedX9.glassFillElevated,
            onSurfaceVariant = animatedX9.textSecondary,
            error = animatedX9.accentDanger,
            outline = animatedX9.glassBorder
        )
    } else {
        lightColorScheme(
            primary = animatedX9.accentBlue,
            onPrimary = Color.White,
            secondary = animatedX9.accentPurple,
            onSecondary = Color.White,
            tertiary = animatedX9.accentCyan,
            background = animatedX9.bgTop,
            onBackground = animatedX9.textPrimary,
            surface = animatedX9.glassFill,
            onSurface = animatedX9.textPrimary,
            surfaceVariant = animatedX9.glassFillElevated,
            onSurfaceVariant = animatedX9.textSecondary,
            error = animatedX9.accentDanger,
            outline = animatedX9.glassBorder
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalX9Colors provides animatedX9) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = X9Typography,
            shapes = X9Shapes,
            content = content
        )
    }
}

object X9Theme {
    val colors: X9ExtendedColors
        @Composable get() = LocalX9Colors.current
}
