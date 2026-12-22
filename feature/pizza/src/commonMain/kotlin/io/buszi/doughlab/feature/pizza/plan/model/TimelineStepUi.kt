package io.buszi.doughlab.feature.pizza.plan.model

import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import kotlin.time.Instant

data class TimelineStepUi(
    val titleKey: String,
    val startAt: Instant,
    val durationMinutes: Int?,
    val temperatureCelsius: Double?,
    val status: PrepTimelineStatus,
)
