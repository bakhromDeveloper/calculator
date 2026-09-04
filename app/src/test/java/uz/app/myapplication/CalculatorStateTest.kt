package uz.app.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uz.app.myapplication.calculator.CalcKey
import uz.app.myapplication.calculator.CalculatorState

class CalculatorStateTest {

    private fun state(vararg keys: CalcKey) = CalculatorState().apply { keys.forEach(::onKey) }

    @Test
    fun `raqamlar ketma-ket yoziladi`() {
        assertEquals("12", state(CalcKey.ONE, CalcKey.TWO).input)
    }

    @Test
    fun `boshidagi nol almashtiriladi`() {
        assertEquals("5", state(CalcKey.ZERO, CalcKey.ZERO, CalcKey.FIVE).input)
    }

    @Test
    fun `bitta sonda faqat bitta nuqta bo'ladi`() {
        assertEquals("1.5", state(CalcKey.ONE, CalcKey.DOT, CalcKey.DOT, CalcKey.FIVE).input)
    }

    @Test
    fun `nuqta bilan boshlansa nol qo'shiladi`() {
        assertEquals("0.5", state(CalcKey.DOT, CalcKey.FIVE).input)
    }

    @Test
    fun `ketma-ket operator almashtiriladi`() {
        assertEquals("5×", state(CalcKey.FIVE, CalcKey.PLUS, CalcKey.MULTIPLY).input)
    }

    @Test
    fun `qavs tugmasi kontekstga qarab ochadi yoki yopadi`() {
        val s = state(CalcKey.PARENTHESIS, CalcKey.TWO, CalcKey.PLUS, CalcKey.THREE)
        s.onKey(CalcKey.PARENTHESIS)
        assertEquals("(2+3)", s.input)
    }

    @Test
    fun `teng natijani chiqaradi va ifodani tarixga o'tkazadi`() {
        val s = state(CalcKey.TWO, CalcKey.PLUS, CalcKey.THREE, CalcKey.EQUALS)
        assertEquals("5", s.input)
        assertEquals("2+3", s.history)
        assertNull(s.error)
    }

    @Test
    fun `natijadan keyin raqam yangi ifodani boshlaydi`() {
        val s = state(CalcKey.TWO, CalcKey.PLUS, CalcKey.THREE, CalcKey.EQUALS)
        s.onKey(CalcKey.SEVEN)
        assertEquals("7", s.input)
    }

    @Test
    fun `natijadan keyin operator hisobni davom ettiradi`() {
        val s = state(CalcKey.TWO, CalcKey.PLUS, CalcKey.THREE, CalcKey.EQUALS)
        s.onKey(CalcKey.MULTIPLY)
        s.onKey(CalcKey.TWO)
        s.onKey(CalcKey.EQUALS)
        assertEquals("10", s.input)
    }

    @Test
    fun `jonli natija ko'rsatiladi`() {
        assertEquals("5", state(CalcKey.TWO, CalcKey.PLUS, CalcKey.THREE).preview)
    }

    @Test
    fun `nolga bo'lishda xato ko'rsatiladi`() {
        val s = state(CalcKey.FIVE, CalcKey.DIVIDE, CalcKey.ZERO, CalcKey.EQUALS)
        assertEquals("Nolga bo'lib bo'lmaydi", s.error)
    }

    @Test
    fun `AC hammasini tozalaydi`() {
        val s = state(CalcKey.TWO, CalcKey.PLUS, CalcKey.THREE, CalcKey.EQUALS)
        s.onKey(CalcKey.CLEAR)
        assertEquals("", s.input)
        assertEquals("", s.history)
    }

    @Test
    fun `backspace oxirgi belgini o'chiradi`() {
        assertEquals("1", state(CalcKey.ONE, CalcKey.TWO, CalcKey.BACKSPACE).input)
    }
}
