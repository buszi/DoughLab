package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer

/** Reads the amount of an ingredient: "500 g", "4-5 cloves", "2" or words such as "a few sprigs". */
internal object AmountFieldReader {

    /** Units that [AmountRecognizer] leaves alone, because in a sentence they aren't amounts that scale. */
    private val counted = mapOf(
        "pcs?\\.?|pieces?|szt\\.?|sztuk[ai]?" to RecipeUnit.PIECE,
        "cloves?|ząb(?:ek|ki|ka|ków)" to RecipeUnit.CLOVE,
        "" to RecipeUnit.NONE,
    ).map { (spelling, unit) -> Regex("([^\\p{L}]+?)\\s*(?:$spelling)", RegexOption.IGNORE_CASE) to unit }

    private val range = Regex("\\s*[-–—]\\s*")

    /** Null if it isn't an amount. */
    fun read(text: String): Quantity.Amount? {
        (AmountRecognizer.recognize(text).parts.singleOrNull() as? TextPart.Measured)?.let { return it.amount }
        for ((pattern, unit) in counted) {
            val numbers = pattern.matchEntire(text)?.groupValues?.get(1)?.split(range) ?: continue
            if (numbers.size > 2) return null
            val read = numbers.map { AmountRecognizer.readNumber(it, DisplayUnit.NONE) ?: return null }
            return try {
                Quantity.Amount(read.first(), read.getOrNull(1), unit)
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        return null
    }
}
