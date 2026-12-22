package io.buszi.kitchenlab.core.focaccia

import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet

/** Classic focaccia toppings, with grams for a 40 x 30 cm pan. */
object FocacciaToppings {
    private const val PAN_AREA_CM2 = 1200.0

    /**
     * Recipes use around two tablespoons of oil for a pan. They don't weigh the rosemary and salt, so those are
     * estimates.
     */
    val classics = listOf(
        ToppingSet(
            "focaccia_classic",
            FocacciaIngredientKeys.CLASSIC,
            listOf(
                Topping(DoughIngredientKeys.TOPPING_OIL, 30.0, isStaple = true),
                Topping(FocacciaIngredientKeys.ROSEMARY, 3.0),
                Topping(FocacciaIngredientKeys.COARSE_SALT, 5.0, isStaple = true),
            ),
        ),
    )

    fun scaleFor(pan: Pan): Double = pan.areaCm2 / PAN_AREA_CM2
}
