package io.buszi.doughlab.core.pizza.ingredient

import io.buszi.doughlab.core.math.dough.DoughIngredientKeys
import io.buszi.doughlab.core.math.pan.RectangularPan
import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PizzaIngredientsTest {

    private fun List<IngredientItem>.grams(key: String) = single { it.nameKey == key }.amountGrams

    @Test
    fun napoletanaHasFourDoughIngredientsAndFourToppings() {
        val items = PizzaIngredients.napoletana(NapoletanaInput(yeastPercentOverride = 0.2))

        assertEquals(8, items.size)
        assertEquals(1040.0, items.take(4).sumOf { it.amountGrams }, 1e-6)
        for ((expected, item) in listOf(100.0, 65.0, 2.8, 0.2) zip items) {
            assertEquals(expected, item.bakersPercentage!!, 1e-9, item.nameKey)
        }
        assertEquals(300.0, items.grams(PizzaIngredientKeys.TOMATOES), 1e-6)
        assertEquals(320.0, items.grams(PizzaIngredientKeys.FIOR_DI_LATTE), 1e-6)
        assertNull(items.last().bakersPercentage)
    }

    @Test
    fun tegliaScalesToppingsWithTheAreaOfAllPans() {
        val pans = listOf(RectangularPan(60.0, 40.0), RectangularPan(40.0, 30.0))
        val items = PizzaIngredients.teglia(TegliaInput(pans = pans))

        assertEquals(9, items.size)
        assertEquals(450.0, items.grams(PizzaIngredientKeys.TOMATOES), 1e-6)
        assertEquals(486.0, items.grams(PizzaIngredientKeys.FIOR_DI_LATTE), 1e-6)
    }

    @Test
    fun leavesOutDoughOilWhenThereIsNone() {
        val keys = PizzaIngredients.teglia(TegliaInput(oilPercent = 0.0)).map { it.nameKey }

        assertEquals(false, DoughIngredientKeys.DOUGH_OIL in keys)
        assertEquals(keys.size, keys.toSet().size)
    }
}
