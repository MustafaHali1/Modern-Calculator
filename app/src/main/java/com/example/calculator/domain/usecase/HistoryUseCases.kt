package com.example.calculator.domain.usecase

import com.example.calculator.domain.model.CalculationRecord
import com.example.calculator.domain.repository.HistoryRepository
import javax.inject.Inject

class SaveCalculationUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke(expression: String, result: String) {
        if (expression.isNotBlank() && result.isNotBlank()) {
            repository.saveCalculation(
                CalculationRecord(expression = expression, result = result)
            )
        }
    }
}

class GetHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    operator fun invoke() = repository.getHistory()
}

class ClearHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    suspend operator fun invoke() = repository.clearHistory()
}