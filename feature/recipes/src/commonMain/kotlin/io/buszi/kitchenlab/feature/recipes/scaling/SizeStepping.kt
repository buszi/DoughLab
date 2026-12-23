package io.buszi.kitchenlab.feature.recipes.scaling

import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import kotlin.math.ceil
import kotlin.math.floor

/** What comes from calculating with fractions doesn't count as a difference. */
private const val TOLERANCE = 1e-6

/** The next round number, such as 550 after both 500 and 520 g. Never below the smallest step. */
internal fun stepAmount(amount: Double, unit: RecipeUnit, isUp: Boolean): Double {
    val step = when (unit) {
        RecipeUnit.GRAM, RecipeUnit.MILLILITER -> when {
            isUp && amount < 100 - TOLERANCE || !isUp && amount <= 100 + TOLERANCE -> 10.0
            isUp && amount < 1000 - TOLERANCE || !isUp && amount <= 1000 + TOLERANCE -> 50.0
            else -> 100.0
        }
        RecipeUnit.TEASPOON, RecipeUnit.TABLESPOON -> 0.5
        RecipeUnit.PIECE, RecipeUnit.CLOVE, RecipeUnit.NONE -> 1.0
    }
    val steps = if (isUp) floor(amount / step + TOLERANCE) + 1 else ceil(amount / step - TOLERANCE) - 1
    return if (steps < 1) amount else steps * step
}
