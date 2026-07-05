package com.example.calculator.domain.usecase

import net.objecthunter.exp4j.ExpressionBuilder
import net.objecthunter.exp4j.operator.Operator
import javax.inject.Inject

class EvaluateExpressionUseCase @Inject constructor() {

    private val factorialOperator = object : Operator("!", 1, true, PRECEDENCE_POWER + 1) {
        override fun apply(vararg args: Double): Double {
            val arg = args[0].toInt()
            if (arg < 0) throw IllegalArgumentException("Factorial of negative number")
            var result = 1.0
            for (i in 1..arg) result *= i
            return result
        }
    }

    operator fun invoke(expression: String): Result<Double> {
        return try {
            if (expression.isBlank()) return Result.success(0.0)
            
            val formattedExpression = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("pi", "pi") // exp4j already supports pi
                .replace("e", "e")   // exp4j already supports e
                .replace("ln(", "log(") // exp4j log is ln
                .replace("log(", "log10(") // exp4j log10 is log
            
            val result = ExpressionBuilder(formattedExpression)
                .operator(factorialOperator)
                .build()
                .evaluate()
            
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}