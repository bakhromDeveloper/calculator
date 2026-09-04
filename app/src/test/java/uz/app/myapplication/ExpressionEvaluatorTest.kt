package uz.app.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.app.myapplication.calculator.EvalResult
import uz.app.myapplication.calculator.ExpressionEvaluator

class ExpressionEvaluatorTest {

    private fun value(expression: String): Double {
        val result = ExpressionEvaluator.evaluate(expression)
        assertTrue("kutilgan natija, lekin: $result", result is EvalResult.Success)
        return (result as EvalResult.Success).value
    }

    private fun failure(expression: String): String {
        val result = ExpressionEvaluator.evaluate(expression)
        assertTrue("kutilgan xato, lekin: $result", result is EvalResult.Failure)
        return (result as EvalResult.Failure).message
    }

    @Test
    fun `to'rt amal`() {
        assertEquals(7.0, value("3+4"), 0.0)
        assertEquals(-1.0, value("3−4"), 0.0)
        assertEquals(12.0, value("3×4"), 0.0)
        assertEquals(2.5, value("5÷2"), 0.0)
    }

    @Test
    fun `amallar ketma-ketligi saqlanadi`() {
        assertEquals(14.0, value("2+3×4"), 0.0)
        assertEquals(20.0, value("(2+3)×4"), 0.0)
        assertEquals(6.0, value("2×(1+(4−2))"), 0.0)
    }

    @Test
    fun `kasr va manfiy sonlar`() {
        assertEquals(0.3, value("0.1+0.2"), 1e-9)
        assertEquals(-8.0, value("−3−5"), 0.0)
        assertEquals(6.0, value("−3×−2"), 0.0)
    }

    @Test
    fun `foiz yuzga bo'ladi`() {
        assertEquals(0.5, value("50%"), 0.0)
        assertEquals(20.0, value("200×10%"), 0.0)
    }

    @Test
    fun `yopilmagan qavs avtomatik yopiladi`() {
        assertEquals(12.0, value("2×(4+2"), 0.0)
    }

    @Test
    fun `tugallanmagan operator tashlab yuboriladi`() {
        assertEquals(5.0, value("5+"), 0.0)
        assertEquals(5.0, value("5."), 0.0)
    }

    @Test
    fun `yashirin ko'paytirish`() {
        assertEquals(14.0, value("2(3+4)"), 0.0)
    }

    @Test
    fun `nolga bo'lish xato beradi`() {
        assertEquals(ExpressionEvaluator.ERROR_DIVIDE_BY_ZERO, failure("5÷0"))
    }

    @Test
    fun `noto'g'ri ifoda xato beradi`() {
        assertEquals(ExpressionEvaluator.ERROR_SYNTAX, failure("1.2.3"))
        assertEquals(ExpressionEvaluator.ERROR_SYNTAX, failure("()"))
        assertEquals(ExpressionEvaluator.ERROR_EMPTY, failure(""))
    }

    @Test
    fun `natija formatlanadi`() {
        assertEquals("0", ExpressionEvaluator.format(0.0))
        assertEquals("4", ExpressionEvaluator.format(4.0))
        assertEquals("2.5", ExpressionEvaluator.format(2.5))
        assertEquals("0.3", ExpressionEvaluator.format(value("0.1+0.2")))
        assertEquals("0.333333333333", ExpressionEvaluator.format(value("1÷3")))
        assertTrue(ExpressionEvaluator.format(1.0e20).startsWith("1.000000e"))
    }
}
