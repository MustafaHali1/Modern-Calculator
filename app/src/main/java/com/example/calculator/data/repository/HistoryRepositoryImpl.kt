package com.example.calculator.data.repository

import com.example.calculator.data.local.CalculationDao
import com.example.calculator.data.local.CalculationEntity
import com.example.calculator.domain.model.CalculationRecord
import com.example.calculator.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HistoryRepositoryImpl @Inject constructor(
    private val dao: CalculationDao
) : HistoryRepository {

    override suspend fun saveCalculation(record: CalculationRecord) {
        dao.insertCalculation(record.toEntity())
    }

    override fun getHistory(): Flow<List<CalculationRecord>> {
        return dao.getHistory().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun clearHistory() {
        dao.clearHistory()
    }
}

// Mappers
fun CalculationRecord.toEntity() = CalculationEntity(
    id = id,
    expression = expression,
    result = result,
    timestamp = timestamp
)

fun CalculationEntity.toDomain() = CalculationRecord(
    id = id,
    expression = expression,
    result = result,
    timestamp = timestamp
)