package com.example.alisonxmldemo

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.alisonxmldemo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }

    var number: String? = null
    private var firstNumber: Double = 0.0
    private var operator: String? = null
    private var isEqualsClicked: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPreferences = getSharedPreferences("Dark Theme", MODE_PRIVATE)
        val isDark = sharedPreferences.getBoolean("switch", false)
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        // Number buttons
        binding.btn0.setOnClickListener { onNumberClicked("0") }
        binding.btn1.setOnClickListener { onNumberClicked("1") }
        binding.btn2.setOnClickListener { onNumberClicked("2") }
        binding.btn3.setOnClickListener { onNumberClicked("3") }
        binding.btn4.setOnClickListener { onNumberClicked("4") }
        binding.btn5.setOnClickListener { onNumberClicked("5") }
        binding.btn6.setOnClickListener { onNumberClicked("6") }
        binding.btn7.setOnClickListener { onNumberClicked("7") }
        binding.btn8.setOnClickListener { onNumberClicked("8") }
        binding.btn9.setOnClickListener { onNumberClicked("9") }
        binding.btn00.setOnClickListener { onNumberClicked("00") }
        binding.btnDot.setOnClickListener { onDotClicked() }

        // Operator buttons
        binding.btnPlus.setOnClickListener { onOperatorClicked("+") }
        binding.btnMinus.setOnClickListener { onOperatorClicked("-") }
        binding.btnMultiply.setOnClickListener { onOperatorClicked("×") }
        binding.btnDivide.setOnClickListener { onOperatorClicked("÷") }
        binding.btnPercent.setOnClickListener { onOperatorClicked("%") }

        // Action buttons
        binding.btnAc.setOnClickListener { onAcClicked() }
        binding.btnDel.setOnClickListener { onDelClicked() }
        binding.btnEquals.setOnClickListener { onEqualClicked() }


        binding.toolbar.setOnMenuItemClickListener {
            item->
            when(item.itemId){
                R.id.settings_menu->{
                    val intent = Intent(this@MainActivity, ChangeThemeActivity::class.java)
                    startActivity(intent)
                    return@setOnMenuItemClickListener true
                }else -> return@setOnMenuItemClickListener false
            }
        }
    }

    fun onNumberClicked(clickedNumber: String) {
        if (number == null || isEqualsClicked) {
            number = clickedNumber
            isEqualsClicked = false
        } else {
            if (number == "0" && clickedNumber != ".") {
                number = clickedNumber
            } else {
                number += clickedNumber
            }
        }
        binding.textViewResult.text = number
    }

    private fun onDotClicked() {
        if (number == null || isEqualsClicked) {
            number = "0."
            isEqualsClicked = false
        } else if (!number!!.contains(".")) {
            number += "."
        }
        binding.textViewResult.text = number
    }

    private fun onOperatorClicked(clickedOperator: String) {
        val currentVal = binding.textViewResult.text.toString().toDoubleOrNull() ?: 0.0

        if (operator != null && number != null) {
            onEqualClicked()
            firstNumber = binding.textViewResult.text.toString().toDoubleOrNull() ?: 0.0
        } else {
            firstNumber = currentVal
        }

        operator = clickedOperator
        binding.textViewHistory.text = "${formatNumber(firstNumber)} $operator"
        number = null
    }

    private fun onEqualClicked() {
        val currentNumStr = number ?: binding.textViewResult.text.toString()
        val secondNum = currentNumStr.toDoubleOrNull() ?: return
        val currentOperator = operator ?: return

        val result = when (currentOperator) {
            "+" -> firstNumber + secondNum
            "-" -> firstNumber - secondNum
            "×" -> firstNumber * secondNum
            "÷" -> if (secondNum != 0.0) firstNumber / secondNum else Double.NaN
            "%" -> firstNumber * (secondNum / 100.0)
            else -> 0.0
        }

        binding.textViewHistory.text = "${formatNumber(firstNumber)} $currentOperator ${formatNumber(secondNum)} ="

        if (result.isNaN()) {
            binding.textViewResult.text = "Error"
            number = null
        } else {
            val resultStr = formatNumber(result)
            binding.textViewResult.text = resultStr
            number = resultStr
        }

        operator = null
        isEqualsClicked = true
    }

    private fun onAcClicked() {
        number = null
        firstNumber = 0.0
        operator = null
        isEqualsClicked = false
        binding.textViewHistory.text = ""
        binding.textViewResult.text = "0"
    }

    private fun onDelClicked() {
        if (number != null && number!!.isNotEmpty()) {
            number = number!!.dropLast(1)
            if (number.isNullOrEmpty()) {
                number = null
                binding.textViewResult.text = "0"
            } else {
                binding.textViewResult.text = number
            }
        }
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}