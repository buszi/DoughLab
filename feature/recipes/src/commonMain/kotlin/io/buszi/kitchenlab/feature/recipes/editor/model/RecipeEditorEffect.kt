package io.buszi.kitchenlab.feature.recipes.editor.model

/** Something the screen should do once. */
internal sealed interface RecipeEditorEffect {
    data object Close : RecipeEditorEffect

    /** @property entryId null if it is in the title or servings. */
    data class ShowProblem(val entryId: String?) : RecipeEditorEffect

    data object OfferUndo : RecipeEditorEffect

    /** The pasted recipe took the place of something the user had typed. */
    data object OfferUndoPaste : RecipeEditorEffect

    /** A recipe was shared, but this editor holds another one, so it needs an editor of its own. */
    data object OpenShared : RecipeEditorEffect
}
