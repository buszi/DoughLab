package io.buszi.kitchenlab.feature.recipes.editor.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.ImportedRecipe

/**
 * @property problems empty until the user tries to save.
 * @property preview what was read from the pasted text, if the user is looking at it now.
 * @property previewTags the tags in [preview].
 * @property ownTags all tags the user has added.
 */
internal data class RecipeEditorUiState(
    val isNew: Boolean,
    val draft: RecipeDraft = RecipeDraft(),
    val problems: DraftProblems = DraftProblems(),
    val preview: ImportedRecipe? = null,
    val previewTags: PastedTags = PastedTags(),
    val ownTags: List<RecipeTag.Own> = emptyList(),
)
