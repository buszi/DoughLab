package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.ScalableText

/** One line of the ingredients or steps. */
sealed interface ImportedLine {
    /** Where it is in the pasted text, from 1 on. */
    val number: Int

    /** Whether a part of it couldn't be read and was kept as text, so the user should check it. */
    val isUnclear: Boolean

    /** Starts a section. */
    data class Heading(override val number: Int, val title: String) : ImportedLine {
        override val isUnclear get() = false
    }

    /** @property isMain whether the text marks it as the main ingredient. Nothing stops a text from marking several. */
    data class Ingredient(
        override val number: Int,
        val name: String,
        val quantity: Quantity,
        val note: ScalableText = ScalableText(),
        val isMain: Boolean = false,
        override val isUnclear: Boolean = false,
    ) : ImportedLine {
        /** The recipe can be scaled only by an ingredient with a single number. */
        val canBeMain: Boolean get() = quantity is Quantity.Amount && quantity.to == null
    }

    data class Step(
        override val number: Int,
        val title: String,
        val text: ScalableText,
        override val isUnclear: Boolean = false,
    ) : ImportedLine
}
