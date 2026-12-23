package io.buszi.kitchenlab.core.recipe.model

import kotlinx.serialization.Serializable

/**
 * How much the user wants to make. Kept as what they chose and not as a factor, so that it still holds after the
 * recipe has been edited. Planned recipes are saved with it, so new fields need a default.
 *
 * @property amount of the main ingredient if [mainIngredientId] is set, or else the servings. Null for the original size.
 * @property unit what [amount] of the main ingredient is in.
 */
@Serializable
data class ChosenSize(val amount: Double? = null, val mainIngredientId: String? = null, val unit: RecipeUnit? = null) {

    /** 1.0 if nothing was chosen, or if it was for another main ingredient. */
    fun factorFor(recipe: Recipe): Double = when {
        amount == null -> 1.0
        mainIngredientId == null -> recipe.factorForServings(amount)
        isMainOf(recipe) -> recipe.factorForMainAmount(amount)
        else -> 1.0
    }

    fun isMainOf(recipe: Recipe): Boolean =
        mainIngredientId != null && mainIngredientId == recipe.mainIngredientId && unit == recipe.mainAmount?.unit
}
