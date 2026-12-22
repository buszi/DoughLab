package io.buszi.kitchenlab.core.recipe.text

import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart

/** Turns scaling of an amount off or on. [partIndex] is its place in [ScalableText.parts]. */
fun ScalableText.withScaling(partIndex: Int, scales: Boolean) = ScalableText(
    parts.mapIndexed { index, part -> if (index == partIndex && part is TextPart.Measured) part.copy(scales = scales) else part },
)

/**
 * What the text becomes once the user has changed it to [text]. Amounts outside the change, and an amount whose number
 * is being corrected, keep the scaling the user chose. A text that is the same isn't read again.
 */
fun ScalableText.retyped(text: String): ScalableText {
    val old = written
    if (text == old) return this
    val retyped = AmountRecognizer.recognize(text)
    val chosen = chosenScaling()
    if (chosen.isEmpty()) return retyped

    val sameStart = old.commonPrefixWith(text).length
    val sameEnd = minOf(old.commonSuffixWith(text).length, minOf(old.length, text.length) - sameStart)
    val shift = text.length - old.length
    val oldAmounts = amounts()
    val newAmounts = retyped.amounts()
    fun IntRange.isBefore() = last < sameStart
    fun IntRange.isAfter(length: Int) = first >= length - sameEnd

    val changedOld = oldAmounts.keys.filterNot { it.isBefore() || it.isAfter(old.length) }
    val changedNew = newAmounts.keys.filterNot { it.isBefore() || it.isAfter(text.length) }
    var result = retyped
    for ((range, scales) in chosen) {
        val newRange = when {
            range.isBefore() -> range
            range.isAfter(old.length) -> range.first + shift..range.last + shift
            changedOld.size == changedNew.size -> changedNew[changedOld.indexOf(range)]
            else -> null
        }
        newAmounts[newRange]?.let { result = result.withScaling(it, scales) }
    }
    return result
}

/** Where the user chose something else than [AmountRecognizer] would. */
private fun ScalableText.chosenScaling(): Map<IntRange, Boolean> {
    val suggested = AmountRecognizer.recognize(written)
    val suggestedScaling = suggested.amounts().mapValues { (_, index) -> (suggested.parts[index] as TextPart.Measured).scales }
    return amounts()
        .mapValues { (_, index) -> (parts[index] as TextPart.Measured).scales }
        .filter { (range, scales) -> scales != (suggestedScaling[range] ?: true) }
}

/** Where each amount is in the text, and its place in [ScalableText.parts]. */
private fun ScalableText.amounts(): Map<IntRange, Int> = buildMap {
    var start = 0
    parts.forEachIndexed { index, part ->
        val length = when (part) {
            is TextPart.Plain -> part.text.length
            is TextPart.Measured -> part.written.orEmpty().length
        }
        if (part is TextPart.Measured) put(start..<start + length, index)
        start += length
    }
}
