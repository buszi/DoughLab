package io.buszi.kitchenlab.core.math.timeline

/** @property titleKey localization key of the stage's name. */
data class TimelineStage(
    val titleKey: String,
    val durationMinutes: Int,
    val temperatureCelsius: Double? = null,
) {
    init {
        require(durationMinutes > 0) { "Stage $titleKey must last at least a minute, was $durationMinutes" }
    }
}
