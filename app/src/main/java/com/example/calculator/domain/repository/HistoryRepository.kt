package com.example.calculator.domain.repository

import com.example.calculator.domain.model.CalculationRecord
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    suspend fun saveCalculation(record: CalculationRecord)
    fun getHistory(): Flow<List<CalculationRecord>>
    suspend fun clearHistory()
}