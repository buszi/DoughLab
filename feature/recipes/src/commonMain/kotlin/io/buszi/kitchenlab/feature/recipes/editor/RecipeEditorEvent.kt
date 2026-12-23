package io.buszi.kitchenlab.feature.recipes.editor

import io.buszi.kitchenlab.core.ui.format.NumberFormat
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry

internal sealed interface RecipeEditorEvent {
    data class ChangeTitle(val title: String) : RecipeEditorEvent
    data class ChangeServings(val servings: String) : RecipeEditorEvent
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
     * @property text null if the clipboard is empty.
     * @property format for the numbers in text fields.
     */
    data class Paste(val text: String?, val format: NumberFormat) : RecipeEditorEvent
    data object UndoPaste : RecipeEditorEvent

    /** Opens the next pasted entry that should be checked. */
    data object ShowUnclear : RecipeEditorEvent
    data object Save : RecipeEditorEvent
}
