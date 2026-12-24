package io.buszi.kitchenlab.feature.recipes.editor.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.RecipeChanges

/**
 * What a recipe changed by Gemini would do to the saved one.
 *
 * @property addedTags in the order they are shown, without the new ones the user can still leave out.
 */
internal data class RecipeRevision(
    val changes: RecipeChanges,
    val addedTags: List<RecipeTag> = emptyList(),
    val removedTags: List<RecipeTag> = emptyList(),
) {
    val isEmpty: Boolean get() = changes.isEmpty && addedTags.isEmpty() && removedTags.isEmpty()
}
