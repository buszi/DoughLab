package io.buszi.kitchenlab.core.recipe.text

/** Numbers as people write them in English and Polish recipes, such as "1,5", "1 1/2" or "½". */
internal object WrittenNumber {

    const val SPACE = "[ \\u00A0\\u202F]"
    const val PATTERN = "(?:(?:\\d+$SPACE?)?[½¼¾⅓⅔]|(?:\\d+$SPACE)?\\d+/\\d+|\\d{1,3}(?:$SPACE\\d{3})+(?!\\d)|\\d+(?:[.,]\\d+)?)"

    /**
     * @param text matches [PATTERN].
     * @param isSmallUnit whether the number counts grams or milliliters.
     */
    fun read(text: String, isSmallUnit: Boolean): Double {
        val fraction = text.last()
        fractions[fraction]?.let { return (text.dropLast(1).trim().toDoubleOrNull() ?: 0.0) + it }
        if ('/' in text) {
            val (whole, top, bottom) = Regex("(?:(\\d+)\\D)?(\\d+)/(\\d+)").matchEntire(text)!!.destructured
            return (whole.toDoubleOrNull() ?: 0.0) + top.toDouble() / bottom.toDouble()
        }
        val digits = text.filter { it.isDigit() || it == '.' || it == ',' }
        // Nobody weighs thousandths of a gram, so "1,500 g" and "1.500 g" are one and a half kilograms.
        val isGrouped = isSmallUnit && Regex("[1-9]\\d{0,2}[.,]\\d{3}").matches(digits)
        return if (isGrouped) digits.filter { it.isDigit() }.toDouble() else digits.replace(',', '.').toDouble()
    }

    private val fractions = mapOf('½' to 0.5, '¼' to 0.25, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3)
}
