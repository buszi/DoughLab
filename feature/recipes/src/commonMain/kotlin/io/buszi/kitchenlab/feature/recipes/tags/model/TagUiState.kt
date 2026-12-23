package io.buszi.kitchenlab.feature.recipes.tags.model

import io.buszi.kitchenlab.core.ai.tagging.TagCheck
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.database.repository.RecipeTag

internal sealed interface TagUiState {
    data object Loading : TagUiState

    /** Deleted. */
    data object Missing : TagUiState

    /**
     * @property recipes all of them by title, or after a check by how well they fit.
     * @property allTags to tell which names are taken.
     * @property hasChanges whether leaving would lose something.
     * @property check how far it has got, if one is running.
     * @property method how the recipes were checked, or null if they weren't.
     */
    data class Ready(
        val tag: RecipeTag,
        val recipes: List<TagRecipeUi>,
        val allTags: List<RecipeTag>,
        val hasChanges: Boolean = false,
        val check: TagCheck? = null,
        val method: TagCheckMethod? = null,
    ) : TagUiState
}
