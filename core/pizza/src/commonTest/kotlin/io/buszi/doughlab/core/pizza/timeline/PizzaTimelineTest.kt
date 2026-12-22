package io.buszi.doughlab.core.pizza.timeline

import io.buszi.doughlab.core.math.timeline.PrepTimeline
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.pizza.yeast.FermentationProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant

class PizzaTimelineTest {

    private val bakeAt = Instant.parse("2026-12-26T19:00:00Z")

    private fun PrepTimeline.schedule() = steps.map { it.titleKey to startOf(it).toString() }

    @Test
    fun directDoughWithFridge() {
        assertEquals(
            listOf(
                PizzaStepKeys.MIX_DOUGH to "2026-12-25T14:25:00Z",
                PizzaStepKeys.BULK_RISE to "2026-12-25T14:45:00Z",
                PizzaStepKeys.COLD_FERMENT to "2026-12-25T15:45:00Z",
                PizzaStepKeys.SHAPE_BALLS to "2026-12-26T15:45:00Z",
                PizzaStepKeys.FINAL_PROOF to "2026-12-26T16:00:00Z",
                PizzaStepKeys.BAKE to "2026-12-26T19:00:00Z",
            ),
            PizzaTimeline.napoletana(NapoletanaInput(), bakeAt).schedule(),
        )
    }

    @Test
    fun bigaRipensOvernightThenRisesTheSameDay() {
        assertEquals(
            listOf(
                PizzaStepKeys.MIX_BIGA to "2026-12-25T22:15:00Z",
                PizzaStepKeys.RIPEN_BIGA to "2026-12-25T22:25:00Z",
                PizzaStepKeys.MIX_DOUGH to "2026-12-26T14:25:00Z",
                PizzaStepKeys.BULK_RISE to "2026-12-26T14:45:00Z",
                PizzaStepKeys.SHAPE_BALLS to "2026-12-26T15:45:00Z",
                PizzaStepKeys.FINAL_PROOF to "2026-12-26T16:00:00Z",
                PizzaStepKeys.BAKE to "2026-12-26T19:00:00Z",
            ),
            PizzaTimeline.napoletana(NapoletanaInput(prefermentMode = PrefermentMode.BIGA), bakeAt).schedule(),
        )
    }

    @Test
    fun tegliaRisesInOnePieceAndIsDividedIntoPans() {
        assertEquals(
            listOf(
                PizzaStepKeys.MIX_DOUGH to "2026-12-25T14:30:00Z",
                PizzaStepKeys.BULK_RISE to "2026-12-25T14:50:00Z",
                PizzaStepKeys.COLD_FERMENT to "2026-12-25T15:50:00Z",
                PizzaStepKeys.DIVIDE_INTO_PANS to "2026-12-26T15:50:00Z",
                PizzaStepKeys.PAN_PROOF to "2026-12-26T16:00:00Z",
                PizzaStepKeys.BAKE to "2026-12-26T19:00:00Z",
            ),
            PizzaTimeline.teglia(TegliaInput(), bakeAt).schedule(),
        )
    }

    @Test
    fun fridgeOnlyDoughSkipsRoomTemperaturePhases() {
        val input = NapoletanaInput(fermentation = FermentationProfile(0.0, 21.0, 48.0, 4.0))

        assertEquals(
            listOf(PizzaStepKeys.MIX_DOUGH, PizzaStepKeys.COLD_FERMENT, PizzaStepKeys.SHAPE_BALLS, PizzaStepKeys.BAKE),
            PizzaTimeline.napoletana(input, bakeAt).steps.map { it.titleKey },
        )
    }

    @Test
    fun stepsAreContiguousAndKeepTheWholeFermentation() {
        for (mode in PrefermentMode.entries) for (room in listOf(1.0, 1.7, 5.5, 8.0)) for (cold in listOf(0.0, 23.3, 72.0)) {
            val input = NapoletanaInput(prefermentMode = mode, fermentation = FermentationProfile(room, 21.0, cold, 4.0))
            val timeline = PizzaTimeline.napoletana(input, bakeAt)

            for ((step, next) in timeline.steps.zipWithNext()) {
                assertTrue(timeline.startOf(step) < timeline.startOf(next), "$input")
                assertEquals(next.offsetMinutesFromStart, step.offsetMinutesFromStart + step.durationMinutes!!, "$input")
            }
            val rising = setOf(PizzaStepKeys.BULK_RISE, PizzaStepKeys.COLD_FERMENT, PizzaStepKeys.FINAL_PROOF)
            val minutes = timeline.steps.filter { it.titleKey in rising }.sumOf { it.durationMinutes!! }
            assertEquals((room + cold) * 60, minutes.toDouble(), 1.0, "$input")
            assertEquals(bakeAt, timeline.bakeAt, "$input")
        }
    }
}
