package io.buszi.kitchenlab.feature.recipes.list.model

import kotlinx.serialization.Serializable

/**
 * What was on the list when [tab] was last decided. It is saved with the tab, because Android can end the app while a
 * recipe is being planned or written on another screen, and the list must still notice it afterwards.
 *
 * @property tab null until the lists are loaded.
 * @property tagIds recipes must have all of these. Counts only while some recipe has the tag.
 */
@Serializable
internal data class RecipeListSelection(
    val tab: RecipeListTab? = null,
    val plannedIds: Set<String> = emptySet(),
    val recipeIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
) {
    /** Shows the tab of something just added, and leaves an empty `Planned` once the last one is finished. */
    fun follow(plannedIds: Set<String>, recipeIds: Set<String>): RecipeListSelection {
        val next = when {
            tab == null -> if (plannedIds.isNotEmpty()) RecipeListTab.PLANNED else RecipeListTab.RECIPES
            (plannedIds - this.plannedIds).isNotEmpty() -> RecipeListTab.PLANNED
            (recipeIds - this.recipeIds).isNotEmpty() -> RecipeListTab.RECIPES
            this.plannedIds.isNotEmpty() && plannedIds.isEmpty() -> RecipeListTab.RECIPES
            else -> tab
        }
        return copy(tab = next, plannedIds = plannedIds, recipeIds = recipeIds)
    }
}
