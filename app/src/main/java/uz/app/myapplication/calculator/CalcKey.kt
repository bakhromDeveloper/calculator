package uz.app.myapplication.calculator

/** Kalkulyator klaviaturasidagi bitta tugma. */
enum class CalcKey(val label: String, val kind: Kind) {
    CLEAR("AC", Kind.ACTION),
    PARENTHESIS("( )", Kind.ACTION),
    PERCENT("%", Kind.ACTION),
    DIVIDE("÷", Kind.OPERATOR),

    SEVEN("7", Kind.DIGIT),
    EIGHT("8", Kind.DIGIT),
    NINE("9", Kind.DIGIT),
    MULTIPLY("×", Kind.OPERATOR),

    FOUR("4", Kind.DIGIT),
    FIVE("5", Kind.DIGIT),
    SIX("6", Kind.DIGIT),
    MINUS("−", Kind.OPERATOR),

    ONE("1", Kind.DIGIT),
    TWO("2", Kind.DIGIT),
    THREE("3", Kind.DIGIT),
    PLUS("+", Kind.OPERATOR),

    ZERO("0", Kind.DIGIT),
    DOT(".", Kind.DIGIT),
    BACKSPACE("⌫", Kind.ACTION),
    EQUALS("=", Kind.EQUALS);

    enum class Kind { DIGIT, OPERATOR, ACTION, EQUALS }

    companion object {
        /** Ekrandagi 4 ustunli klaviatura tartibi. */
        val keypad: List<List<CalcKey>> = entries.chunked(4)
    }
}
