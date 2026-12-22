package io.buszi.kitchenlab.core.model.session

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/** @property titleKey localization key, resolved by the planner that made the plan. */
@Serializable
data class SessionStep(
    val titleKey: String,
    val startAt: Instant,
    val temperatureCelsius: Double? = null,
)
