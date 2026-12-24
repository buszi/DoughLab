package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.ui.component.PrepTimelineStatus
import kotlin.time.Instant

/**
 * @property offsetMinutes counted from the first step.
 * @property startAt null while the plan isn't being baked.
 * @property progress how much of the step is over, from 0 to 1. Null unless it is active.
 */
data class TimelineStepUi(
    val titleKey: String,
    val offsetMinutes: Int,
    val startAt: Instant?,
    val durationMinutes: Int?,
    val temperatureCelsius: Double?,
    val status: PrepTimelineStatus,
    val progress: Float? = null,
)
