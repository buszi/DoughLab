package io.buszi.kitchenlab.feature.recipes.editor

import io.buszi.kitchenlab.core.ui.format.NumberFormat
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry

internal sealed interface RecipeEditorEvent {
    data class ChangeTitle(val title: String) : RecipeEditorEvent
    data class ChangeServings(val servings: String) : RecipeEditorEvent
    data class ChangeDescription(val description: String) : RecipeEditorEvent
    data class ChangeTag(val tagId: String, val isChosen: Boolean) : RecipeEditorEvent

    /** Chooses a pasted tag that isn't one of the user's yet, in the preview or in the editor. */
    data class ChangeNewTag(val name: String, val isChosen: Boolean) : RecipeEditorEvent
    data object AddIngredient : RecipeEditorEvent
    data object AddIngredientHeading : RecipeEditorEvent
    data object AddStep : RecipeEditorEvent
    data object AddStepHeading : RecipeEditorEvent

    /** Replaces the entry with the same id. */
    data class ChangeEntry(val entry: DraftEntry) : RecipeEditorEvent
    data class SetMain(val ingredientId: String, val isMain: Boolean) : RecipeEditorEvent

    /** @property id null to close the open one. */
    data class OpenEntry(val id: String?) : RecipeEditorEvent
    data class MoveEntry(val id: String, val isDown: Boolean) : RecipeEditorEvent
    data class MoveEntryTo(val id: String, val targetId: String) : RecipeEditorEvent
    data class RemoveEntry(val id: String) : RecipeEditorEvent
    data object UndoRemove : RecipeEditorEvent

    /**
     * Shows a preview of the recipe, also in place of the one that is shown already.
     *
     * @property text null if the clipboard is empty.
     */
    data class Paste(val text: String?) : RecipeEditorEvent
    data object ClosePreview : RecipeEditorEvent

    /**
     * Puts the recipe from the preview in the editor.
     *
     * @property format for the numbers in text fields.
     */
    data class ContinueInEditor(val format: NumberFormat) : RecipeEditorEvent
    data object UndoPaste : RecipeEditorEvent

    /** Opens the next pasted entry that should be checked. */
    data object ShowUnclear : RecipeEditorEvent
    data object Save : RecipeEditorEvent
}
