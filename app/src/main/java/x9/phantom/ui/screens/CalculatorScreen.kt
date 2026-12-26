package x9.phantom.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import x9.phantom.R
import x9.phantom.data.repository.AppSettings
import x9.phantom.domain.CalcErrorType
import x9.phantom.domain.CalculatorEngine
import x9.phantom.ui.components.CalcButtonKind
import x9.phantom.ui.components.FuturisticCalcButton
import x9.phantom.ui.components.GlassPanel
import x9.phantom.ui.state.CalculatorUiState
import x9.phantom.ui.theme.JetBrainsMonoFontFamily
import x9.phantom.ui.theme.OrbitronFontFamily
import x9.phantom.ui.theme.SpaceGroteskFontFamily
import x9.phantom.ui.theme.X9Theme

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    settings: AppSettings,
    historyCount: Int,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onDelete: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    onCopyResult: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = X9Theme.colors
    val entranceAlpha = remember { Animatable(0f) }
    val entranceOffsetY = remember { Animatable(28f) }
    val resultScale = remember { Animatable(1f) }
    val clearFlashAlpha = remember { Animatable(0f) }

    val expressionScroll = rememberScrollState()
    val resultScroll = rememberScrollState()

    LaunchedEffect(uiState.showSplash) {
        if (!uiState.showSplash) {
            launch {
                entranceAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
            }
            launch {
                entranceOffsetY.animateTo(
                    0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
        }
    }

    LaunchedEffect(uiState.evaluationPulseKey) {
        if (uiState.evaluationPulseKey > 0) {
            resultScale.snapTo(0.92f)
            resultScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    LaunchedEffect(uiState.clearPulseKey) {
        if (uiState.clearPulseKey > 0) {
            clearFlashAlpha.snapTo(0.45f)
            clearFlashAlpha.animateTo(0f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(uiState.formattedExpression) {
        delay(20)
        expressionScroll.animateScrollTo(expressionScroll.maxValue)
    }

    LaunchedEffect(uiState.displayedResult) {
        delay(20)
        resultScroll.animateScrollTo(resultScroll.maxValue)
    }

    val errorMessage = when (uiState.errorType) {
        CalcErrorType.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
        CalcErrorType.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
        CalcErrorType.OVERFLOW -> stringResource(R.string.error_overflow)
        null -> null
    }

    val activeTrailingOp = remember(uiState.expression) {
        uiState.expression.lastOrNull()?.takeIf { CalculatorEngine.isOperator(it) }
    }

    val displayText = errorMessage ?: uiState.displayedResult
    val dynamicResultFontSize = when {
        errorMessage != null -> 28.sp
        displayText.length <= 8 -> 54.sp
        displayText.length <= 12 -> 42.sp
        displayText.length <= 16 -> 34.sp
        else -> 28.sp
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .graphicsLayer {
                alpha = entranceAlpha.value
                translationY = entranceOffsetY.value
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.x9_calc_icon_1798313096207),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OrbitronFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(colors.accentCyan, colors.accentPurple)
                                )
                            )
                        )
                        Text(
                            text = stringResource(R.string.developer_name),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.6.sp,
                                color = colors.textTertiary
                            )
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier.testTag("history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = stringResource(R.string.cd_history_button),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        if (historyCount > 0) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 9.dp, end = 9.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentCyan)
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings_button),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Glassmorphic Display Panel
            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.32f),
                shape = RoundedCornerShape(28.dp),
                accentGlow = if (errorMessage != null) colors.accentDanger else colors.accentCyan
            ) {
                // Red clear-all flash overlay
                if (clearFlashAlpha.value > 0.01f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = colors.accentDanger.copy(alpha = clearFlashAlpha.value))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Display top utility row: live badge + copy action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    (if (errorMessage != null) colors.accentDanger else colors.accentCyan)
                                        .copy(alpha = 0.14f)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when {
                                    errorMessage != null -> "ERROR"
                                    uiState.justEvaluated -> "RESULT"
                                    uiState.expression.isNotEmpty() -> "LIVE"
                                    else -> "READY"
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.4.sp,
                                color = if (errorMessage != null) colors.accentDanger else colors.accentCyan
                            )
                        }

                        val copyCd = stringResource(R.string.cd_copy_button)
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = errorMessage == null, onClick = onCopyResult)
                                .testTag("copy_result_button")
                                .semantics { contentDescription = copyCd }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                tint = if (errorMessage == null) colors.textSecondary else colors.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "COPY",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                color = if (errorMessage == null) colors.textSecondary else colors.textTertiary
                            )
                        }
                    }

                    // Expression + Result Stack
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        // Secondary expression line (shown after pressing = or when preview exists)
                        val secondaryExpr = if (uiState.justEvaluated) uiState.formattedExpression else ""
                        if (secondaryExpr.isNotEmpty()) {
                            Text(
                                text = buildStyledExpression(
                                    expression = secondaryExpr,
                                    numberColor = colors.textSecondary,
                                    operatorColor = colors.accentPurple
                                ),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 18.sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .horizontalScroll(expressionScroll)
                                    .alpha(0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        // Primary Animated Result / Input Display
                        AnimatedContent(
                            targetState = displayText,
                            transitionSpec = {
                                (fadeIn(tween(140)) + slideInVertically { it / 6 }) togetherWith
                                    (fadeOut(tween(110)) + slideOutVertically { -it / 6 })
                            },
                            label = "resultDisplay"
                        ) { animatedText ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = resultScale.value
                                        scaleY = resultScale.value
                                    },
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = if (errorMessage != null) {
                                        buildAnnotatedString { append(animatedText) }
                                    } else {
                                        buildStyledExpression(
                                            expression = animatedText,
                                            numberColor = colors.textPrimary,
                                            operatorColor = colors.accentCyan
                                        )
                                    },
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = dynamicResultFontSize,
                                    lineHeight = dynamicResultFontSize * 1.12f,
                                    color = if (errorMessage != null) colors.accentDanger else colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible,
                                    modifier = Modifier
                                        .horizontalScroll(resultScroll)
                                        .testTag("display_result_text")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Real-time preview result
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            AnimatedContent(
                                targetState = uiState.previewResult,
                                transitionSpec = {
                                    fadeIn(tween(140)) togetherWith fadeOut(tween(100))
                                },
                                label = "previewResult"
                            ) { preview ->
                                if (preview.isNotEmpty() && !uiState.justEvaluated && errorMessage == null) {
                                    Text(
                                        text = "= $preview",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.accentCyan.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.testTag("display_preview_text")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5x4 Futuristic Keypad Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.62f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Row 1: AC, Delete, %, ÷
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FuturisticCalcButton(
                        label = "AC",
                        kind = CalcButtonKind.CLEAR,
                        testTag = "btn_clear",
                        contentDescription = stringResource(R.string.cd_clear_all),
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onClearAll
                    )
                    FuturisticCalcButton(
                        label = "⌫",
                        kind = CalcButtonKind.DELETE,
                        testTag = "btn_delete",
                        contentDescription = stringResource(R.string.cd_backspace),
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onDelete
                    )
                    FuturisticCalcButton(
                        label = "%",
                        kind = CalcButtonKind.PERCENT,
                        testTag = "btn_percent",
                        contentDescription = stringResource(R.string.cd_percentage),
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onPercent
                    )
                    FuturisticCalcButton(
                        label = "÷",
                        kind = CalcButtonKind.OPERATOR,
                        testTag = "btn_divide",
                        contentDescription = "Divide",
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        isActiveOperator = activeTrailingOp == '÷',
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onOperator('÷') }
                    )
                }

                // Row 2: 7, 8, 9, ×
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("7", "8", "9").forEach { digit ->
                        FuturisticCalcButton(
                            label = digit,
                            kind = CalcButtonKind.NUMBER,
                            testTag = "btn_$digit",
                            contentDescription = digit,
                            animationIntensity = settings.animationIntensity,
                            hapticsEnabled = settings.hapticsEnabled,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { onDigit(digit) }
                        )
                    }
                    FuturisticCalcButton(
                        label = "×",
                        kind = CalcButtonKind.OPERATOR,
                        testTag = "btn_multiply",
                        contentDescription = "Multiply",
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        isActiveOperator = activeTrailingOp == '×',
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onOperator('×') }
                    )
                }

                // Row 3: 4, 5, 6, −
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("4", "5", "6").forEach { digit ->
                        FuturisticCalcButton(
                            label = digit,
                            kind = CalcButtonKind.NUMBER,
                            testTag = "btn_$digit",
                            contentDescription = digit,
                            animationIntensity = settings.animationIntensity,
                            hapticsEnabled = settings.hapticsEnabled,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { onDigit(digit) }
                        )
                    }
                    FuturisticCalcButton(
                        label = "−",
                        kind = CalcButtonKind.OPERATOR,
                        testTag = "btn_subtract",
                        contentDescription = "Subtract",
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        isActiveOperator = activeTrailingOp == '−',
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onOperator('−') }
                    )
                }

                // Row 4: 1, 2, 3, +
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("1", "2", "3").forEach { digit ->
                        FuturisticCalcButton(
                            label = digit,
                            kind = CalcButtonKind.NUMBER,
                            testTag = "btn_$digit",
                            contentDescription = digit,
                            animationIntensity = settings.animationIntensity,
                            hapticsEnabled = settings.hapticsEnabled,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = { onDigit(digit) }
                        )
                    }
                    FuturisticCalcButton(
                        label = "+",
                        kind = CalcButtonKind.OPERATOR,
                        testTag = "btn_add",
                        contentDescription = "Add",
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        isActiveOperator = activeTrailingOp == '+',
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onOperator('+') }
                    )
                }

                // Row 5: +/−, 0, ., =
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FuturisticCalcButton(
                        label = "+/−",
                        kind = CalcButtonKind.SIGN,
                        testTag = "btn_sign",
                        contentDescription = stringResource(R.string.cd_toggle_sign),
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onToggleSign
                    )
                    FuturisticCalcButton(
                        label = "0",
                        kind = CalcButtonKind.NUMBER,
                        testTag = "btn_0",
                        contentDescription = "0",
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onDigit("0") }
                    )
                    FuturisticCalcButton(
                        label = ".",
                        kind = CalcButtonKind.NUMBER,
                        testTag = "btn_decimal",
                        contentDescription = "Decimal point",
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onDecimal
                    )
                    FuturisticCalcButton(
                        label = "=",
                        kind = CalcButtonKind.EQUALS,
                        testTag = "btn_equals",
                        contentDescription = stringResource(R.string.cd_equals),
                        animationIntensity = settings.animationIntensity,
                        hapticsEnabled = settings.hapticsEnabled,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onEquals
                    )
                }
            }

            // Elegant Developer Credit Footer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 10.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.developer_credit),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                        color = colors.textTertiary.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier.testTag("developer_credit_footer")
                )
            }
        }
    }
}

private fun buildStyledExpression(
    expression: String,
    numberColor: Color,
    operatorColor: Color
) = buildAnnotatedString {
    expression.forEach { ch ->
        if (CalculatorEngine.isOperator(ch) || ch == '%') {
            withStyle(SpanStyle(color = operatorColor)) {
                append(ch)
            }
        } else {
            withStyle(SpanStyle(color = numberColor)) {
                append(ch)
            }
        }
    }
}
