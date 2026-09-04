package uz.bakhrom.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Kalkulyator ekranining holati: kiritilayotgan ifoda, oldingi hisob-kitob
 * va joriy ifodaning jonli natijasi.
 */
class CalculatorState(
    initialInput: String = "",
    initialHistory: String = "",
) {
    /** Foydalanuvchi kiritayotgan ifoda. */
    var input by mutableStateOf(initialInput)
        private set

    /** "=" bosilgandan keyin yuqorida qoladigan oldingi ifoda. */
    var history by mutableStateOf(initialHistory)
        private set

    /** Xato xabari (masalan, nolga bo'lish). */
    var error by mutableStateOf<String?>(null)
        private set

    /** "=" muvaffaqiyatli bosilganda chaqiriladi: (ifoda, natija). */
    var onEvaluated: (expression: String, result: String) -> Unit = { _, _ -> }

    /** Yakuniy natija ko'rsatilyaptimi (keyingi raqam yangi ifodani boshlaydi). */
    private var showingResult = false

    /** Yozilayotgan ifodaning jonli natijasi; hisoblab bo'lmasa — bo'sh. */
    val preview: String
        get() {
            if (showingResult || input.isEmpty() || !input.any { it in OPERATORS || it == '%' }) return ""
            return when (val result = ExpressionEvaluator.evaluate(input)) {
                is EvalResult.Success -> {
                    val text = ExpressionEvaluator.format(result.value)
                    if (text == input) "" else text
                }
                is EvalResult.Failure -> ""
            }
        }

    fun onKey(key: CalcKey) {
        when (key.kind) {
            CalcKey.Kind.DIGIT -> appendDigit(key)
            CalcKey.Kind.OPERATOR -> appendOperator(key.label)
            CalcKey.Kind.EQUALS -> evaluate()
            CalcKey.Kind.ACTION -> when (key) {
                CalcKey.CLEAR -> clear()
                CalcKey.BACKSPACE -> backspace()
                CalcKey.PERCENT -> appendPercent()
                CalcKey.PARENTHESIS -> appendParenthesis()
                else -> Unit
            }
        }
    }

    /** Tarixdagi yozuv tanlanganda uning natijasini ekranga qaytaradi. */
    fun restore(expression: String, result: String) {
        history = expression
        error = null
        input = result
        showingResult = true
    }

    private fun appendDigit(key: CalcKey) {
        if (showingResult) startFresh("")
        if (input.length >= MAX_LENGTH) return
        error = null

        if (key == CalcKey.DOT) {
            if (currentNumber().contains('.')) return
            input += if (currentNumber().isEmpty()) "0." else "."
            return
        }
        // "05" emas, "5" bo'lsin
        if (key == CalcKey.ZERO && currentNumber() == "0") return
        if (currentNumber() == "0" && key != CalcKey.ZERO) {
            input = input.dropLast(1) + key.label
            return
        }
        input += key.label
    }

    private fun appendOperator(symbol: String) {
        if (showingResult) showingResult = false
        error = null
        if (input.isEmpty()) {
            // Ifodani faqat minus bilan boshlash mumkin
            if (symbol == "−") input = symbol
            return
        }
        val last = input.last()
        when {
            last == '(' -> if (symbol == "−") input += symbol
            last in OPERATORS -> input = input.dropLast(1) + symbol
            last == '.' -> input = input.dropLast(1) + symbol
            input.length < MAX_LENGTH -> input += symbol
        }
    }

    private fun appendPercent() {
        if (showingResult) showingResult = false
        val last = input.lastOrNull() ?: return
        if (last.isDigit() || last == ')' || last == '%') {
            error = null
            input += "%"
        }
    }

    private fun appendParenthesis() {
        if (showingResult) startFresh("")
        if (input.length >= MAX_LENGTH) return
        error = null

        val open = input.count { it == '(' }
        val closed = input.count { it == ')' }
        val last = input.lastOrNull()
        val canClose = open > closed && (last?.isDigit() == true || last == ')' || last == '%')
        input += if (canClose) ")" else "("
    }

    private fun backspace() {
        error = null
        if (showingResult) {
            startFresh("")
            return
        }
        if (input.isNotEmpty()) input = input.dropLast(1)
    }

    private fun clear() {
        startFresh("")
        history = ""
        error = null
    }

    private fun evaluate() {
        if (input.isEmpty() || showingResult) return
        when (val result = ExpressionEvaluator.evaluate(input)) {
            is EvalResult.Success -> {
                val expression = input
                val formatted = ExpressionEvaluator.format(result.value)
                history = expression
                startFresh(formatted)
                showingResult = true
                error = null
                onEvaluated(expression, formatted)
            }
            is EvalResult.Failure -> error = result.message
        }
    }

    private fun startFresh(value: String) {
        input = value
        showingResult = false
    }

    /** Kursor ostidagi (oxirgi) sonning matni. */
    private fun currentNumber(): String = input.takeLastWhile { it.isDigit() || it == '.' }

    companion object {
        private const val MAX_LENGTH = 40
        private const val OPERATORS = "+−×÷"

        val Saver = listSaver<CalculatorState, String>(
            save = { listOf(it.input, it.history) },
            restore = { CalculatorState(initialInput = it[0], initialHistory = it[1]) },
        )
    }
}

@Composable
fun rememberCalculatorState(
    onEvaluated: (expression: String, result: String) -> Unit = { _, _ -> },
): CalculatorState {
    val state = rememberSaveable(saver = CalculatorState.Saver) { CalculatorState() }
    SideEffect { state.onEvaluated = onEvaluated }
    return state
}
