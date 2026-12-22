package io.buszi.kitchenlab.feature.recipes.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class RecipeListViewModel(recipeRepository: RecipeRepository) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<RecipeListUiState> = combine(query, recipeRepository.observeRecipes()) { query, recipes ->
        val search = SearchQuery(query)
        RecipeListUiState(
            isLoading = false,
            recipes = recipes.filter { it.matches(search) }.map { it.toCard() },
            hasRecipes = recipes.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeListUiState())

    fun onQueryChange(text: String) {
        query.value = text
    }

    private fun SavedRecipe.matches(search: SearchQuery): Boolean =
        search.matches(title, *recipe?.ingredients.orEmpty().map { it.name }.toTypedArray())

    private fun SavedRecipe.toCard() = RecipeCardUi(
        id = id,
        title = title,
        mainIngredient = recipe?.run { ingredients.find { it.id == mainIngredientId } }?.name,
        mainAmount = recipe?.mainAmount?.exact(),
        servings = recipe?.servings?.roundToInt(),
    )
}
