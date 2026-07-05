package com.example.calculator.presentation.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.domain.usecase.ClearHistoryUseCase
import com.example.calculator.domain.usecase.EvaluateExpressionUseCase
import com.example.calculator.domain.usecase.GetHistoryUseCase
import com.example.calculator.domain.usecase.SaveCalculationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val evaluateExpressionUseCase: EvaluateExpressionUseCase,
    private val saveCalculationUseCase: SaveCalculationUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    init {
        getHistoryUseCase()
            .onEach { history ->
                _state.update { it.copy(history = history) }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: CalculatorUiEvent) {
        when (event) {
            is CalculatorUiEvent.OnDigitClick -> {
                if (_state.value.expression == "Error") {
                    _state.update { it.copy(expression = event.digit) }
                } else {
                    _state.update { it.copy(expression = it.expression + event.digit) }
                }
                performLiveEvaluation()
            }
            is CalculatorUiEvent.OnOperatorClick -> {
                if (_state.value.expression == "Error") {
                    _state.update { it.copy(expression = "0" + event.operator) }
                } else {
                    _state.update { it.copy(expression = it.expression + event.operator) }
                }
                performLiveEvaluation()
            }
            CalculatorUiEvent.OnClearClick -> {
                _state.update { it.copy(expression = "", result = "") }
            }
            CalculatorUiEvent.OnDeleteClick -> {
                if (_state.value.expression.isNotEmpty()) {
                    _state.update { it.copy(expression = it.expression.dropLast(1)) }
                    performLiveEvaluation()
                }
            }
            CalculatorUiEvent.OnCalculateClick -> {
                performFinalCalculation()
            }
            CalculatorUiEvent.OnToggleScientific -> {
                _state.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
            }
            CalculatorUiEvent.OnClearHistory -> {
                viewModelScope.launch {
                    clearHistoryUseCase()
                }
            }
        }
    }

    private fun performLiveEvaluation() {
        val expression = _state.value.expression
        if (expression.isBlank()) {
            _state.update { it.copy(result = "") }
            return
        }
        
        // Simple heuristic: don't evaluate if it ends with an operator
        if (expression.last() in listOf('+', '-', '×', '÷', '(', '^')) {
             return
        }

        val result = evaluateExpressionUseCase(expression)
        result.onSuccess { value ->
            if (value.isInfinite() || value.isNaN()) {
                _state.update { it.copy(result = "Error") }
            } else {
                _state.update { it.copy(result = formatResult(value)) }
            }
        }.onFailure {
            _state.update { it.copy(result = "Error") }
        }
    }

    private fun performFinalCalculation() {
        val expression = _state.value.expression
        val currentResult = _state.value.result
        
        if (expression.isNotBlank() && currentResult.isNotBlank()) {
            viewModelScope.launch {
                saveCalculationUseCase(expression, currentResult)
                // If it was an error, we might want to clear or keep it. 
                // Usually, after '=' we show the result as the new expression.
                _state.update { it.copy(expression = currentResult, result = "") }
            }
        }
    }

    private fun formatResult(value: Double): String {
        return if (value % 1 == 0.0) {
            value.toLong().toString()
        } else {
            // Limiting precision for display
            String.format("%.8f", value).trimEnd('0').trimEnd('.')
        }
    }
}