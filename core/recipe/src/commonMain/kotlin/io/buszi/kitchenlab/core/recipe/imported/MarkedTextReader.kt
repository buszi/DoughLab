package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer

/** Reads notes and steps, in which only amounts in braces scale: "Add {200 ml} of stock from a 3 l pot". */
internal object MarkedTextReader {

    private val marked = Regex("\\{([^{}]*)\\}")

    class Result(val text: ScalableText, val problems: Set<ImportProblemKind>)

    fun read(text: String): Result {
        val parts = mutableListOf<TextPart>()
        val problems = mutableSetOf<ImportProblemKind>()
        var end = 0

        fun addUnmarked(unmarked: String) {
            if (unmarked.any { it == '{' || it == '}' }) problems += ImportProblemKind.UNPAIRED_BRACE
            // Still recognised, so that the user can turn their scaling on in the editor.
            parts += AmountRecognizer.recognize(unmarked).parts.map { if (it is TextPart.Measured) it.copy(scales = false) else it }
        }
        for (match in marked.findAll(text)) {
            addUnmarked(text.substring(end, match.range.first))
            end = match.range.last + 1
            val content = match.groupValues[1].trim()
            val amount = AmountRecognizer.recognize(content).parts.singleOrNull() as? TextPart.Measured
            if (amount == null) problems += ImportProblemKind.NO_AMOUNT_IN_BRACES
            parts += amount?.copy(scales = true) ?: TextPart.Plain(content)
        }
        addUnmarked(text.substring(end))
        return Result(ScalableText(parts.joined()), problems)
    }

    private fun List<TextPart>.joined() = fold(emptyList<TextPart>()) { joined, part ->
        val last = joined.lastOrNull()
        if (last is TextPart.Plain && part is TextPart.Plain) joined.dropLast(1) + TextPart.Plain(last.text + part.text) else joined + part
    }
}
