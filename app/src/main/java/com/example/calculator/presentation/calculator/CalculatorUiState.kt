package com.example.calculator.presentation.calculator

import com.example.calculator.domain.model.CalculationRecord

data class CalculatorState(
    val expression: String = "",
    val result: String = "",
    val history: List<CalculationRecord> = emptyList(),
    val isScientificExpanded: Boolean = false
)

sealed class CalculatorUiEvent {
    data class OnDigitClick(val digit: String) : CalculatorUiEvent()
    data class OnOperatorClick(val operator: String) : CalculatorUiEvent()
    object OnClearClick : CalculatorUiEvent()
    object OnDeleteClick : CalculatorUiEvent()
    object OnCalculateClick : CalculatorUiEvent()
    object OnToggleScientific : CalculatorUiEvent()
    object OnClearHistory : CalculatorUiEvent()
}