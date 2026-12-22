package io.buszi.doughlab.core.pizza.ingredient

import io.buszi.doughlab.core.math.dough.DoughIngredientKeys
import io.buszi.doughlab.core.math.dough.toIngredients
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.ingredient.IngredientRole
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaCalculator
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaCalculator
import io.buszi.doughlab.core.pizza.teglia.TegliaInput

/** Everything to buy and weigh out: the dough, then the toppings of a Margherita. */
object PizzaIngredients {
    /**
     * Per ball. AVPN's 2024 regulations give 60-80 g of tomatoes, 80-100 g of fior di latte, 6-7 g of
     * oil and "some leaves" of basil.
     */
    private val perBall = Toppings(tomatoes = 75.0, fiorDiLatte = 80.0, basil = 2.0, oil = 7.0)

    /** Per cm² of pan. Recipes for a 60 x 40 cm pan use about 300 g of tomatoes and 300-350 g of cheese. */
    private val perSquareCentimeter = Toppings(tomatoes = 0.125, fiorDiLatte = 0.135, basil = 0.003, oil = 0.01)

    fun napoletana(input: NapoletanaInput): List<IngredientItem> =
        NapoletanaCalculator.calculate(input).total.toIngredients() + toppings(perBall, input.ballCount.toDouble())

    fun teglia(input: TegliaInput): List<IngredientItem> =
        TegliaCalculator.calculate(input).total.toIngredients() + toppings(perSquareCentimeter, input.pans.sumOf { it.areaCm2 })

    private fun toppings(unit: Toppings, count: Double): List<IngredientItem> {
        fun item(key: String, grams: Double, role: IngredientRole) =
            IngredientItem(id = key, nameKey = key, amountGrams = grams * count, role = role)

        return listOf(
            item(PizzaIngredientKeys.TOMATOES, unit.tomatoes, IngredientRole.SAUCE),
            item(PizzaIngredientKeys.FIOR_DI_LATTE, unit.fiorDiLatte, IngredientRole.CHEESE),
            item(PizzaIngredientKeys.BASIL, unit.basil, IngredientRole.TOPPING),
            item(DoughIngredientKeys.TOPPING_OIL, unit.oil, IngredientRole.TOPPING),
        )
    }

    /** Grams for one ball or one cm². */
    private class Toppings(val tomatoes: Double, val fiorDiLatte: Double, val basil: Double, val oil: Double)
}
