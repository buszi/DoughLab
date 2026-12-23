package io.buszi.kitchenlab.feature.recipes.scaling

/** A change of how much to make. */
internal sealed interface SizeEvent {
    data class StepMainAmount(val isUp: Boolean) : SizeEvent
    data class StepServings(val isUp: Boolean) : SizeEvent

    /** @property amount in the unit the main ingredient is saved in. */
    data class SetMainAmount(val amount: Double) : SizeEvent
    data class SetServings(val servings: Double) : SizeEvent
    data object ShowOriginal : SizeEvent
}
