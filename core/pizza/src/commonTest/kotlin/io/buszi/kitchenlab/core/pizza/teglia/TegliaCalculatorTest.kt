package io.buszi.kitchenlab.core.pizza.teglia

import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** Expected weights are worked out by hand from the baker's percentages, not copied from output. */
class TegliaCalculatorTest {

    @Test
    fun rectangularPan() {
        // 40 × 30 cm × 0.6 g/cm² = 720 g; 720 / (100 + 80 + 2.5 + 2.5 + 0.4)% = 388.35 g of flour
        val result = TegliaCalculator.calculate(TegliaInput(yeastPercentOverride = 0.4))

        assertEquals(388.35, result.total.flourGrams, 0.1)
        assertEquals(310.68, result.total.waterGrams, 0.1)
        assertEquals(9.71, result.total.oilGrams, 0.01)
        assertEquals(9.71, result.total.saltGrams, 0.01)
        assertEquals(1.55, result.total.yeastGrams, 0.01)
        assertEquals(720.0, result.total.totalGrams, 1e-6)
        assertEquals(80.0, result.effectiveHydrationPercent, 1e-6)
        assertNull(result.biga)
    }

    @Test
    fun oneDoughCoversPansOfDifferentSizes() {
        // 40 × 30 × 0.5 = 600 g, 35 × 25 × 0.5 = 437.5 g, π × 16² × 0.5 = 402.12 g
        val pans = listOf(RectangularPan(40.0, 30.0), RectangularPan(35.0, 25.0), RoundPan(32.0))
        val input = TegliaInput(pans = pans, surfaceFactor = 0.5)

        assertEquals(listOf(600.0, 437.5, 402.12), pans.map { (input.doughWeightFor(it) * 100).roundToInt() / 100.0 })
        assertEquals(1439.62, input.doughWeightGrams, 0.01)
        assertEquals(1439.62, TegliaCalculator.calculate(input).total.totalGrams, 0.01)
    }

    @Test
    fun oilIsOptionalAndDoesNotChangeTheWeight() {
        val result = TegliaCalculator.calculate(TegliaInput(oilPercent = 0.0, yeastPercentOverride = 0.4))

        assertEquals(0.0, result.total.oilGrams)
        assertEquals(720.0, result.total.totalGrams, 1e-6)
    }

    @Test
    fun yeastIsInTheRangeOfPublishedRecipes() {
        // Published 24 h fridge recipes use roughly 3-5 g of fresh yeast per kg of flour
        val percent = TegliaCalculator.calculate(TegliaInput(fermentation = FermentationProfile(28.0, 1.0, 3.0, roomCelsius = 21.0))).yeastPercent

        assertEquals(0.4, percent, 0.1)
    }

    @Test
    fun rejectsOutOfRangeInput() {
        assertFailsWith<IllegalArgumentException> { TegliaInput(pans = emptyList()) }
        assertFailsWith<IllegalArgumentException> { TegliaInput(surfaceFactor = 0.8) }
        assertFailsWith<IllegalArgumentException> { TegliaInput(hydrationPercent = 69.0) }
        assertFailsWith<IllegalArgumentException> { TegliaInput(oilPercent = 5.1) }
        assertFailsWith<IllegalArgumentException> { TegliaInput(pans = listOf(RectangularPan(400.0, 30.0))) }
    }
}
