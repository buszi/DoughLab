package io.buszi.kitchenlab.feature.recipes.editor.model

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer
import kotlinx.serialization.Serializable

/** One card of the editor, with what was typed even if it can't be saved yet. */
@Serializable
internal sealed interface DraftEntry {
    /** Unique in the draft. */
    val id: String

    /** Whether nothing was typed. Such entries aren't saved. */
    val isBlank: Boolean

    /** Starts a section, which lasts until the next heading. */
    @Serializable
    data class Heading(override val id: String, val title: String = "") : DraftEntry {
        override val isBlank get() = title.isBlank()
    }

    /**
     * @property isTextOnly whether [words] are used instead of the amount. The other one is kept in case the user
     * goes back to it.
     * @property to the upper end of a range, or blank if there is just one number.
     */
    @Serializable
    data class Ingredient(
        override val id: String,
        val name: String = "",
        val isTextOnly: Boolean = false,
        val from: String = "",
        val to: String = "",
        val unit: DisplayUnit = DisplayUnit.GRAM,
        val words: String = "",
        val note: ScalableText = ScalableText(),
    ) : DraftEntry {
        override val isBlank get() = name.isBlank() && (if (isTextOnly) words.isBlank() else from.isBlank() && to.isBlank()) && note.written.isBlank()

        /** Null if it can't be read, or if there is only text. */
        val amount: Quantity.Amount?
            get() {
                if (isTextOnly) return null
                val lower = AmountRecognizer.readNumber(from, unit) ?: return null
                val upper = if (to.isBlank()) null else AmountRecognizer.readNumber(to, unit) ?: return null
                return try {
                    DisplayAmount(lower, upper, unit).toAmount()
                } catch (_: IllegalArgumentException) {
                    null
                }
            }

        /** The recipe can be scaled only by an ingredient with a single number. */
        val canBeMain: Boolean get() = amount.let { it != null && it.to == null }
    }

    @Serializable
    data class Step(override val id: String, val title: String = "", val text: ScalableText = ScalableText()) : DraftEntry {
        override val isBlank get() = title.isBlank() && text.written.isBlank()
    }
}
