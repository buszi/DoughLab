package io.buszi.kitchenlab.core.recipe.scaling

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit

/**
 * An amount ready to be formatted.
 *
 * @property to the upper end of a range, or null if there is just one number.
 * @property isApproximate whether to say "about", because something that is counted has been rounded.
 */
data class DisplayAmount(val from: Double, val to: Double?, val unit: DisplayUnit, val isApproximate: Boolean = false) {

    /**
     * The same amount in the unit it is saved in.
     *
     * @throws IllegalArgumentException if it isn't above 0 or the range ends before it starts.
     */
    fun toAmount(): Quantity.Amount = when (unit) {
        DisplayUnit.GRAM -> Quantity.Amount(from, to, RecipeUnit.GRAM)
        DisplayUnit.KILOGRAM -> Quantity.Amount(from * 1000, to?.times(1000), RecipeUnit.GRAM)
        DisplayUnit.MILLILITER -> Quantity.Amount(from, to, RecipeUnit.MILLILITER)
        DisplayUnit.LITER -> Quantity.Amount(from * 1000, to?.times(1000), RecipeUnit.MILLILITER)
        DisplayUnit.PIECE -> Quantity.Amount(from, to, RecipeUnit.PIECE)
        DisplayUnit.CLOVE -> Quantity.Amount(from, to, RecipeUnit.CLOVE)
        DisplayUnit.TEASPOON -> Quantity.Amount(from, to, RecipeUnit.TEASPOON)
        DisplayUnit.TABLESPOON -> Quantity.Amount(from, to, RecipeUnit.TABLESPOON)
        DisplayUnit.NONE -> Quantity.Amount(from, to, RecipeUnit.NONE)
    }
}
