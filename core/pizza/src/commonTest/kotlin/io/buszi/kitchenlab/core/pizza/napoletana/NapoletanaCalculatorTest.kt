package io.buszi.kitchenlab.core.pizza.napoletana

import io.buszi.kitchenlab.core.math.dough.DoughPortion
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Expected weights are worked out by hand from the baker's percentages, not copied from output. */
class NapoletanaCalculatorTest {

    private fun assertPortion(flour: Double, water: Double, salt: Double, yeast: Double, actual: DoughPortion) {
        assertEquals(flour, actual.flourGrams, 0.1, "flour")
        assertEquals(water, actual.waterGrams, 0.1, "water")
        assertEquals(salt, actual.saltGrams, 0.1, "salt")
        assertEquals(yeast, actual.yeastGrams, 0.01, "yeast")
    }

    @Test
    fun directDough() {
        // 1040 g / (100 + 65 + 2.8 + 0.2)% = 619.05 g of flour
        val result = NapoletanaCalculator.calculate(NapoletanaInput(yeastPercentOverride = 0.2))

        assertPortion(619.05, 402.38, 17.33, 1.238, result.total)
        assertEquals(1040.0, result.total.totalGrams, 1e-6)
        assertEquals(65.0, result.effectiveHydrationPercent, 1e-6)
        assertNull(result.biga)
        assertEquals(result.total, result.finalDough)
    }

    @Test
    fun matchesAvpnRecipeForOneLitreOfWater() {
        // AVPN 2008 example for 8 h at 23 °C: 1 l water, 50 g salt, 1.5 g fresh yeast, with 1.7 kg of
        // flour from the allowed 1.6-1.8 kg. That is 2751.5 g of dough, or 11 balls of about 250 g.
        val flour = 1700.0
        val result = NapoletanaCalculator.calculate(
            NapoletanaInput(
                ballCount = 11,
                ballWeightGrams = 250,
                hydrationPercent = 1000.0 / flour * 100,
                saltPercent = 50.0 / flour * 100,
                yeastPercentOverride = 1.5 / flour * 100,
            ),
        )
        val scale = 2750.0 / 2751.5

        assertPortion(1700 * scale, 1000 * scale, 50 * scale, 1.5 * scale, result.total)
    }

    @Test
    fun bigaUsesGiorilliRatios() {
        // 1% yeast on half the flour is 0.5% overall: 1040 g / 168.3% = 617.94 g of flour
        val result = NapoletanaCalculator.calculate(
            NapoletanaInput(prefermentMode = PrefermentMode.BIGA, bigaFlourPercent = 50.0),
        )

        assertPortion(308.97, 135.95, 0.0, 3.090, assertNotNull(result.biga))
        assertPortion(308.97, 265.71, 17.30, 0.0, result.finalDough)
        assertPortion(617.94, 401.66, 17.30, 3.090, result.total)
        assertEquals(0.5, result.yeastPercent, 1e-9)
    }

    @Test
    fun bigaTakesAllTheFlourByDefault() {
        // 1040 g / 168.8% = 616.11 g of flour, water left is 65% - 44% = 21%
        val result = NapoletanaCalculator.calculate(
            NapoletanaInput(prefermentMode = PrefermentMode.BIGA),
        )

        assertPortion(616.11, 271.09, 0.0, 6.161, assertNotNull(result.biga))
        assertPortion(0.0, 129.38, 17.25, 0.0, result.finalDough)
    }

    @Test
    fun yeastOverrideIsRelativeToTheFlourItIsMixedWith() {
        val direct = NapoletanaCalculator.calculate(NapoletanaInput(yeastPercentOverride = 0.6))
        val biga = NapoletanaCalculator.calculate(
            NapoletanaInput(prefermentMode = PrefermentMode.BIGA, bigaFlourPercent = 50.0, yeastPercentOverride = 0.6),
        )

        assertEquals(0.6, direct.yeastPercent, 1e-9)
        assertEquals(0.3, biga.yeastPercent, 1e-9)
    }

    @Test
    fun yeastMatchesARecipeThatWorked() {
        // Baked at home: 1 kg of flour, 72 h with 2 h + 4 h at room temperature, about 0.7 g of fresh yeast
        val input = NapoletanaInput(
            ballCount = 6,
            ballWeightGrams = 280,
            fermentation = FermentationProfile(totalHours = 72.0, firstRiseHours = 2.0, finalRiseHours = 4.0),
        )

        assertEquals(0.72, NapoletanaCalculator.calculate(input).total.yeastGrams, 0.01)
    }

    @Test
    fun everyCombinationAddsUpAndKeepsItsHydration() {
        for (mode in PrefermentMode.entries) for (hydration in 55..75) for (share in 20..100 step 5) {
            val input = NapoletanaInput(
                hydrationPercent = hydration.toDouble(),
                prefermentMode = mode,
                bigaFlourPercent = share.toDouble(),
            )
            val result = NapoletanaCalculator.calculate(input)
            val parts = listOfNotNull(result.biga, result.finalDough)

            assertEquals(1040.0, result.total.totalGrams, 1e-6, "$input")
            assertEquals(1040.0, parts.sumOf { it.totalGrams }, 1e-6, "$input")
            assertEquals(hydration.toDouble(), result.effectiveHydrationPercent, 1e-6, "$input")
            assertTrue(parts.all { minOf(it.flourGrams, it.waterGrams, it.saltGrams, it.yeastGrams) >= 0 }, "$input")
        }
    }

    @Test
    fun rejectsOutOfRangeInput() {
        assertFailsWith<IllegalArgumentException> { NapoletanaInput(ballCount = 0) }
        assertFailsWith<IllegalArgumentException> { NapoletanaInput(ballWeightGrams = 351) }
        assertFailsWith<IllegalArgumentException> { NapoletanaInput(hydrationPercent = 54.9) }
        assertFailsWith<IllegalArgumentException> { NapoletanaInput(saltPercent = 3.6) }
        assertFailsWith<IllegalArgumentException> { NapoletanaInput(bigaFlourPercent = 19.0) }
        assertFailsWith<IllegalArgumentException> { NapoletanaInput(yeastPercentOverride = -0.1) }
    }
}
