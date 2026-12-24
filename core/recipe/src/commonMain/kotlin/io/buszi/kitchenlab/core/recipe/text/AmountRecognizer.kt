package io.buszi.kitchenlab.core.recipe.text

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit

/**
 * Finds amounts such as "1,3 l" or "150-200 g" in English and Polish texts. Only weight and volume units count,
 * spoons included, so times, temperatures and percentages stay plain text.
 */
object AmountRecognizer {

    private const val SPACE = "[ \\u00A0\\u202F]"
    private const val NUMBER = "(?:(?:\\d+$SPACE?)?[½¼¾⅓⅔]|(?:\\d+$SPACE)?\\d+/\\d+|\\d{1,3}(?:$SPACE\\d{3})+(?!\\d)|\\d+(?:[.,]\\d+)?)"

    /** What each unit is saved in, and how much of that it is. */
    private class WrittenUnit(val unit: RecipeUnit, val size: Double, val isSmall: Boolean, val spelling: String)

    private val units = listOf(
        WrittenUnit(RecipeUnit.GRAM, 1.0, isSmall = true, "g|gr|grams?|gramy?|gramów"),
        WrittenUnit(RecipeUnit.GRAM, 10.0, isSmall = false, "dag|dkg|deko|dekagram(?:y|ów)?"),
        WrittenUnit(RecipeUnit.GRAM, 1000.0, isSmall = false, "kg|kilo|kilograms?|kilogram(?:y|a|ów)"),
        WrittenUnit(RecipeUnit.MILLILITER, 1.0, isSmall = true, "ml|millilit(?:er|re)s?|mililitr(?:y|a|ów)?"),
        WrittenUnit(RecipeUnit.MILLILITER, 10.0, isSmall = false, "cl"),
        WrittenUnit(RecipeUnit.MILLILITER, 100.0, isSmall = false, "dl"),
        WrittenUnit(RecipeUnit.MILLILITER, 1000.0, isSmall = false, "l|lit(?:er|re)s?|litr(?:y|a|ów)?"),
        WrittenUnit(RecipeUnit.TEASPOON, 1.0, isSmall = false, "tsp|teaspoons?|łyżecz(?:ka|ki|kę|ek|ce|ką|kach|kami)"),
        WrittenUnit(RecipeUnit.TABLESPOON, 1.0, isSmall = false, "tbsp|tablespoons?|łyż(?:ka|ki|kę|ek|ce|ką|kach|kami)"),
    )

    private val amount = Regex(
        "(?<![\\p{L}\\d.,/])($NUMBER)(?:$SPACE?(?:[-–—]|to|do)$SPACE?($NUMBER))?$SPACE?" +
            "(${units.joinToString("|") { it.spelling }})(?![\\p{L}\\d])",
        RegexOption.IGNORE_CASE,
    )

    /** The weight of one piece, as in "2 x 125 g", "po 125 g" or "125 g each", is the same in any batch. */
    private val beforeOnePiece = Regex("(?:(?<!\\p{L})(?:po|x|à)|×)$SPACE?$", RegexOption.IGNORE_CASE)
    private val afterOnePiece = Regex("^$SPACE?(?:each|każd[aey])(?!\\p{L})", RegexOption.IGNORE_CASE)

    fun recognize(text: String): ScalableText {
        val parts = mutableListOf<TextPart>()
        var end = 0
        for (match in amount.findAll(text)) {
            val found = readAmount(match) ?: continue
            val before = text.substring(end, match.range.first)
            if (before.isNotEmpty()) parts += TextPart.Plain(before)
            end = match.range.last + 1
            val isOnePiece = beforeOnePiece.containsMatchIn(before) || afterOnePiece.containsMatchIn(text.substring(end))
            parts += TextPart.Measured(found, written = match.value, scales = !isOnePiece)
        }
        if (end < text.length) parts += TextPart.Plain(text.substring(end))
        return ScalableText(parts)
    }

    /** Reads a number typed on its own, such as "1,5" or "1 1/2". Null if it isn't one. */
    fun readNumber(text: String, unit: DisplayUnit): Double? {
        val number = text.trim().takeIf { Regex(NUMBER).matches(it) } ?: return null
        return readNumber(number, isSmallUnit = unit == DisplayUnit.GRAM || unit == DisplayUnit.MILLILITER)
    }

    /** Null if the numbers make no sense as an amount, such as "0 g" or "5-3 g". */
    private fun readAmount(match: MatchResult): Quantity.Amount? {
        val (from, to, spelling) = match.destructured
        val written = units.first { Regex(it.spelling, RegexOption.IGNORE_CASE).matches(spelling) }
        fun read(number: String) = readNumber(number, written.isSmall) * written.size
        return try {
            Quantity.Amount(read(from), to.ifEmpty { null }?.let(::read), written.unit)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun readNumber(text: String, isSmallUnit: Boolean): Double {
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
