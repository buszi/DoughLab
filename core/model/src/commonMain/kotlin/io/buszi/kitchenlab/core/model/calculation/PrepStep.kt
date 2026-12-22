package io.buszi.kitchenlab.core.model.calculation

import kotlinx.serialization.Serializable

@Serializable
data class PrepStep(
    val order: Int,
    val titleKey: String,
    val offsetMinutesFromStart: Int,
    val durationMinutes: Int? = null,
    val temperatureCelsius: Double? = null,
)
