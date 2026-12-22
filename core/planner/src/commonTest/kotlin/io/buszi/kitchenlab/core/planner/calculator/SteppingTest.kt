package io.buszi.kitchenlab.core.planner.calculator

import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import kotlin.test.Test
import kotlin.test.assertEquals

class SteppingTest {

    private val threeDays = FermentationProfile(totalHours = 72.0, firstRiseHours = 2.0, finalRiseHours = 4.0)

    @Test
    fun staysInRangeWithoutDrifting() {
        assertEquals(20, 20.step(1, 1..20))
        assertEquals(3.0, (1..10).fold(2.0) { value, _ -> value.step(0.1, 1.5..3.5) })
        assertEquals(3.5, 3.45.step(0.1, 1.5..3.5))
    }

    @Test
    fun risesAreTakenOutOfTheTotal() {
        assertEquals(66.0, threeDays.coldHours)

        val longer = threeDays.stepFirstRise(0.5).stepFinalRise(1.0)
        assertEquals(72.0, longer.totalHours)
        assertEquals(64.5, longer.coldHours)
    }

    @Test
    fun changingTheTotalOnlyChangesTheFridge() {
        assertEquals(threeDays.copy(totalHours = 48.0), threeDays.withTotalHours(48.0))
        assertEquals(0.0, threeDays.withTotalHours(1.0).coldHours)
    }

    @Test
    fun risesNeitherOutgrowTheTotalNorDisappear() {
        val sameDay = threeDays.withTotalHours(6.0)

        assertEquals(sameDay, sameDay.stepFirstRise(0.5))
        assertEquals(sameDay, sameDay.stepFinalRise(0.5))
        assertEquals(0.5, sameDay.stepFirstRise(-10.0).firstRiseHours)
        assertEquals(0.5, sameDay.stepFinalRise(-10.0).finalRiseHours)
    }
}
