package com.example.calculator

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.calculator.databinding.ActivityMainBinding
import com.example.calculator.presentation.calculator.CalculatorUiEvent
import com.example.calculator.presentation.calculator.CalculatorViewModel
import com.example.calculator.presentation.history.HistoryBottomSheet
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeState()
    }

    private fun setupClickListeners() {
        val digitButtons = mapOf(
            binding.btn0 to "0", binding.btn1 to "1", binding.btn2 to "2",
            binding.btn3 to "3", binding.btn4 to "4", binding.btn5 to "5",
            binding.btn6 to "6", binding.btn7 to "7", binding.btn8 to "8",
            binding.btn9 to "9", binding.btnDot to ".",
            binding.btnLeftParen to "(", binding.btnRightParen to ")",
            // Scientific
            binding.btnSin to "sin(", binding.btnCos to "cos(", binding.btnTan to "tan(",
            binding.btnLog to "log(", binding.btnLn to "ln(", binding.btnSqrt to "sqrt(",
            binding.btnPi to "pi", binding.btnE to "e", binding.btnComma to ",",
            binding.btnPower to "^", binding.btnFact to "!", binding.btnInvX to "1/"
        )

        digitButtons.forEach { (btn, digit) ->
            btn.setOnClickListener { viewModel.onEvent(CalculatorUiEvent.OnDigitClick(digit)) }
        }

        val operatorButtons = mapOf(
            binding.btnAdd to "+", binding.btnSubtract to "−",
            binding.btnMultiply to "×", binding.btnDivide to "÷"
        )

        operatorButtons.forEach { (btn, op) ->
            btn.setOnClickListener { viewModel.onEvent(CalculatorUiEvent.OnOperatorClick(op)) }
        }

        binding.btnAC.setOnClickListener { viewModel.onEvent(CalculatorUiEvent.OnClearClick) }
        binding.btnDel.setOnClickListener { viewModel.onEvent(CalculatorUiEvent.OnDeleteClick) }
        binding.btnEqual.setOnClickListener { viewModel.onEvent(CalculatorUiEvent.OnCalculateClick) }
        binding.btnHistory.setOnClickListener { 
            HistoryBottomSheet().show(supportFragmentManager, HistoryBottomSheet.TAG)
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.tvExpression.text = state.expression
                    binding.tvResult.text = state.result.ifEmpty { "0" }
                }
            }
        }
    }
}