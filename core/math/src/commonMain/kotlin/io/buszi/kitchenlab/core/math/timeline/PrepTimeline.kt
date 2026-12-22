package io.buszi.kitchenlab.core.math.timeline

import io.buszi.kitchenlab.core.model.calculation.PrepStep
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** Steps in chronological order. The last one is the bake, which has no duration. */
data class PrepTimeline(val startAt: Instant, val steps: List<PrepStep>) {
    val bakeAt: Instant get() = startOf(steps.last())

    fun startOf(step: PrepStep): Instant = startAt + step.offsetMinutesFromStart.minutes
}
