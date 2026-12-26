package x9.phantom

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import x9.phantom.ui.components.AnimatedAmbientBackground
import x9.phantom.ui.components.SplashOverlay
import x9.phantom.ui.screens.CalculatorScreen
import x9.phantom.ui.screens.HistoryScreen
import x9.phantom.ui.screens.SettingsScreen
import x9.phantom.ui.state.AppScreen
import x9.phantom.ui.state.CalculatorViewModel
import x9.phantom.ui.theme.JetBrainsMonoFontFamily
import x9.phantom.ui.theme.X9CalculatorTheme
import x9.phantom.ui.theme.X9Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as X9Application).container
        setContent {
            val vm: CalculatorViewModel = viewModel(
                factory = CalculatorViewModel.Factory(
                    historyRepository = container.historyRepository,
                    settingsRepository = container.settingsRepository,
                    soundPlayer = container.soundPlayer
                )
            )
            X9CalculatorApp(viewModel = vm)
        }
    }
}

@Composable
private fun X9CalculatorApp(viewModel: CalculatorViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val copiedMessage = context.getString(R.string.copied_to_clipboard)

    fun copyToClipboard(text: String) {
        if (text.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("X9 calculator result", text))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = copiedMessage,
                duration = SnackbarDuration.Short
            )
        }
    }

    X9CalculatorTheme(darkTheme = settings.isDarkTheme) {
        val colors = X9Theme.colors
        Box(modifier = Modifier.fillMaxSize()) {
            // Animated flowing neon background & floating particles
            AnimatedAmbientBackground(
                animationIntensity = settings.animationIntensity,
                particlesEnabled = settings.floatingParticlesEnabled
            )

            // Animated screen transitions
            AnimatedContent(
                targetState = uiState.currentScreen,
                transitionSpec = {
                    if (targetState == AppScreen.CALCULATOR) {
                        (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                            (fadeOut(tween(200)) +
                                slideOutHorizontally(tween(240)) { it / 4 })
                    } else {
                        (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 4 }) togetherWith
                            (fadeOut(tween(200)) +
                                scaleOut(targetScale = 0.95f, animationSpec = tween(220)))
                    }
                },
                label = "screenTransition"
            ) { screen ->
                when (screen) {
                    AppScreen.CALCULATOR -> CalculatorScreen(
                        uiState = uiState,
                        settings = settings,
                        historyCount = history.size,
                        onDigit = viewModel::onDigit,
                        onDecimal = viewModel::onDecimal,
                        onOperator = viewModel::onOperator,
                        onPercent = viewModel::onPercent,
                        onToggleSign = viewModel::onToggleSign,
                        onDelete = viewModel::onDelete,
                        onClearAll = viewModel::onClearAll,
                        onEquals = viewModel::onEquals,
                        onCopyResult = { copyToClipboard(viewModel.getCopyableResult()) },
                        onOpenHistory = { viewModel.navigateTo(AppScreen.HISTORY) },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
                    )

                    AppScreen.HISTORY -> HistoryScreen(
                        entries = history,
                        onBack = viewModel::navigateBack,
                        onUseEntry = viewModel::useHistoryEntry,
                        onCopyResult = { copyToClipboard(it) },
                        onDeleteEntry = viewModel::deleteHistoryEntry,
                        onClearAll = viewModel::clearHistory
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        settings = settings,
                        historyCount = history.size,
                        onBack = viewModel::navigateBack,
                        onDarkThemeChanged = viewModel::setDarkTheme,
                        onHapticsChanged = viewModel::setHapticsEnabled,
                        onSoundChanged = viewModel::setSoundEnabled,
                        onAnimationIntensityChanged = viewModel::setAnimationIntensity,
                        onFloatingParticlesChanged = viewModel::setFloatingParticles,
                        onClearHistory = viewModel::clearHistory
                    )
                }
            }

            // Styled snackbar above bottom inset
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 32.dp, start = 20.dp, end = 20.dp)
            ) { data ->
                Snackbar(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = colors.glassFillElevated,
                    contentColor = colors.accentCyan
                ) {
                    androidx.compose.material3.Text(
                        text = data.visuals.message,
                        fontFamily = JetBrainsMonoFontFamily
                    )
                }
            }

            // Animated launch splash screen
            if (uiState.showSplash) {
                SplashOverlay(onFinished = viewModel::dismissSplash)
            }
        }
    }
}
