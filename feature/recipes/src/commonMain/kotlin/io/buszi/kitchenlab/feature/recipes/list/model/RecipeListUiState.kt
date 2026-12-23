package io.buszi.kitchenlab.feature.recipes.list.model

/**
 * @property selectedTab which of [planned] and [recipes] is on the screen.
 * @property planned those that match the search, the next one first.
 * @property recipes those that match the search.
 * @property hasPlanned whether anything is planned, even if nothing matches.
 * @property hasRecipes whether there are any recipes, even if none match.
 */
internal data class RecipeListUiState(
    val isLoading: Boolean = true,
    val selectedTab: RecipeListTab = RecipeListTab.RECIPES,
    val planned: List<PlannedRecipeCardUi> = emptyList(),
    val recipes: List<RecipeCardUi> = emptyList(),
    val hasPlanned: Boolean = false,
    val hasRecipes: Boolean = false,
) {
    /** How many items the tab has after searching. */
    fun countIn(tab: RecipeListTab): Int = when (tab) {
        RecipeListTab.PLANNED -> planned.size
        RecipeListTab.RECIPES -> recipes.size
    }

    val hasMatchesInOtherTab: Boolean get() = RecipeListTab.entries.any { it != selectedTab && countIn(it) > 0 }
}
