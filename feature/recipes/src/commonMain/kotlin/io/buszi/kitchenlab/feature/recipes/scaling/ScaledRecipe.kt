package io.buszi.kitchenlab.feature.recipes.scaling

import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.scaling.rounded
import io.buszi.kitchenlab.core.recipe.scaling.roundedServings
import kotlin.math.abs

/**
 * A recipe in the size the user chose, for reading.
 *
 * @property recipe already scaled.
 * @property factor how many times bigger it is than the saved one.
 * @property mainAmount of the main ingredient, or null if there is none. A number the user chose isn't rounded.
 */
internal data class ScaledRecipe(
    val recipe: Recipe,
    val factor: Double,
    val isScaled: Boolean,
    val mainAmount: DisplayAmount?,
    val servings: DisplayAmount,
) {
    val mainIngredient: RecipeIngredient? get() = recipe.ingredients.find { it.id == recipe.mainIngredientId }

    fun displayAmount(ingredient: RecipeIngredient, amount: Quantity.Amount): DisplayAmount = when {
        ingredient.id == recipe.mainIngredientId && mainAmount != null -> mainAmount
        isScaled -> amount.rounded()
        else -> amount.exact()
    }

    /** The size after [event], counted from the one shown now. */
    fun sizeAfter(event: SizeEvent): ChosenSize = when (event) {
        is SizeEvent.StepMainAmount -> mainSize { stepAmount(it.from, it.unit, event.isUp) }
        is SizeEvent.SetMainAmount -> mainSize { event.amount }
        is SizeEvent.StepServings -> ChosenSize(stepAmount(recipe.servings, RecipeUnit.NONE, event.isUp))
        is SizeEvent.SetServings -> ChosenSize(event.servings)
        SizeEvent.ShowOriginal -> ChosenSize()
    }

    private fun mainSize(amount: (Quantity.Amount) -> Double): ChosenSize {
        val main = requireNotNull(recipe.mainAmount) { "The recipe has no main ingredient" }
        return ChosenSize(amount(main), recipe.mainIngredientId, main.unit)
    }
}

internal fun Recipe.inSize(size: ChosenSize): ScaledRecipe {
    val factor = size.factorFor(this)
    val isScaled = abs(factor - 1) > 1e-9
    val scaled = if (isScaled) scaled(factor) else this
    val isMainChosen = size.isMainOf(this)
    return ScaledRecipe(
        recipe = scaled,
        factor = factor,
        isScaled = isScaled,
        mainAmount = scaled.mainAmount?.let { if (isScaled && !isMainChosen) it.rounded() else it.exact() },
        servings = if (isScaled && isMainChosen) scaled.roundedServings() else Quantity.Amount(scaled.servings, unit = RecipeUnit.NONE).exact(),
    )
}
