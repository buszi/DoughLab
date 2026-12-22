package io.buszi.kitchenlab.core.pizza.ingredient

import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.teglia.TegliaInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PizzaToppingsTest {

    private fun PizzaConfig.shoppingList() = toDraft("Friday").ingredients.associate { it.nameKey to it.amountGrams }

    @Test
    fun napoletanaStartsAsMargheritasForEveryBall() {
        val draft = PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday")

        assertEquals(List(4) { "margherita" }, draft.toppings.map { it.id })
        assertEquals(
            mapOf(PizzaIngredientKeys.TOMATOES to 300.0, PizzaIngredientKeys.FIOR_DI_LATTE to 320.0, PizzaIngredientKeys.BASIL to 8.0),
            draft.ingredients.associate { it.nameKey to it.amountGrams },
        )
    }

    /** Recipes for a 60 x 40 cm pan: about 300 g of tomatoes and 300-350 g of cheese. */
    @Test
    fun tegliaScalesToppingsWithTheAreaOfEachPan() {
        val pans = listOf(RectangularPan(60.0, 40.0), RectangularPan(40.0, 30.0))
        val config = PizzaConfig(PizzaStyle.TEGLIA, teglia = TegliaInput(pans = pans))

        assertEquals(listOf(4.0, 2.0), config.toppingScales)
        assertEquals(450.0, config.shoppingList().getValue(PizzaIngredientKeys.TOMATOES), 1e-6)
        assertEquals(480.0, config.shoppingList().getValue(PizzaIngredientKeys.FIOR_DI_LATTE), 1e-6)
    }

    @Test
    fun classicsAreDistinctAndHaveAmounts() {
        assertEquals(PizzaToppings.classics.size, PizzaToppings.classics.map { it.id }.toSet().size)
        for (set in PizzaToppings.classics) {
            assertEquals(set.toppings.size, set.toppings.map { it.nameKey }.toSet().size, set.id)
            assertTrue(set.toppings.all { it.grams > 0 }, set.id)
            assertTrue(set.toppings.single { it.nameKey == DoughIngredientKeys.TOPPING_OIL }.isStaple, set.id)
        }
    }

    @Test
    fun keepsChosenToppingsAndFillsInTheRest() {
        val config = PizzaConfig(PizzaStyle.NAPOLETANA)
        val chosen = listOf(PizzaToppings.classics[1], PizzaToppings.classics[2])
        assertEquals(listOf("marinara", "diavola", "margherita", "margherita"), config.toppingsFrom(chosen).map { it.id })
    }
}
