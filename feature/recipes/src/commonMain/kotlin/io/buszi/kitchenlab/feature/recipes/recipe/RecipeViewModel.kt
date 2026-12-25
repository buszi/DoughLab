package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.archive.toLastResult
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.planning.RecipePlanning
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
internal class RecipeViewModel(
    @InjectedParam private val route: RecipeRoute,
    savedStateHandle: SavedStateHandle,
    recipeRepository: RecipeRepository,
    private val plannedRecipeRepository: PlannedRecipeRepository,
    photoRepository: PhotoRepository,
    timeCalculator: TimeCalculator,
) : ViewModel() {

    private val planning = RecipePlanning(savedStateHandle, timeCalculator)

    private val planned = Channel<String>(Channel.BUFFERED)

    /** Ids of planned recipes to open. */
    val plannedIds: Flow<String> = planned.receiveAsFlow()

    val uiState: StateFlow<RecipeUiState> = combine(
        recipeRepository.observeRecipe(route.recipeId),
        planning.draft,
        plannedRecipeRepository.observeLastWithResult(route.recipeId),
        photoRepository.observeRecipePictures(),
        timeCalculator.everyMinute(),
    ) { saved, draft, last, pictures, _ ->
        saved?.recipe?.let { RecipeUiState.Ready(it, planning.show(it, draft), saved.tags, last?.toLastResult(), pictures.ofSources[saved.id]) } ?: RecipeUiState.Missing
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeUiState.Loading)

    fun onEvent(event: PlanningEvent) {
        val state = uiState.value as? RecipeUiState.Ready ?: return
        planning.onEvent(event, state.recipe) { size, plannedFor ->
            viewModelScope.launch {
                plannedRecipeRepository.planRecipe(route.recipeId, size, plannedFor)?.let { planned.send(it) }
            }
        }
    }
}
