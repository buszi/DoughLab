package io.buszi.kitchenlab.feature.recipes.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListSelection
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListTab
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class RecipeListViewModel(
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
    private val plannedRecipeRepository: PlannedRecipeRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val mutableSelection = savedStateHandle.respawnMutableStateFlow(init = { RecipeListSelection() })

    val uiState: StateFlow<RecipeListUiState> = combine(
        query,
        recipeRepository.observeRecipes(),
        plannedRecipeRepository.observePlannedRecipes(),
        mutableSelection,
    ) { query, recipes, planned, selection ->
        val tab = selection.tab ?: return@combine RecipeListUiState()
        val search = SearchQuery(query)
        RecipeListUiState(
            isLoading = false,
            selectedTab = tab,
            planned = planned.filter { search.matches(it.title, it.recipe) }.map { it.toCard() },
            recipes = recipes.filter { search.matches(it.title, it.recipe) }.map { it.toCard() },
            hasPlanned = planned.isNotEmpty(),
            hasRecipes = recipes.isNotEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeListUiState())

    init {
        viewModelScope.launch {
            combine(plannedRecipeRepository.observePlannedRecipes(), recipeRepository.observeRecipes()) { planned, recipes ->
                planned.map { it.id }.toSet() to recipes.map { it.id }.toSet()
            }.collect { (plannedIds, recipeIds) -> mutableSelection.update { it.follow(plannedIds, recipeIds) } }
        }
    }

    fun onTabSelect(tab: RecipeListTab) = mutableSelection.update { it.copy(tab = tab) }

    fun onQueryChange(text: String) {
        query.value = text
    }

    /** @param title for the copy, so that the two can be told apart. */
    fun duplicate(recipeId: String, title: String) {
        viewModelScope.launch {
            val saved = recipeRepository.observeRecipe(recipeId).first() ?: return@launch
            val recipe = saved.recipe ?: return@launch
            recipeRepository.createRecipe(recipe.copy(title = title), saved.tags.map { it.id }.toSet())
        }
    }

    fun delete(recipeId: String) {
        viewModelScope.launch { recipeRepository.deleteRecipe(recipeId) }
    }

    private fun SearchQuery.matches(title: String, recipe: Recipe?): Boolean =
        matches(title, *recipe?.ingredients.orEmpty().map { it.name }.toTypedArray())

    private fun PlannedRecipe.toCard() = PlannedRecipeCardUi(
        id = id,
        title = title,
        plannedFor = plannedFor,
        checkedCount = checkedIngredientIds.size,
        ingredientCount = recipe?.ingredients.orEmpty().size,
    )

    private fun SavedRecipe.toCard() = RecipeCardUi(
        id = id,
        title = title,
        mainIngredient = recipe?.run { ingredients.find { it.id == mainIngredientId } }?.name,
        mainAmount = recipe?.mainAmount?.exact(),
        servings = recipe?.servings?.roundToInt(),
    )
}
