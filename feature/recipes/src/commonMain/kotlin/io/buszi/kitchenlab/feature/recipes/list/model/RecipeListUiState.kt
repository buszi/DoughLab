package io.buszi.kitchenlab.feature.recipes.list.model

import io.buszi.kitchenlab.core.database.repository.RecipeTag

/**
 * @property selectedTab which of [planned] and [recipes] is on the screen.
 * @property planned those that match the search, the next one first.
 * @property recipes those that match the search and have all of the chosen tags.
 * @property hasPlanned whether anything is planned, even if nothing matches.
 * @property hasRecipes whether there are any recipes, even if none match.
 * @property tags those that any recipe has, in the order they are shown.
 */
internal data class RecipeListUiState(
    val isLoading: Boolean = true,
    val selectedTab: RecipeListTab = RecipeListTab.RECIPES,
    val planned: List<PlannedRecipeCardUi> = emptyList(),
    val recipes: List<RecipeCardUi> = emptyList(),
    val hasPlanned: Boolean = false,
    val hasRecipes: Boolean = false,
    val tags: List<RecipeTag> = emptyList(),
    val chosenTagIds: Set<String> = emptySet(),
) {
    /** How many items the tab has after searching and choosing tags. */
    fun countIn(tab: RecipeListTab): Int = when (tab) {
        RecipeListTab.PLANNED -> planned.size
        RecipeListTab.RECIPES -> recipes.size
    }

    /** Whether a tab other than [tab] has matches. */
    fun hasMatchesOutside(tab: RecipeListTab): Boolean = RecipeListTab.entries.any { it != tab && countIn(it) > 0 }
}
