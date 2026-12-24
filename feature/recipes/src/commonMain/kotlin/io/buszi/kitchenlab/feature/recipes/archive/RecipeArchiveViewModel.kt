package io.buszi.kitchenlab.feature.recipes.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.feature.recipes.archive.model.FinishedRecipeUi
import io.buszi.kitchenlab.feature.recipes.archive.model.RecipeArchiveUiState
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class RecipeArchiveViewModel(repository: PlannedRecipeRepository) : ViewModel() {

    private val query = MutableStateFlow("")

    /** Scaled only when the archive changes, and not again for every letter of a search. */
    private val finished = repository.observeFinishedRecipes().map { all -> all.mapNotNull { it.toFinished() } }

    val uiState: StateFlow<RecipeArchiveUiState> = combine(finished, query) { recipes, text ->
        val search = SearchQuery(text)
        RecipeArchiveUiState(isLoading = false, recipes.filter { search.matches(it.title, it.result.note) }, isFiltered = !search.isEmpty)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeArchiveUiState())

    fun onQueryChange(text: String) {
        query.value = text
    }

    private fun PlannedRecipe.toFinished(): FinishedRecipeUi? =
        cookedAt?.let { FinishedRecipeUi(id, title, recipe?.inSize(size), it, result) }
}
