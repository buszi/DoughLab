package io.buszi.kitchenlab.feature.recipes.editor.model

/** @property problems empty until the user tries to save. */
internal data class RecipeEditorUiState(
    val isNew: Boolean,
    val draft: RecipeDraft = RecipeDraft(),
    val problems: DraftProblems = DraftProblems(),
)
