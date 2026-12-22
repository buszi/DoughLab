package io.buszi.kitchenlab.core.planner.plan.model

import kotlin.time.Instant

/**
 * When a new bake would start and end. The dough's fermentation sets the time in between.
 *
 * @property isStartInPast preparation should have begun already.
 * @property isBakeInPast there is nothing left to do, so baking can't start with this schedule.
 */
data class BakeScheduleUi(
    val startAt: Instant,
    val bakeAt: Instant,
    val isStartInPast: Boolean,
    val isBakeInPast: Boolean,
)
