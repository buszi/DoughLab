package io.buszi.kitchenlab.core.recipe.scaling

import io.buszi.kitchenlab.core.recipe.model.Quantity.Amount
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round

/** Differences this small come from calculating with fractions. */
private const val TOLERANCE = 1e-6

private val countedUnits = setOf(RecipeUnit.PIECE, RecipeUnit.CLOVE, RecipeUnit.NONE)

/** The amount as it is, for a recipe that isn't scaled. */
fun Amount.exact(): DisplayAmount = toDisplay(from, to, isApproximate = false)

/** The amount in numbers that are easy to measure, for a scaled recipe. Never calculate with the result. */
fun Amount.rounded(): DisplayAmount {
    val roundedFrom = unit.roundToMeasure(from)
    val roundedTo = to?.let { unit.roundToMeasure(it) }
    val isChanged = abs(roundedFrom - from) > TOLERANCE || to != null && roundedTo != null && abs(roundedTo - to) > TOLERANCE
    return toDisplay(
        from = roundedFrom,
        to = roundedTo?.takeIf { it - roundedFrom > TOLERANCE },
        isApproximate = isChanged && unit in countedUnits,
    )
}

/** Servings in a scaled recipe, such as "about 13" for 12.8. */
fun Recipe.roundedServings(): DisplayAmount = Amount(from = servings, unit = RecipeUnit.NONE).rounded()

private fun Amount.toDisplay(from: Double, to: Double?, isApproximate: Boolean): DisplayAmount {
    val isLarge = (to ?: from) >= 1000
    val displayUnit = when (unit) {
        RecipeUnit.GRAM -> if (isLarge) DisplayUnit.KILOGRAM else DisplayUnit.GRAM
        RecipeUnit.MILLILITER -> if (isLarge) DisplayUnit.LITER else DisplayUnit.MILLILITER
        RecipeUnit.PIECE -> DisplayUnit.PIECE
        RecipeUnit.CLOVE -> DisplayUnit.CLOVE
        RecipeUnit.TEASPOON -> DisplayUnit.TEASPOON
        RecipeUnit.TABLESPOON -> DisplayUnit.TABLESPOON
        RecipeUnit.NONE -> DisplayUnit.NONE
    }
    val divisor = if (displayUnit == DisplayUnit.KILOGRAM || displayUnit == DisplayUnit.LITER) 1000 else 1
    return DisplayAmount(from / divisor, to?.div(divisor), displayUnit, isApproximate)
}

private fun RecipeUnit.roundToMeasure(value: Double): Double {
    val step = when (this) {
        RecipeUnit.GRAM, RecipeUnit.MILLILITER -> when {
            value < 10 -> 0.1
            value < 100 -> 1.0
            value < 1000 -> 5.0
            this == RecipeUnit.GRAM -> 10.0
            else -> 50.0
        }
        RecipeUnit.TEASPOON, RecipeUnit.TABLESPOON -> if (value < 1) 0.25 else 0.5
        // A whole number would be too far off for something as small as 1.6.
        RecipeUnit.PIECE, RecipeUnit.CLOVE, RecipeUnit.NONE -> if (value < 3) 0.1 else 1.0
    }
    // The least that can be measured, so that nothing disappears from a small batch.
    return max(round(value / step), 1.0) * step
}
