package io.buszi.kitchenlab.feature.recipes.planned.model

import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import kotlin.time.Instant

internal sealed interface PlannedRecipeUiState {
    data object Loading : PlannedRecipeUiState

    /** Finished or deleted. */
    data object Closed : PlannedRecipeUiState

    /** It can only be deleted. */
    data class Unreadable(val title: String) : PlannedRecipeUiState

    /** @property tickedIds ingredients that are ready. */
    data class Ready(val scaled: ScaledRecipe, val plannedFor: Instant, val tickedIds: Set<String>) : PlannedRecipeUiState
}
