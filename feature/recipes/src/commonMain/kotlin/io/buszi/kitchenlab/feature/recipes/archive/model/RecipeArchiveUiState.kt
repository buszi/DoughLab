package io.buszi.kitchenlab.feature.recipes.archive.model

/**
 * @property recipes the latest first.
 * @property isFiltered whether the user is searching.
 */
internal data class RecipeArchiveUiState(
    val isLoading: Boolean = true,
    val recipes: List<FinishedRecipeUi> = emptyList(),
    val isFiltered: Boolean = false,
)
