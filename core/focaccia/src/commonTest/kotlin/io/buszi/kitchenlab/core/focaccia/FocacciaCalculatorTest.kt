package io.buszi.kitchenlab.core.focaccia

import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class FocacciaCalculatorTest {

    private fun yeastPercent(totalHours: Double) =
        FocacciaInput().run { copy(fermentation = fermentation.copy(totalHours = totalHours)) }
            .let { FocacciaCalculator.calculate(it).yeastPercent }

    @Test
    fun matchesARecipeForOnePan() {
        // Bonci's dough: 500 g flour, 400 g water, 20 g oil, 10 g salt and 2 g fresh yeast.
        val recipe = FocacciaInput(surfaceFactor = 932.0 / 1200, yeastPercentOverride = 0.4)
        val total = FocacciaCalculator.calculate(recipe).total
        assertEquals(500.0, total.flourGrams, 0.01)
        assertEquals(400.0, total.waterGrams, 0.01)
        assertEquals(20.0, total.oilGrams, 0.01)
        assertEquals(10.0, total.saltGrams, 0.01)
        assertEquals(2.0, total.yeastGrams, 0.01)
    }

    @Test
    fun yeastIsCloseToRecipesAndDropsWithTime() {
        // Recipes use 1-2 g for 500 g of flour and 24-48 h in the fridge. At 24 °C it can be a little less.
        assertTrue(yeastPercent(24.0) in 0.2..0.4, "${yeastPercent(24.0)}")
        assertTrue(yeastPercent(48.0) in 0.15..0.3, "${yeastPercent(48.0)}")
        assertTrue(yeastPercent(72.0) < yeastPercent(48.0))
    }

    @Test
    fun fillsDifferentPansFromOneDoughAtFullHydration() {
        val input = FocacciaInput(pans = listOf(RectangularPan(40.0, 30.0), RoundPan(28.0)), hydrationPercent = 100.0)
        val total = FocacciaCalculator.calculate(input).total
        // (40 × 30 + π × 14²) × 0.8
        assertEquals(1452.6, total.totalGrams, 0.01)
        assertEquals(total.flourGrams, total.waterGrams, 0.01)
    }

    @Test
    fun rejectsValuesOutOfRange() {
        assertFailsWith<IllegalArgumentException> { FocacciaInput(hydrationPercent = 101.0) }
        assertFailsWith<IllegalArgumentException> { FocacciaInput(pans = emptyList()) }
        assertFailsWith<IllegalArgumentException> { FocacciaInput(surfaceFactor = 2.0) }
    }
}
