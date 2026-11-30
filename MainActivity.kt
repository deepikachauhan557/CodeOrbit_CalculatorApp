package com.example.calculator

import android.content.Intent
import android.graphics.Color
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.calculator.databinding.ActivityMainBinding
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var firstOperand: Double? = null
    private var pendingOperator: String? = null
    private var isNewInput: Boolean = true
    private var memoryValue: Double = 0.0
    private var isDegreeMode: Boolean = true

    private val historyEntries = ArrayList<String>()
    private val formatter = DecimalFormat("#.##########", DecimalFormatSymbols(Locale.US))
    private val exchangeFormatter = DecimalFormat("#.####", DecimalFormatSymbols(Locale.US))
    private var toneGenerator: ToneGenerator? = null

    private var fromIndex: Int = 0
    private var toIndex: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        toneGenerator = try {
            ToneGenerator(AudioManager.STREAM_SYSTEM, 40)
        } catch (e: Exception) {
            null
        }

        val dateText = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
        binding.tvHistoryDate.text = dateText

        setupTopBar()
        setupMemoryButtons()
        setupNumberButtons()
        setupOperatorButtons()
        setupActionButtons()
        setupScientificButtons()
        setupExchangeMode()
        setupHistoryPanel()

        switchToBasicMode()
        clearAll()
        renderHistory()
        updateExchangeUI()
    }

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }

    private fun playKeySound() {
        val prefs = getSharedPreferences("calc_prefs", MODE_PRIVATE)
        val soundEnabled = prefs.getBoolean("button_sounds", false)
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
            } catch (e: Exception) {
                // Ignore audio exception
            }
        }
    }

    private fun setupTopBar() {
        binding.btnToggleHistory.setOnClickListener {
            playKeySound()
            if (binding.historyPanel.visibility == View.VISIBLE) {
                binding.historyPanel.visibility = View.GONE
            } else {
                binding.historyPanel.visibility = View.VISIBLE
            }
        }

        binding.btnModeBasic.setOnClickListener {
            playKeySound()
            switchToBasicMode()
        }

        binding.btnModeScientific.setOnClickListener {
            playKeySound()
            switchToScientificMode()
        }

        binding.btnModeExchange.setOnClickListener {
            playKeySound()
            switchToExchangeMode()
        }

        binding.btnOpenSettings.setOnClickListener {
            playKeySound()
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun switchToBasicMode() {
        binding.calculatorContainer.visibility = View.VISIBLE
        binding.scientificGrid.visibility = View.GONE
        binding.exchangeContainer.visibility = View.GONE
        binding.historyPanel.visibility = View.GONE

        binding.btnModeBasic.setTextColor(Color.parseColor("#F05A5A"))
        binding.btnModeScientific.setTextColor(Color.parseColor("#B0B0B5"))
        binding.btnModeExchange.setTextColor(Color.parseColor("#B0B0B5"))
    }

    private fun switchToScientificMode() {
        binding.calculatorContainer.visibility = View.VISIBLE
        binding.scientificGrid.visibility = View.VISIBLE
        binding.exchangeContainer.visibility = View.GONE
        binding.historyPanel.visibility = View.GONE

        binding.btnModeBasic.setTextColor(Color.parseColor("#B0B0B5"))
        binding.btnModeScientific.setTextColor(Color.parseColor("#F05A5A"))
        binding.btnModeExchange.setTextColor(Color.parseColor("#B0B0B5"))
    }

    private fun switchToExchangeMode() {
        binding.calculatorContainer.visibility = View.GONE
        binding.exchangeContainer.visibility = View.VISIBLE
        binding.historyPanel.visibility = View.GONE

        binding.btnModeBasic.setTextColor(Color.parseColor("#B0B0B5"))
        binding.btnModeScientific.setTextColor(Color.parseColor("#B0B0B5"))
        binding.btnModeExchange.setTextColor(Color.parseColor("#F05A5A"))
    }

    private fun setupMemoryButtons() {
        binding.btnMc.setOnClickListener {
            playKeySound()
            memoryValue = 0.0
            binding.tvExpression.text = "MC"
        }

        binding.btnMPlus.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            memoryValue += current
            isNewInput = true
            binding.tvExpression.text = "M = " + formatNumber(memoryValue)
        }

        binding.btnMMinus.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            memoryValue -= current
            isNewInput = true
            binding.tvExpression.text = "M = " + formatNumber(memoryValue)
        }

        binding.btnMr.setOnClickListener {
            playKeySound()
            binding.tvResult.text = formatNumber(memoryValue)
            binding.tvExpression.text = "MR"
            isNewInput = false
        }
    }

    private fun setupNumberButtons() {
        binding.btn0.setOnClickListener { playKeySound(); appendDigit("0") }
        binding.btn1.setOnClickListener { playKeySound(); appendDigit("1") }
        binding.btn2.setOnClickListener { playKeySound(); appendDigit("2") }
        binding.btn3.setOnClickListener { playKeySound(); appendDigit("3") }
        binding.btn4.setOnClickListener { playKeySound(); appendDigit("4") }
        binding.btn5.setOnClickListener { playKeySound(); appendDigit("5") }
        binding.btn6.setOnClickListener { playKeySound(); appendDigit("6") }
        binding.btn7.setOnClickListener { playKeySound(); appendDigit("7") }
        binding.btn8.setOnClickListener { playKeySound(); appendDigit("8") }
        binding.btn9.setOnClickListener { playKeySound(); appendDigit("9") }

        binding.btnDot.setOnClickListener {
            playKeySound()
            val current = getDisplayText()
            if (isNewInput || current == "Error" || current == "Cannot divide by zero") {
                binding.tvResult.text = "0."
                isNewInput = false
            } else if (current.indexOf('.') < 0) {
                binding.tvResult.append(".")
            }
        }
    }

    private fun appendDigit(digit: String) {
        val current = getDisplayText()
        if (isNewInput || current == "Error" || current == "Cannot divide by zero" || current == "0") {
            binding.tvResult.text = digit
            isNewInput = false
        } else {
            binding.tvResult.append(digit)
        }
    }

    private fun setupOperatorButtons() {
        binding.btnPlus.setOnClickListener { playKeySound(); handleOperator("+") }
        binding.btnMinus.setOnClickListener { playKeySound(); handleOperator("-") }
        binding.btnMultiply.setOnClickListener { playKeySound(); handleOperator("×") }
        binding.btnDivide.setOnClickListener { playKeySound(); handleOperator("÷") }

        binding.btnEquals.setOnClickListener {
            playKeySound()
            val currentText = getDisplayText()
            if (currentText == "Error" || currentText == "Cannot divide by zero") return@setOnClickListener

            val secondOperand = parseDoubleSafe(currentText)
            val first = firstOperand
            val op = pendingOperator

            if (first != null && op != null && secondOperand != null) {
                val expr = formatNumber(first) + " " + op + " " + formatNumber(secondOperand)
                binding.tvExpression.text = expr + " ="
                val result = calculate(first, secondOperand, op)
                if (result != null) {
                    val formattedResult = formatNumber(result)
                    binding.tvResult.text = formattedResult
                    addHistoryItem(expr, formattedResult)
                    firstOperand = null
                    pendingOperator = null
                    isNewInput = true
                }
            }
        }
    }

    private fun handleOperator(op: String) {
        val currentText = getDisplayText()
        if (currentText == "Error" || currentText == "Cannot divide by zero") return

        val currentValue = parseDoubleSafe(currentText) ?: return
        val existingFirst = firstOperand
        val existingOp = pendingOperator

        if (existingFirst == null) {
            firstOperand = currentValue
        } else if (!isNewInput && existingOp != null) {
            val intermediateResult = calculate(existingFirst, currentValue, existingOp)
            if (intermediateResult == null) return
            firstOperand = intermediateResult
            binding.tvResult.text = formatNumber(intermediateResult)
        }

        pendingOperator = op
        isNewInput = true
        val first = firstOperand
        if (first != null) {
            binding.tvExpression.text = formatNumber(first) + " " + op
        }
    }

    private fun setupActionButtons() {
        binding.btnClear.setOnClickListener {
            playKeySound()
            clearAll()
        }

        binding.btnBackspace.setOnClickListener {
            playKeySound()
            val current = getDisplayText()
            if (current == "Error" || current == "Cannot divide by zero") {
                clearAll()
                return@setOnClickListener
            }
            if (!isNewInput && current.length > 1) {
                binding.tvResult.text = current.substring(0, current.length - 1)
            } else {
                binding.tvResult.text = "0"
                isNewInput = true
            }
        }

        binding.btnSign.setOnClickListener {
            playKeySound()
            val current = getDisplayText()
            if (current == "Error" || current == "Cannot divide by zero" || current == "0") {
                return@setOnClickListener
            }
            val value = parseDoubleSafe(current) ?: return@setOnClickListener
            binding.tvResult.text = formatNumber(-value)
        }

        binding.btnPercent.setOnClickListener {
            playKeySound()
            val current = getDisplayText()
            if (current == "Error" || current == "Cannot divide by zero") return@setOnClickListener
            val value = parseDoubleSafe(current) ?: return@setOnClickListener
            val res = value / 100.0
            binding.tvExpression.text = formatNumber(value) + "%"
            binding.tvResult.text = formatNumber(res)
            isNewInput = true
        }
    }

    private fun setupScientificButtons() {
        binding.btnAngleMode.setOnClickListener {
            playKeySound()
            isDegreeMode = !isDegreeMode
            binding.btnAngleMode.text = if (isDegreeMode) "Deg" else "Rad"
        }

        binding.btnSin.setOnClickListener {
            playKeySound()
            applyUnaryFunction("sin") { x ->
                val angle = if (isDegreeMode) x * PI / 180.0 else x
                sin(angle)
            }
        }

        binding.btnCos.setOnClickListener {
            playKeySound()
            applyUnaryFunction("cos") { x ->
                val angle = if (isDegreeMode) x * PI / 180.0 else x
                cos(angle)
            }
        }

        binding.btnTan.setOnClickListener {
            playKeySound()
            applyUnaryFunction("tan") { x ->
                val angle = if (isDegreeMode) x * PI / 180.0 else x
                tan(angle)
            }
        }

        binding.btnSquare.setOnClickListener {
            playKeySound()
            applyUnaryFunction("sqr") { x -> x * x }
        }

        binding.btnCube.setOnClickListener {
            playKeySound()
            applyUnaryFunction("cube") { x -> x * x * x }
        }

        binding.btnPowerY.setOnClickListener {
            playKeySound()
            handleOperator("^")
        }

        binding.btnSqrt.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            if (current < 0.0) {
                binding.tvExpression.text = "√(" + formatNumber(current) + ")"
                binding.tvResult.text = "Error"
                isNewInput = true
                return@setOnClickListener
            }
            applyUnaryFunction("√") { x -> sqrt(x) }
        }

        binding.btnLn.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            if (current <= 0.0) {
                binding.tvResult.text = "Error"
                isNewInput = true
                return@setOnClickListener
            }
            applyUnaryFunction("ln") { x -> ln(x) }
        }

        binding.btnLog10.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            if (current <= 0.0) {
                binding.tvResult.text = "Error"
                isNewInput = true
                return@setOnClickListener
            }
            applyUnaryFunction("log") { x -> log10(x) }
        }

        binding.btnFactorial.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            val n = current.toInt()
            if (current < 0.0 || current != n.toDouble() || n > 20) {
                binding.tvResult.text = "Error"
                isNewInput = true
                return@setOnClickListener
            }
            var fact = 1.0
            var i = 2
            while (i <= n) {
                fact *= i.toDouble()
                i++
            }
            val expr = n.toString() + "!"
            val formattedRes = formatNumber(fact)
            binding.tvExpression.text = expr
            binding.tvResult.text = formattedRes
            addHistoryItem(expr, formattedRes)
            isNewInput = true
        }

        binding.btnInverse.setOnClickListener {
            playKeySound()
            val current = parseDoubleSafe(getDisplayText()) ?: return@setOnClickListener
            if (current == 0.0) {
                binding.tvExpression.text = "1 ÷ 0"
                binding.tvResult.text = "Cannot divide by zero"
                isNewInput = true
                return@setOnClickListener
            }
            applyUnaryFunction("1/") { x -> 1.0 / x }
        }

        binding.btnPi.setOnClickListener {
            playKeySound()
            binding.tvResult.text = formatNumber(PI)
            isNewInput = false
        }

        binding.btnEuler.setOnClickListener {
            playKeySound()
            binding.tvResult.text = formatNumber(E)
            isNewInput = false
        }

        binding.btnTenPower.setOnClickListener {
            playKeySound()
            applyUnaryFunction("10^") { x -> 10.0.pow(x) }
        }

        binding.btnRand.setOnClickListener {
            playKeySound()
            val randomVal = Random.nextDouble(0.0, 1.0)
            binding.tvExpression.text = "Rand"
            binding.tvResult.text = formatNumber(randomVal)
            isNewInput = true
        }
    }

    private fun applyUnaryFunction(label: String, fn: (Double) -> Double) {
        val currentText = getDisplayText()
        if (currentText == "Error" || currentText == "Cannot divide by zero") return
        val value = parseDoubleSafe(currentText) ?: return
        val result = fn(value)
        val expr = label + "(" + formatNumber(value) + ")"
        val formattedRes = formatNumber(result)
        binding.tvExpression.text = expr
        binding.tvResult.text = formattedRes
        if (formattedRes != "Error") {
            addHistoryItem(expr, formattedRes)
        }
        isNewInput = true
    }

    // Currency Exchange Logic (Relative to 1 USD)
    private fun getCurrencyCode(index: Int): String {
        return when (index) {
            0 -> "USD"
            1 -> "INR"
            2 -> "EUR"
            3 -> "GBP"
            4 -> "AED"
            else -> "JPY"
        }
    }

    private fun getCurrencyLabel(index: Int): String {
        return when (index) {
            0 -> "US Dollar  USD"
            1 -> "Indian Rupee  INR"
            2 -> "Euro  EUR"
            3 -> "British Pound  GBP"
            4 -> "UAE Dirham  AED"
            else -> "Japanese Yen  JPY"
        }
    }

    private fun getRatePerUsd(index: Int): Double {
        return when (index) {
            0 -> 1.0
            1 -> 92.9711
            2 -> 0.92
            3 -> 0.79
            4 -> 3.6725
            else -> 153.50
        }
    }

    private fun setupExchangeMode() {
        binding.btnCycleFromCurrency.setOnClickListener {
            playKeySound()
            fromIndex = (fromIndex + 1) % 6
            if (fromIndex == toIndex) {
                fromIndex = (fromIndex + 1) % 6
            }
            updateExchangeUI()
        }

        binding.btnCycleToCurrency.setOnClickListener {
            playKeySound()
            toIndex = (toIndex + 1) % 6
            if (toIndex == fromIndex) {
                toIndex = (toIndex + 1) % 6
            }
            updateExchangeUI()
        }

        binding.btnExSwap.setOnClickListener {
            playKeySound()
            val temp = fromIndex
            fromIndex = toIndex
            toIndex = temp
            updateExchangeUI()
        }

        binding.btnEx0.setOnClickListener { playKeySound(); appendExchangeDigit("0") }
        binding.btnEx00.setOnClickListener { playKeySound(); appendExchangeDigit("00") }
        binding.btnEx1.setOnClickListener { playKeySound(); appendExchangeDigit("1") }
        binding.btnEx2.setOnClickListener { playKeySound(); appendExchangeDigit("2") }
        binding.btnEx3.setOnClickListener { playKeySound(); appendExchangeDigit("3") }
        binding.btnEx4.setOnClickListener { playKeySound(); appendExchangeDigit("4") }
        binding.btnEx5.setOnClickListener { playKeySound(); appendExchangeDigit("5") }
        binding.btnEx6.setOnClickListener { playKeySound(); appendExchangeDigit("6") }
        binding.btnEx7.setOnClickListener { playKeySound(); appendExchangeDigit("7") }
        binding.btnEx8.setOnClickListener { playKeySound(); appendExchangeDigit("8") }
        binding.btnEx9.setOnClickListener { playKeySound(); appendExchangeDigit("9") }

        binding.btnExDot.setOnClickListener {
            playKeySound()
            val current = binding.tvFromAmount.text?.toString() ?: "0"
            if (current.indexOf('.') < 0) {
                binding.tvFromAmount.append(".")
                updateExchangeUI()
            }
        }

        binding.btnExClear.setOnClickListener {
            playKeySound()
            binding.tvFromAmount.text = "0"
            updateExchangeUI()
        }

        binding.btnExBack.setOnClickListener {
            playKeySound()
            val current = binding.tvFromAmount.text?.toString() ?: "0"
            if (current.length > 1) {
                binding.tvFromAmount.text = current.substring(0, current.length - 1)
            } else {
                binding.tvFromAmount.text = "0"
            }
            updateExchangeUI()
        }

        binding.btnExConvert.setOnClickListener {
            playKeySound()
            updateExchangeUI()
        }
    }

    private fun appendExchangeDigit(digits: String) {
        val current = binding.tvFromAmount.text?.toString() ?: "0"
        if (current == "0") {
            if (digits == "0" || digits == "00") {
                binding.tvFromAmount.text = "0"
            } else {
                binding.tvFromAmount.text = digits
            }
        } else {
            binding.tvFromAmount.append(digits)
        }
        updateExchangeUI()
    }

    private fun updateExchangeUI() {
        binding.tvFromCurrencyName.text = getCurrencyLabel(fromIndex)
        binding.tvToCurrencyName.text = getCurrencyLabel(toIndex)

        val fromRate = getRatePerUsd(fromIndex)
        val toRate = getRatePerUsd(toIndex)
        val unitRate = toRate / fromRate

        binding.tvRateInfo.text =
            "1 " + getCurrencyCode(fromIndex) + " = " + exchangeFormatter.format(unitRate) + " " + getCurrencyCode(toIndex)

        val rawInput = binding.tvFromAmount.text?.toString() ?: "0"
        val amount = parseDoubleSafe(rawInput) ?: 0.0
        val converted = amount * unitRate
        binding.tvToAmount.text = exchangeFormatter.format(converted)
    }

    private fun setupHistoryPanel() {
        binding.btnClearHistory.setOnClickListener {
            playKeySound()
            historyEntries.clear()
            renderHistory()
        }
    }

    private fun addHistoryItem(expression: String, result: String) {
        val item = expression + "\n=" + result
        historyEntries.add(0, item)
        renderHistory()
    }

    private fun renderHistory() {
        if (historyEntries.isEmpty()) {
            binding.tvHistoryList.text = "No history yet"
            return
        }
        val sb = StringBuilder()
        var i = 0
        while (i < historyEntries.size) {
            if (i > 0) {
                sb.append("\n\n")
            }
            sb.append(historyEntries[i])
            i++
        }
        binding.tvHistoryList.text = sb.toString()
    }

    private fun calculate(a: Double, b: Double, operator: String): Double? {
        return when (operator) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            "^" -> a.pow(b)
            "÷" -> {
                if (b == 0.0) {
                    binding.tvResult.text = "Cannot divide by zero"
                    firstOperand = null
                    pendingOperator = null
                    isNewInput = true
                    null
                } else {
                    a / b
                }
            }
            else -> null
        }
    }

    private fun parseDoubleSafe(text: String): Double? {
        return try {
            text.toDouble()
        } catch (e: NumberFormatException) {
            null
        }
    }

    private fun formatNumber(value: Double): String {
        if (value != value || value == Double.POSITIVE_INFINITY || value == Double.NEGATIVE_INFINITY) {
            return "Error"
        }
        val formatted = formatter.format(value)
        return if (formatted == "-0") "0" else formatted
    }

    private fun getDisplayText(): String {
        val raw = binding.tvResult.text
        return raw?.toString() ?: ""
    }

    private fun clearAll() {
        firstOperand = null
        pendingOperator = null
        isNewInput = true
        binding.tvExpression.text = ""
        binding.tvResult.text = "0"
    }
}