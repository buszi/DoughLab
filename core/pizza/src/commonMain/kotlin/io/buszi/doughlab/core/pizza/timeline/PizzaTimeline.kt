package io.buszi.doughlab.core.pizza.timeline

import io.buszi.doughlab.core.math.timeline.PrepTimeline
import io.buszi.doughlab.core.math.timeline.PrepTimelineGenerator
import io.buszi.doughlab.core.math.timeline.TimelineStage
import io.buszi.doughlab.core.pizza.dough.Biga
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import io.buszi.doughlab.core.pizza.yeast.FermentationProfile
import kotlin.math.roundToInt
import kotlin.time.Instant

object PizzaTimeline {
    private const val MIX_BIGA_MINUTES = 10
    private const val MIX_DOUGH_MINUTES = 20
    private const val SHAPE_MINUTES = 15
    private const val DIVIDE_INTO_PANS_MINUTES = 10

    fun napoletana(input: NapoletanaInput, bakeAt: Instant): PrepTimeline = generate(bakeAt) {
        if (input.prefermentMode == PrefermentMode.BIGA) {
            add(TimelineStage(PizzaStepKeys.MIX_BIGA, MIX_BIGA_MINUTES))
            add(TimelineStage(PizzaStepKeys.RIPEN_BIGA, Biga.RIPENING_HOURS * 60, Biga.RIPENING_CELSIUS))
        }
        addDough(
            fermentation = input.fermentation,
            divide = TimelineStage(PizzaStepKeys.SHAPE_BALLS, SHAPE_MINUTES),
            finalProofKey = PizzaStepKeys.FINAL_PROOF,
        )
    }

    /** The dough rises in one piece and is divided straight into the pans, where it proofs again. */
    fun teglia(input: TegliaInput, bakeAt: Instant): PrepTimeline = generate(bakeAt) {
        addDough(
            fermentation = input.fermentation,
            divide = TimelineStage(PizzaStepKeys.DIVIDE_INTO_PANS, DIVIDE_INTO_PANS_MINUTES),
            finalProofKey = PizzaStepKeys.PAN_PROOF,
        )
    }

    private fun generate(bakeAt: Instant, stages: MutableList<TimelineStage>.() -> Unit): PrepTimeline =
        PrepTimelineGenerator.generate(buildList(stages), PizzaStepKeys.BAKE, bakeAt)

    /**
     * Mix, bulk rise, fridge, [divide] and final proof. Mixing and dividing happen within the first and
     * final rise, so the steps add up to the total time. A fridge phase of no length is left out.
     */
    private fun MutableList<TimelineStage>.addDough(
        fermentation: FermentationProfile,
        divide: TimelineStage,
        finalProofKey: String,
    ) {
        val coldMinutes = minutes(fermentation.coldHours)

        add(TimelineStage(PizzaStepKeys.MIX_DOUGH, MIX_DOUGH_MINUTES))
        add(TimelineStage(PizzaStepKeys.BULK_RISE, minutes(fermentation.firstRiseHours) - MIX_DOUGH_MINUTES, fermentation.roomCelsius))
        if (coldMinutes > 0) add(TimelineStage(PizzaStepKeys.COLD_FERMENT, coldMinutes, fermentation.coldCelsius))
        add(divide)
        add(TimelineStage(finalProofKey, minutes(fermentation.finalRiseHours) - divide.durationMinutes, fermentation.roomCelsius))
    }

    private fun minutes(hours: Double): Int = (hours * 60).roundToInt()
}
