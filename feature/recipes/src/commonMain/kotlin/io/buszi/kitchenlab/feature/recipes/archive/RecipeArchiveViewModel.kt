package io.buszi.kitchenlab.feature.recipes.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.feature.recipes.archive.model.FinishedRecipeUi
import io.buszi.kitchenlab.feature.recipes.archive.model.RecipeArchiveUiState
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class RecipeArchiveViewModel(
    repository: PlannedRecipeRepository,
    recipeRepository: RecipeRepository,
    photoRepository: PhotoRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    /** Scaled only when the archive changes, and not again for every letter of a search. */
    private val finished = combine(repository.observeFinishedRecipes(), recipeRepository.observeRecipes(), photoRepository.observeRecipePictures()) { all, recipes, pictures ->
        val looks = recipes.associate { it.id to it.tags.look() }
        all.mapNotNull { it.toFinished(looks[it.recipeId] ?: RecipeLook(), pictures.ofItems[it.id]) }
    }

    val uiState: StateFlow<RecipeArchiveUiState> = combine(finished, query) { recipes, text ->
        val search = SearchQuery(text)
        RecipeArchiveUiState(isLoading = false, recipes.filter { search.matches(it.title, it.result.note) }, isFiltered = !search.isEmpty)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeArchiveUiState())

    fun onQueryChange(text: String) {
        query.value = text
    }

    private fun PlannedRecipe.toFinished(look: RecipeLook, photoPath: String?): FinishedRecipeUi? =
        cookedAt?.let { FinishedRecipeUi(id, title, recipe?.inSize(size), it, result, look, photoPath) }
}
