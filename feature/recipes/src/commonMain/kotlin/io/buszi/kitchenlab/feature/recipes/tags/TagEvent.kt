package io.buszi.kitchenlab.feature.recipes.tags

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag

internal sealed interface TagEvent {
    data class ChooseRecipe(val recipeId: String, val isChosen: Boolean) : TagEvent
    data object Save : TagEvent

    /** Checks which recipes the tag fits. Those that have it stay chosen. */
    data object Check : TagEvent
    data object CancelCheck : TagEvent

    /** @property builtInNames as the user sees them. */
    data class Rename(val name: String, val builtInNames: Map<BuiltInTag, String>) : TagEvent
    data object Delete : TagEvent
}
