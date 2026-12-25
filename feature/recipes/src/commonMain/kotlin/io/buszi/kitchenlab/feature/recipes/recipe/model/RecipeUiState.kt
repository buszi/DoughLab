package io.buszi.kitchenlab.feature.recipes.recipe.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.feature.recipes.planning.model.NewPlanUi

internal sealed interface RecipeUiState {
    data object Loading : RecipeUiState

    /** Deleted, or can't be read. */
    data object Missing : RecipeUiState

    /**
     * @property recipe in its original size. It is a template, so it is scaled only while planning.
     * @property newPlan what the user has chosen so far, or null if they aren't planning the recipe.
     * @property tags in the order they are shown.
     * @property lastResult how it turned out the last time, or null if it never got a result.
     * @property photoPath its picture, or null.
     */
    data class Ready(
        val recipe: Recipe,
        val newPlan: NewPlanUi? = null,
        val tags: List<RecipeTag> = emptyList(),
        val lastResult: LastResultUi? = null,
        val photoPath: String? = null,
    ) : RecipeUiState
}
