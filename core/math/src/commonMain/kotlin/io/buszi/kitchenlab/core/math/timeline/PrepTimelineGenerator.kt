package io.buszi.kitchenlab.core.math.timeline

import io.buszi.kitchenlab.core.model.calculation.PrepStep
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

object PrepTimelineGenerator {
    /** Lays [stages] back to back so that the last one ends exactly at [bakeAt]. */
    fun generate(stages: List<TimelineStage>, bakeTitleKey: String, bakeAt: Instant): PrepTimeline {
        val offsets = stages.runningFold(0) { offset, stage -> offset + stage.durationMinutes }
        val steps = stages.mapIndexed { index, stage ->
            PrepStep(
                order = index,
                titleKey = stage.titleKey,
                offsetMinutesFromStart = offsets[index],
                durationMinutes = stage.durationMinutes,
                temperatureCelsius = stage.temperatureCelsius,
            )
        }
        val bake = PrepStep(order = stages.size, titleKey = bakeTitleKey, offsetMinutesFromStart = offsets.last())
        return PrepTimeline(startAt = bakeAt - offsets.last().minutes, steps = steps + bake)
    }
}
