package io.buszi.kitchenlab.feature.recipes.list.model

/**
 * @property planned those that match the search, the next one first.
 * @property recipes those that match the search.
 * @property hasRecipes whether there are any, also planned ones, even if none match.
 */
internal data class RecipeListUiState(
    val isLoading: Boolean = true,
    val planned: List<PlannedRecipeCardUi> = emptyList(),
    val recipes: List<RecipeCardUi> = emptyList(),
    val hasRecipes: Boolean = false,
)
