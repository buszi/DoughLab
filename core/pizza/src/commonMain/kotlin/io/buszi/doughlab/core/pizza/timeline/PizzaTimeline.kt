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

    /** Room-temperature time spent as one mass; the rest is the final proof, e.g. 1 h + 3 h. */
    private const val BULK_RISE_SHARE = 0.25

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

    /** Mix, bulk rise, fridge, [divide] and final proof. Phases without time are left out. */
    private fun MutableList<TimelineStage>.addDough(
        fermentation: FermentationProfile,
        divide: TimelineStage,
        finalProofKey: String,
    ) {
        val roomMinutes = (fermentation.roomHours * 60).roundToInt()
        val bulkMinutes = (roomMinutes * BULK_RISE_SHARE).roundToInt()

        add(TimelineStage(PizzaStepKeys.MIX_DOUGH, MIX_DOUGH_MINUTES))
        addTimed(PizzaStepKeys.BULK_RISE, bulkMinutes, fermentation.roomCelsius)
        addTimed(PizzaStepKeys.COLD_FERMENT, (fermentation.coldHours * 60).roundToInt(), fermentation.coldCelsius)
        add(divide)
        addTimed(finalProofKey, roomMinutes - bulkMinutes, fermentation.roomCelsius)
    }

    private fun MutableList<TimelineStage>.addTimed(titleKey: String, minutes: Int, celsius: Double) {
        if (minutes > 0) add(TimelineStage(titleKey, minutes, celsius))
    }
}
