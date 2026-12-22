package io.buszi.doughlab.core.focaccia

import io.buszi.doughlab.core.math.dough.DoughIngredientKeys
import io.buszi.doughlab.core.math.dough.toIngredients
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole

/** Everything to weigh out: the dough, then oil, rosemary and coarse salt for the top. */
object FocacciaIngredients {
    /**
     * Per cm² of pan: 30 g for a 40 x 30 cm pan. Recipes use around two tablespoons for a pan. They
     * don't weigh the rosemary and salt, so those are estimates.
     */
    private const val OIL = 0.025
    private const val ROSEMARY = 0.0025
    private const val COARSE_SALT = 0.004

    fun of(input: FocacciaInput): List<IngredientItem> {
        val area = input.pans.sumOf { it.areaCm2 }
        fun topping(key: String, gramsPerCm2: Double) =
            IngredientItem(id = key, nameKey = key, amountGrams = gramsPerCm2 * area, role = IngredientRole.TOPPING)

        return FocacciaCalculator.calculate(input).total.toIngredients() + listOf(
            topping(DoughIngredientKeys.TOPPING_OIL, OIL),
            topping(FocacciaIngredientKeys.ROSEMARY, ROSEMARY),
            topping(FocacciaIngredientKeys.COARSE_SALT, COARSE_SALT),
        )
    }
}
