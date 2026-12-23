package io.buszi.kitchenlab.feature.recipes.recipe.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.Recipe

internal sealed interface RecipeUiState {
    data object Loading : RecipeUiState

    /** Deleted, or can't be read. */
    data object Missing : RecipeUiState

    /**
     * @property recipe in its original size. It is a template, so it is scaled only while planning.
     * @property newPlan what the user has chosen so far, or null if they aren't planning the recipe.
     * @property tags in the order they are shown.
     */
    data class Ready(val recipe: Recipe, val newPlan: NewPlanUi? = null, val tags: List<RecipeTag> = emptyList()) : RecipeUiState
}
