package io.buszi.kitchenlab.feature.recipes.list.model

/**
 * @property recipes those that match the search.
 * @property hasRecipes whether there are any, even if none match.
 */
internal data class RecipeListUiState(
    val isLoading: Boolean = true,
    val recipes: List<RecipeCardUi> = emptyList(),
    val hasRecipes: Boolean = false,
)
