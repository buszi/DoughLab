package io.buszi.doughlab.core.pizza.timeline

import io.buszi.doughlab.core.math.timeline.PrepTimeline
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.pizza.yeast.FermentationProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class PizzaTimelineTest {

    private val bakeAt = Instant.parse("2026-12-26T19:00:00Z")

    private fun PrepTimeline.schedule() = steps.map { it.titleKey to startOf(it).toString() }

    @Test
    fun directDoughWithFridge() {
        assertEquals(
            listOf(
                PizzaStepKeys.MIX_DOUGH to "2026-12-25T19:00:00Z",
                PizzaStepKeys.BULK_RISE to "2026-12-25T19:20:00Z",
                PizzaStepKeys.COLD_FERMENT to "2026-12-25T21:00:00Z",
                PizzaStepKeys.SHAPE_BALLS to "2026-12-26T15:00:00Z",
                PizzaStepKeys.FINAL_PROOF to "2026-12-26T15:15:00Z",
                PizzaStepKeys.BAKE to "2026-12-26T19:00:00Z",
            ),
            PizzaTimeline.napoletana(NapoletanaInput(), bakeAt).schedule(),
        )
    }

    @Test
    fun bigaRipensOvernightThenRisesTheSameDay() {
        assertEquals(
            listOf(
                PizzaStepKeys.MIX_BIGA to "2026-12-25T22:50:00Z",
                PizzaStepKeys.RIPEN_BIGA to "2026-12-25T23:00:00Z",
                PizzaStepKeys.MIX_DOUGH to "2026-12-26T15:00:00Z",
                PizzaStepKeys.BULK_RISE to "2026-12-26T15:20:00Z",
                PizzaStepKeys.SHAPE_BALLS to "2026-12-26T16:00:00Z",
                PizzaStepKeys.FINAL_PROOF to "2026-12-26T16:15:00Z",
                PizzaStepKeys.BAKE to "2026-12-26T19:00:00Z",
            ),
            PizzaTimeline.napoletana(NapoletanaInput(prefermentMode = PrefermentMode.BIGA), bakeAt).schedule(),
        )
    }

    @Test
    fun tegliaRisesInOnePieceAndIsDividedIntoPans() {
        assertEquals(
            listOf(
                PizzaStepKeys.MIX_DOUGH to "2026-12-25T19:00:00Z",
                PizzaStepKeys.BULK_RISE to "2026-12-25T19:20:00Z",
                PizzaStepKeys.COLD_FERMENT to "2026-12-25T21:00:00Z",
                PizzaStepKeys.DIVIDE_INTO_PANS to "2026-12-26T15:00:00Z",
                PizzaStepKeys.PAN_PROOF to "2026-12-26T15:10:00Z",
                PizzaStepKeys.BAKE to "2026-12-26T19:00:00Z",
            ),
            PizzaTimeline.teglia(TegliaInput(), bakeAt).schedule(),
        )
    }

    @Test
    fun doughStepsAreContiguousAndAddUpToTheTotal() {
        for (first in listOf(0.5, 2.0)) for (final in listOf(0.5, 4.5)) for (cold in listOf(0.0, 23.5, 66.0)) {
            val fermentation = FermentationProfile(first + final + cold, first, final)
            val timeline = PizzaTimeline.napoletana(NapoletanaInput(fermentation = fermentation), bakeAt)

            for ((step, next) in timeline.steps.zipWithNext()) {
                assertEquals(next.offsetMinutesFromStart, step.offsetMinutesFromStart + step.durationMinutes!!, "$fermentation")
            }
            assertEquals(fermentation.totalHours.hours, timeline.bakeAt - timeline.startAt, "$fermentation")
            assertEquals(cold > 0, timeline.steps.any { it.titleKey == PizzaStepKeys.COLD_FERMENT }, "$fermentation")
        }
    }
}
