package io.buszi.doughlab.core.pizza.yeast

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class YeastEstimatorTest {

    private fun room(hours: Double, celsius: Double) =
        YeastEstimator.freshYeastPercent(FermentationProfile(hours, celsius, 0.0, 4.0))

    private fun cold(hours: Double, celsius: Double) =
        YeastEstimator.freshYeastPercent(FermentationProfile(0.0, 21.0, hours, celsius))

    private fun assertClose(expected: Double, actual: Double, tolerance: Double, message: String) =
        assertTrue(actual in expected * (1 - tolerance)..expected * (1 + tolerance), "$message: expected ~$expected, was $actual")

    @Test
    fun matchesCraigsAnchor() {
        // 0.048% instant yeast, tripled for fresh, after 12 h at 70 °F
        assertEquals(0.144, room(12.0, 21.1111), 1e-9)
    }

    @Test
    fun matchesCraigsChartInTheFridge() {
        // Chart: 0.64% and 0.20% instant yeast at 4 °C
        assertClose(0.64 * 3, cold(24.0, 4.0), 0.05, "24 h at 4 °C")
        assertClose(0.20 * 3, cold(48.0, 4.0), 0.05, "48 h at 4 °C")
    }

    @Test
    fun matchesWeekendBakeryTableForSameDayDough() {
        // Instant yeast % for 8 h, weekendbakery.com 24h dough table
        val table = mapOf(20.0 to 0.128, 21.0 to 0.096, 22.0 to 0.080, 23.0 to 0.064, 24.0 to 0.056, 25.0 to 0.048)
        for ((celsius, instant) in table) assertClose(instant * 3, room(8.0, celsius), 0.13, "8 h at $celsius °C")
    }

    @Test
    fun needsLessYeastForLongerOrWarmerFermentation() {
        assertTrue(room(16.0, 20.0) < room(9.0, 20.0))
        assertTrue(room(12.0, 25.0) < room(12.0, 20.0))
        assertTrue(cold(48.0, 8.0) < cold(48.0, 2.0))
        assertTrue(YeastEstimator.freshYeastPercent(FermentationProfile(12.0, 20.0, 24.0, 4.0)) < room(12.0, 20.0))
    }

    @Test
    fun clampsExtremeSchedules() {
        assertEquals(3.0, room(1.0, 12.0), 1e-9)
        assertEquals(0.01, room(48.0, 35.0), 1e-9)
    }

    @Test
    fun rejectsImpossibleProfiles() {
        assertFailsWith<IllegalArgumentException> { FermentationProfile(0.0, 21.0, 0.0, 4.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(-1.0, 21.0, 24.0, 4.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(4.0, 60.0, 24.0, 4.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(4.0, 21.0, 24.0, 20.0) }
        assertFailsWith<IllegalArgumentException> { FermentationProfile(Double.NaN, 21.0, 24.0, 4.0) }
    }
}
