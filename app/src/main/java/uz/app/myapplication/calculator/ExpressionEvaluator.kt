package uz.app.myapplication.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.util.Locale
import kotlin.math.abs

/** Ifodani hisoblash natijasi. */
sealed interface EvalResult {
    data class Success(val value: Double) : EvalResult
    data class Failure(val message: String) : EvalResult
}

private class ExpressionException(message: String) : RuntimeException(message)

/**
 * Matn ko'rinishidagi arifmetik ifodani hisoblaydi.
 *
 * Grammatika:
 *   expression := term (("+" | "-") term)*
 *   term       := unary (("*" | "/") unary | "(" expression ")")*
 *   unary      := ("+" | "-") unary | postfix
 *   postfix    := primary "%"*
 *   primary    := number | "(" expression ")"
 */
object ExpressionEvaluator {

    const val ERROR_SYNTAX = "Noto'g'ri ifoda"
    const val ERROR_DIVIDE_BY_ZERO = "Nolga bo'lib bo'lmaydi"
    const val ERROR_OVERFLOW = "Son juda katta"
    const val ERROR_EMPTY = "Ifoda bo'sh"

    fun evaluate(expression: String): EvalResult {
        val normalized = normalize(expression)
        if (normalized.isEmpty()) return EvalResult.Failure(ERROR_EMPTY)
        return try {
            val value = Parser(normalized).parse()
            if (value.isFinite()) EvalResult.Success(value) else EvalResult.Failure(ERROR_OVERFLOW)
        } catch (e: ExpressionException) {
            EvalResult.Failure(e.message ?: ERROR_SYNTAX)
        }
    }

    /**
     * Klaviaturadagi belgilarni ("×", "÷", "−") oddiy operatorlarga o'giradi,
     * oxiridagi tugallanmagan operatorni tashlab yuboradi va yopilmagan
     * qavslarni avtomatik yopadi.
     */
    private fun normalize(raw: String): String {
        val sb = StringBuilder()
        for (ch in raw) {
            when (ch) {
                '×', '·' -> sb.append('*')
                '÷', ':' -> sb.append('/')
                '−', '–', '—' -> sb.append('-')
                ',' -> sb.append('.')
                ' ', '\t', '\n' -> Unit
                else -> sb.append(ch)
            }
        }
        while (sb.isNotEmpty() && sb.last() in "+-*/.") sb.setLength(sb.length - 1)

        var unclosed = 0
        for (ch in sb) {
            if (ch == '(') unclosed++
            if (ch == ')') unclosed--
        }
        repeat(maxOf(unclosed, 0)) { sb.append(')') }
        return sb.toString()
    }

    /** Natijani ekranga chiqarish uchun formatlaydi. */
    fun format(value: Double): String {
        if (!value.isFinite()) return ERROR_OVERFLOW
        if (value == 0.0) return "0"
        val magnitude = abs(value)
        if (magnitude >= 1e12 || magnitude < 1e-9) {
            return String.format(Locale.US, "%.6E", value).replace("E", "e")
        }
        return BigDecimal(value)
            .round(MathContext(12))
            .stripTrailingZeros()
            .toPlainString()
    }
}

private class Parser(private val input: String) {

    private var pos = 0

    fun parse(): Double {
        val value = parseExpression()
        if (pos != input.length) fail(ExpressionEvaluator.ERROR_SYNTAX)
        return value
    }

    private fun parseExpression(): Double {
        var left = parseTerm()
        while (true) {
            when (peek()) {
                '+' -> { pos++; left += parseTerm() }
                '-' -> { pos++; left -= parseTerm() }
                else -> return left
            }
        }
    }

    private fun parseTerm(): Double {
        var left = parseUnary()
        while (true) {
            when (peek()) {
                '*' -> { pos++; left *= parseUnary() }
                '/' -> {
                    pos++
                    val divisor = parseUnary()
                    if (divisor == 0.0) fail(ExpressionEvaluator.ERROR_DIVIDE_BY_ZERO)
                    left /= divisor
                }
                // "2(3+4)" kabi yashirin ko'paytirish
                '(' -> left *= parseUnary()
                else -> return left
            }
        }
    }

    private fun parseUnary(): Double = when (peek()) {
        '-' -> { pos++; -parseUnary() }
        '+' -> { pos++; parseUnary() }
        else -> parsePostfix()
    }

    private fun parsePostfix(): Double {
        var value = parsePrimary()
        while (peek() == '%') {
            pos++
            value /= 100.0
        }
        return value
    }

    private fun parsePrimary(): Double {
        val ch = peek() ?: fail(ExpressionEvaluator.ERROR_SYNTAX)
        if (ch == '(') {
            pos++
            val value = parseExpression()
            if (peek() != ')') fail(ExpressionEvaluator.ERROR_SYNTAX)
            pos++
            return value
        }
        if (!ch.isDigit() && ch != '.') fail(ExpressionEvaluator.ERROR_SYNTAX)

        val start = pos
        var dots = 0
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
            if (input[pos] == '.' && ++dots > 1) fail(ExpressionEvaluator.ERROR_SYNTAX)
            pos++
        }
        val text = input.substring(start, pos)
        if (text == ".") fail(ExpressionEvaluator.ERROR_SYNTAX)
        return text.toDoubleOrNull() ?: fail(ExpressionEvaluator.ERROR_SYNTAX)
    }

    private fun peek(): Char? = input.getOrNull(pos)

    private fun fail(message: String): Nothing = throw ExpressionException(message)
}
