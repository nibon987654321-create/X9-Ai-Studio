package x9.phantom.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import x9.phantom.audio.SoundKeyType
import x9.phantom.audio.SynthSoundPlayer
import x9.phantom.data.local.CalculationEntity
import x9.phantom.data.repository.AnimationIntensity
import x9.phantom.data.repository.AppSettings
import x9.phantom.data.repository.HistoryRepository
import x9.phantom.data.repository.SettingsRepository
import x9.phantom.domain.CalcErrorType
import x9.phantom.domain.CalculationResult
import x9.phantom.domain.CalculatorEngine

enum class AppScreen {
    CALCULATOR,
    HISTORY,
    SETTINGS
}

data class CalculatorUiState(
    val expression: String = "",
    val formattedExpression: String = "",
    val previewResult: String = "",
    val displayedResult: String = "0",
    val errorType: CalcErrorType? = null,
    val justEvaluated: Boolean = false,
    val evaluationPulseKey: Int = 0,
    val currentScreen: AppScreen = AppScreen.CALCULATOR,
    val showSplash: Boolean = true,
    val clearPulseKey: Int = 0
)

class CalculatorViewModel(
    private val historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository,
    private val soundPlayer: SynthSoundPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<CalculationEntity>> = historyRepository.calculations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun navigateBack() {
        _uiState.update { it.copy(currentScreen = AppScreen.CALCULATOR) }
    }

    fun onDigit(digit: String) {
        playSound(SoundKeyType.NUMBER)
        _uiState.update { state ->
            val baseExpr = if (state.errorType != null) "" else state.expression
            val next = CalculatorEngine.appendDigit(
                expr = baseExpr,
                digit = digit,
                justEvaluated = state.justEvaluated || state.errorType != null
            )
            buildUpdatedState(state, next, justEvaluated = false)
        }
    }

    fun onDecimal() {
        playSound(SoundKeyType.NUMBER)
        _uiState.update { state ->
            val baseExpr = if (state.errorType != null) "" else state.expression
            val next = CalculatorEngine.appendDecimal(
                expr = baseExpr,
                justEvaluated = state.justEvaluated || state.errorType != null
            )
            buildUpdatedState(state, next, justEvaluated = false)
        }
    }

    fun onOperator(op: Char) {
        playSound(SoundKeyType.OPERATOR)
        _uiState.update { state ->
            if (state.errorType != null) return@update state
            val next = CalculatorEngine.appendOperator(
                expr = state.expression,
                op = op,
                justEvaluated = state.justEvaluated
            )
            buildUpdatedState(state, next, justEvaluated = false)
        }
    }

    fun onPercent() {
        playSound(SoundKeyType.PERCENT)
        _uiState.update { state ->
            if (state.errorType != null) return@update state
            val next = CalculatorEngine.appendPercent(state.expression)
            buildUpdatedState(state, next, justEvaluated = false)
        }
    }

    fun onToggleSign() {
        playSound(SoundKeyType.OPERATOR)
        _uiState.update { state ->
            val baseExpr = if (state.errorType != null) "" else state.expression
            val next = CalculatorEngine.toggleSign(baseExpr)
            buildUpdatedState(state, next, justEvaluated = false)
        }
    }

    fun onDelete() {
        playSound(SoundKeyType.DELETE)
        _uiState.update { state ->
            if (state.errorType != null || state.justEvaluated) {
                return@update state.copy(
                    expression = "",
                    formattedExpression = "",
                    previewResult = "",
                    displayedResult = "0",
                    errorType = null,
                    justEvaluated = false
                )
            }
            val next = CalculatorEngine.deleteLast(state.expression)
            buildUpdatedState(state, next, justEvaluated = false)
        }
    }

    fun onClearAll() {
        playSound(SoundKeyType.CLEAR)
        _uiState.update { state ->
            state.copy(
                expression = "",
                formattedExpression = "",
                previewResult = "",
                displayedResult = "0",
                errorType = null,
                justEvaluated = false,
                clearPulseKey = state.clearPulseKey + 1
            )
        }
    }

    fun onEquals() {
        playSound(SoundKeyType.EQUALS)
        val current = _uiState.value
        val expr = current.expression
        if (expr.isEmpty()) return

        when (val result = CalculatorEngine.evaluate(expr, forLivePreview = false)) {
            is CalculationResult.Success -> {
                val formattedExpr = CalculatorEngine.formatExpressionForDisplay(expr)
                _uiState.update { state ->
                    state.copy(
                        expression = result.raw.replace('-', '−'),
                        formattedExpression = formattedExpr,
                        previewResult = "",
                        displayedResult = result.formatted,
                        errorType = null,
                        justEvaluated = true,
                        evaluationPulseKey = state.evaluationPulseKey + 1
                    )
                }
                val hasOperation = expr.any { CalculatorEngine.isOperator(it) || it == '%' }
                if (hasOperation) {
                    viewModelScope.launch {
                        historyRepository.saveCalculation(
                            expression = formattedExpr,
                            resultRaw = result.raw,
                            resultFormatted = result.formatted
                        )
                    }
                }
            }

            is CalculationResult.Error -> {
                _uiState.update { state ->
                    state.copy(
                        previewResult = "",
                        errorType = result.type,
                        justEvaluated = false,
                        evaluationPulseKey = state.evaluationPulseKey + 1
                    )
                }
            }

            CalculationResult.Empty -> Unit
        }
    }

    fun useHistoryEntry(entry: CalculationEntity) {
        playSound(SoundKeyType.NUMBER)
        val cleanRaw = entry.resultRaw.replace('-', '−')
        _uiState.update { state ->
            state.copy(
                expression = cleanRaw,
                formattedExpression = CalculatorEngine.formatExpressionForDisplay(cleanRaw),
                previewResult = "",
                displayedResult = entry.resultFormatted,
                errorType = null,
                justEvaluated = true,
                currentScreen = AppScreen.CALCULATOR,
                evaluationPulseKey = state.evaluationPulseKey + 1
            )
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteEntry(id)
        }
    }

    fun clearHistory() {
        playSound(SoundKeyType.CLEAR)
        viewModelScope.launch {
            historyRepository.clearAll()
        }
    }

    fun getCopyableResult(): String {
        val state = _uiState.value
        if (state.errorType != null) return ""
        return if (state.previewResult.isNotEmpty() && !state.justEvaluated) {
            state.previewResult.replace(",", "").replace('−', '-')
        } else {
            state.displayedResult.replace(",", "").replace('−', '-')
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkTheme(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHapticsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    fun setAnimationIntensity(intensity: AnimationIntensity) {
        viewModelScope.launch { settingsRepository.setAnimationIntensity(intensity) }
    }

    fun setFloatingParticles(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setFloatingParticles(enabled) }
    }

    private fun playSound(type: SoundKeyType) {
        if (settings.value.soundEnabled) {
            soundPlayer.play(type)
        }
    }

    private fun buildUpdatedState(
        state: CalculatorUiState,
        nextExpr: String,
        justEvaluated: Boolean
    ): CalculatorUiState {
        val formattedExpr = CalculatorEngine.formatExpressionForDisplay(nextExpr)
        if (nextExpr.isEmpty()) {
            return state.copy(
                expression = "",
                formattedExpression = "",
                previewResult = "",
                displayedResult = "0",
                errorType = null,
                justEvaluated = false
            )
        }

        val live = CalculatorEngine.evaluate(nextExpr, forLivePreview = true)
        val preview = when (live) {
            is CalculationResult.Success -> live.formatted
            else -> ""
        }
        val mainDisplay = if (formattedExpr.isNotEmpty()) formattedExpr else "0"
        return state.copy(
            expression = nextExpr,
            formattedExpression = formattedExpr,
            previewResult = preview,
            displayedResult = mainDisplay,
            errorType = null,
            justEvaluated = justEvaluated
        )
    }

    class Factory(
        private val historyRepository: HistoryRepository,
        private val settingsRepository: SettingsRepository,
        private val soundPlayer: SynthSoundPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
                return CalculatorViewModel(historyRepository, settingsRepository, soundPlayer) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
