package com.example.calculator.domain.model

import java.util.Date

data class CalculationRecord(
    val id: Long = 0,
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)