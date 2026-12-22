package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable
import kotlin.time.Instant

/**
 * @property title the name shown in the app, in the user's language.
 * @property startAt null unless the plan is being baked.
 */
@Serializable
data class PlanStep(
    val title: String,
    val startAt: Instant?,
    val durationMinutes: Int?,
    val temperatureCelsius: Double?,
)
