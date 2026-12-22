package io.buszi.kitchenlab.core.math.yeast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class YeastEstimatorTest {

    private fun percent(total: Double, first: Double, final: Double, room: Double, fridge: Double = 4.0) =
        YeastEstimator.freshYeastPercent(FermentationProfile(total, first, final, room, fridge), hydrationPercent = 65.0, saltPercent = 2.8)

    @Test
    fun matchesThePublishedExamples() {
        // "At 20 °C about 2 g per kg for 8 hours and about 0.5 g for 24", with 62% water and 50 g/l of salt
        fun published(hours: Double) = YeastEstimator.freshYeastPercent(
            FermentationProfile(hours, hours / 2, hours / 2, roomCelsius = 20.0),
            hydrationPercent = 62.0,
            saltPercent = 3.1,
        )
        assertEquals(0.2, published(8.0), 0.01)
        assertEquals(0.05, published(24.0), 0.006)
    }

    @Test
    fun threeDayDoughByHand() {
        // 6 h + 66 h / 10 = 12.6 h. 2250 × 1.2154 / (64.14 × 24^2.5 × 12.6^1.2) = 0.72 g per kg
        assertEquals(0.0722, percent(72.0, 2.0, 4.0, room = 24.0), 1e-4)
        assertEquals(0.1009, percent(72.0, 2.0, 4.0, room = 21.0), 1e-4)
    }

    @Test
    fun oilNeedsMoreYeastAndVeryWetDoughDoesNot() {
        val fermentation = FermentationProfile(24.0, 2.0, 4.0)
        fun wet(hydration: Double, oil: Double = 0.0) =
            YeastEstimator.freshYeastPercent(fermentation, hydration, saltPercent = 0.0, oilPercent = oil)

        assertEquals(wet(70.0), wet(90.0), 1e-9)
        // 2.4% oil in 80% water is 30 g/l, which adds 30 / 300
        assertEquals(wet(80.0) * 1.1, wet(80.0, oil = 2.4), 1e-9)
    }

    @Test
    fun needsLessYeastForLongerOrWarmerFermentation() {
        assertTrue(percent(48.0, 2.0, 4.0, room = 22.0) < percent(24.0, 2.0, 4.0, room = 22.0))
        assertTrue(percent(24.0, 2.0, 6.0, room = 22.0) < percent(24.0, 2.0, 4.0, room = 22.0))
        assertTrue(percent(24.0, 2.0, 4.0, room = 25.0) < percent(24.0, 2.0, 4.0, room = 20.0))
        assertTrue(percent(48.0, 2.0, 4.0, room = 22.0, fridge = 8.0) < percent(48.0, 2.0, 4.0, room = 22.0, fridge = 2.0))
    }

    @Test
    fun staysInUsableRange() {
        assertEquals(3.0, percent(1.0, 0.5, 0.5, room = 12.0), 1e-9)
        assertEquals(0.01, percent(120.0, 60.0, 60.0, room = 35.0), 1e-9)
    }

    @Test
    fun rejectsImpossibleProfiles() {
        assertFailsWith<IllegalArgumentException> { FermentationProfile(0.5, 0.5, 0.5) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(24.0, 0.0, 4.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(24.0, 2.0, 4.0, roomCelsius = 60.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(24.0, 2.0, 4.0, coldCelsius = 20.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(24.0, Double.NaN, 4.0) }
    }
}
