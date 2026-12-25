package io.buszi.kitchenlab.feature.recipes.list

import androidx.compose.foundation.layout.size
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.model.text.SearchQuery
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListSelection
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListTab
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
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
    photoRepository: PhotoRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val builtInNames = MutableStateFlow(emptyMap<BuiltInTag, String>())
    private val mutableSelection = savedStateHandle.respawnMutableStateFlow(init = { RecipeListSelection() })

    val uiState: StateFlow<RecipeListUiState> = combine(
        query,
        combine(recipeRepository.observeRecipes(), photoRepository.observeRecipePictures(), ::Pair),
        plannedRecipeRepository.observePlannedRecipes(),
        mutableSelection,
        builtInNames,
    ) { query, (recipes, pictures), planned, selection, builtInNames ->
        val tab = selection.tab ?: return@combine RecipeListUiState()
        val search = SearchQuery(query)
        val tags = recipes.tagsInUse()
        val looks = recipes.associate { it.id to it.tags.look() }
        // A tag that no recipe has any more has no chip to turn it off with.
        val chosenTagIds = tags.map { it.id }.filter { it in selection.tagIds }.toSet()
        RecipeListUiState(
            isLoading = false,
            selectedTab = tab,
            planned = planned.filter { search.matches(it.title, it.recipe) }.map { it.toCard(looks[it.recipeId] ?: RecipeLook(), pictures.ofSources[it.recipeId]) },
            recipes = recipes
                .filter { recipe -> recipe.tags.map { it.id }.containsAll(chosenTagIds) && search.matches(recipe, builtInNames) }
                .map { it.toCard(pictures.ofSources[it.id]) },
            hasPlanned = planned.isNotEmpty(),
            hasRecipes = recipes.isNotEmpty(),
            tags = tags,
            chosenTagIds = chosenTagIds,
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

    fun onTagChange(tagId: String, isChosen: Boolean) =
        mutableSelection.update { it.copy(tagIds = if (isChosen) it.tagIds + tagId else it.tagIds - tagId) }

    fun onTagsClear() = mutableSelection.update { it.copy(tagIds = emptySet()) }

    /** @param names of the built-in tags as the user sees them, so that they can be searched for. */
    fun onTagNamesChange(names: Map<BuiltInTag, String>) {
        builtInNames.value = names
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

    private fun List<SavedRecipe>.tagsInUse(): List<RecipeTag> {
        val used = flatMap { it.tags }.distinctBy { it.id }
        return used.filterIsInstance<RecipeTag.BuiltIn>().sortedBy { it.tag } +
            used.filterIsInstance<RecipeTag.Own>().sortedBy { it.name.withoutCaseAndDiacritics() }
    }

    private fun SearchQuery.matches(saved: SavedRecipe, builtInNames: Map<BuiltInTag, String>): Boolean {
        val tagNames = saved.tags.map { tag ->
            when (tag) {
                is RecipeTag.BuiltIn -> builtInNames[tag.tag].orEmpty()
                is RecipeTag.Own -> tag.name
            }
        }
        return matches(saved.title, saved.recipe, tagNames + saved.recipe?.description.orEmpty())
    }

    private fun SearchQuery.matches(title: String, recipe: Recipe?, others: List<String> = emptyList()): Boolean =
        matches(title, *(recipe?.ingredients.orEmpty().map { it.name } + others).toTypedArray())

    private fun PlannedRecipe.toCard(look: RecipeLook, photoPath: String?) = PlannedRecipeCardUi(
        id = id,
        title = title,
        plannedFor = plannedFor,
        checkedCount = checkedIngredientIds.size,
        ingredientCount = recipe?.ingredients.orEmpty().size,
        look = look,
        photoPath = photoPath,
    )

    private fun SavedRecipe.toCard(photoPath: String?) = RecipeCardUi(
        id = id,
        title = title,
        mainIngredient = recipe?.run { ingredients.find { it.id == mainIngredientId } }?.name,
        mainAmount = recipe?.mainAmount?.exact(),
        servings = recipe?.servings?.roundToInt(),
        look = tags.look(),
        photoPath = photoPath,
    )
}
