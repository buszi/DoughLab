package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** How much of an ingredient is needed. */
@Serializable
sealed interface Quantity {

    /**
     * An amount that scales with the recipe.
     *
     * @property from the only number, or the lower end of a range.
     * @property to the upper end of a range such as "4–5", or null if there is just one number.
     */
    @Serializable
    @SerialName("amount")
    data class Amount(val from: Double, val to: Double? = null, val unit: RecipeUnit) : Quantity {
        init {
            require(from > 0 && from.isFinite()) { "An amount must be above 0, was $from" }
            require(to == null || to > from && to.isFinite()) { "A range must end above $from, was $to" }
        }

        fun scaled(factor: Double) = copy(from = from * factor, to = to?.times(factor))
    }

    /** Words such as "a few sprigs", which never scale. */
    @Serializable
    @SerialName("text")
    data class TextOnly(val text: String) : Quantity
}
