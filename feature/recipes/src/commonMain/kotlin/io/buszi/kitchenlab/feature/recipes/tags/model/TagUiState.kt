package io.buszi.kitchenlab.feature.recipes.tags.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag

internal sealed interface TagUiState {
    data object Loading : TagUiState

    /** Deleted. */
    data object Missing : TagUiState

    /**
     * @property recipes all of them, by title.
     * @property allTags to tell which names are taken.
     * @property hasChanges whether leaving would lose something.
     */
    data class Ready(
        val tag: RecipeTag,
        val recipes: List<TagRecipeUi>,
        val allTags: List<RecipeTag>,
        val hasChanges: Boolean = false,
    ) : TagUiState
}
