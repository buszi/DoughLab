package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.timeline.PrepTimelineGenerator
import io.buszi.kitchenlab.core.math.timeline.TimelineStage
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import kotlin.math.roundToInt
import kotlin.time.Instant

/** Mix, first rise, fridge, divide, final rise and bake. */
object DoughTimeline {
    private const val MIX_BIGA_MINUTES = 10
    private const val MIX_DOUGH_MINUTES = 20
    private const val SHAPE_BALLS_MINUTES = 15
    private const val DIVIDE_INTO_PANS_MINUTES = 10

    /** @param withBiga a biga is mixed and ripens before [fermentation] starts. */
    fun balls(fermentation: FermentationProfile, withBiga: Boolean, bakeAt: Instant): PrepTimeline = generate(bakeAt) {
        if (withBiga) {
            add(TimelineStage(DoughStepKeys.MIX_BIGA, MIX_BIGA_MINUTES))
            add(TimelineStage(DoughStepKeys.RIPEN_BIGA, Biga.RIPENING_HOURS * 60, Biga.RIPENING_CELSIUS))
        }
        addDough(fermentation, TimelineStage(DoughStepKeys.SHAPE_BALLS, SHAPE_BALLS_MINUTES), DoughStepKeys.FINAL_PROOF)
    }

    /** The dough rises in one piece and is divided straight into the pans, where it proofs again. */
    fun pans(fermentation: FermentationProfile, bakeAt: Instant): PrepTimeline = generate(bakeAt) {
        addDough(fermentation, TimelineStage(DoughStepKeys.DIVIDE_INTO_PANS, DIVIDE_INTO_PANS_MINUTES), DoughStepKeys.PAN_PROOF)
    }

    private fun generate(bakeAt: Instant, stages: MutableList<TimelineStage>.() -> Unit): PrepTimeline =
        PrepTimelineGenerator.generate(buildList(stages), DoughStepKeys.BAKE, bakeAt)

    /**
     * Mixing and dividing happen within the first and final rise, so the steps add up to the total time.
     * A fridge phase of no length is left out.
     */
    private fun MutableList<TimelineStage>.addDough(
        fermentation: FermentationProfile,
        divide: TimelineStage,
        finalProofKey: String,
    ) {
        val coldMinutes = minutes(fermentation.coldHours)

        add(TimelineStage(DoughStepKeys.MIX_DOUGH, MIX_DOUGH_MINUTES))
        add(TimelineStage(DoughStepKeys.BULK_RISE, minutes(fermentation.firstRiseHours) - MIX_DOUGH_MINUTES, fermentation.roomCelsius))
        if (coldMinutes > 0) add(TimelineStage(DoughStepKeys.COLD_FERMENT, coldMinutes, fermentation.coldCelsius))
        add(divide)
        add(TimelineStage(finalProofKey, minutes(fermentation.finalRiseHours) - divide.durationMinutes, fermentation.roomCelsius))
    }

    private fun minutes(hours: Double): Int = (hours * 60).roundToInt()
}
