package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.compose.foundation.layout.size
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.scaling.rounded
import io.buszi.kitchenlab.core.recipe.scaling.roundedServings
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.recipe.model.ChosenSize
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.math.abs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
internal class RecipeViewModel(
    @InjectedParam private val route: RecipeRoute,
    savedStateHandle: SavedStateHandle,
    private val recipeRepository: RecipeRepository,
) : ViewModel() {

    private val mutableSize = savedStateHandle.respawnMutableStateFlow(init = { ChosenSize() })

    val uiState: StateFlow<RecipeUiState> = combine(recipeRepository.observeRecipe(route.recipeId), mutableSize) { saved, size ->
        saved?.recipe?.let { createState(it, size, saved.checkedIngredientIds) } ?: RecipeUiState.Missing
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeUiState.Loading)

    fun onEvent(event: RecipeEvent) {
        val scaled = (uiState.value as? RecipeUiState.Ready)?.recipe ?: return
        when (event) {
            is RecipeEvent.StepMainAmount -> scaled.mainAmount?.let { chooseMainAmount(scaled, stepAmount(it.from, it.unit, event.isUp)) }
            is RecipeEvent.SetMainAmount -> chooseMainAmount(scaled, event.amount)
            is RecipeEvent.StepServings -> mutableSize.value = ChosenSize(stepAmount(scaled.servings, RecipeUnit.NONE, event.isUp))
            is RecipeEvent.SetServings -> mutableSize.value = ChosenSize(event.servings)
            RecipeEvent.ShowOriginal -> mutableSize.value = ChosenSize()
            is RecipeEvent.TickIngredient -> viewModelScope.launch {
                recipeRepository.setIngredientChecked(route.recipeId, event.ingredientId, event.isTicked)
            }
            RecipeEvent.ClearTicks -> viewModelScope.launch { recipeRepository.clearChecks(route.recipeId) }
        }
    }

    private fun chooseMainAmount(recipe: Recipe, amount: Double) {
        mutableSize.value = ChosenSize(amount, recipe.mainIngredientId, recipe.mainAmount?.unit)
    }

    private fun createState(recipe: Recipe, size: ChosenSize, tickedIds: Set<String>): RecipeUiState.Ready {
        val factor = size.factorFor(recipe)
        val isScaled = abs(factor - 1) > 1e-9
        val scaled = if (isScaled) recipe.scaled(factor) else recipe
        val isMainChosen = size.isMainOf(recipe)
        return RecipeUiState.Ready(
            recipe = scaled,
            factor = factor,
            isScaled = isScaled,
            mainAmount = scaled.mainAmount?.let { if (isScaled && !isMainChosen) it.rounded() else it.exact() },
            servings = if (isScaled && isMainChosen) scaled.roundedServings() else Quantity.Amount(scaled.servings, unit = RecipeUnit.NONE).exact(),
            tickedIds = tickedIds,
        )
    }
}
