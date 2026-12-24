package io.buszi.kitchenlab.feature.recipes.cooking.model

import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe

internal sealed interface CookingUiState {
    data object Loading : CookingUiState

    /** There is nothing to cook any more: it was finished or deleted, here or on another screen. */
    data object Closed : CookingUiState

    /**
     * @property steps of all sections, at least one.
     * @property stepIndex which of the [steps] is shown.
     * @property timers all that run, also for another recipe being cooked. Ringing ones are first.
     */
    data class Ready(val scaled: ScaledRecipe, val steps: List<CookingStepUi>, val stepIndex: Int, val timers: List<KitchenTimerUi> = emptyList()) : CookingUiState
}
