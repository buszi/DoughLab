package io.buszi.kitchenlab.feature.recipes.recipe.model

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.scaling.rounded

internal sealed interface RecipeUiState {
    data object Loading : RecipeUiState

    /** Deleted, or can't be read. */
    data object Missing : RecipeUiState

    /**
     * @property recipe already scaled.
     * @property factor how many times bigger it is than the saved one.
     * @property tickedIds ingredients ticked off while shopping.
     * @property mainAmount of the main ingredient, or null if there is none. A number the user chose isn't rounded.
     */
    data class Ready(
        val recipe: Recipe,
        val factor: Double,
        val isScaled: Boolean,
        val mainAmount: DisplayAmount?,
        val servings: DisplayAmount,
        val tickedIds: Set<String> = emptySet(),
    ) : RecipeUiState {

        val mainIngredient: RecipeIngredient? get() = recipe.ingredients.find { it.id == recipe.mainIngredientId }

        fun displayAmount(ingredient: RecipeIngredient, amount: Quantity.Amount): DisplayAmount = when {
            ingredient.id == recipe.mainIngredientId && mainAmount != null -> mainAmount
            isScaled -> amount.rounded()
            else -> amount.exact()
        }
    }
}
