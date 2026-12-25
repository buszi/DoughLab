package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.archive.toLastResult
import io.buszi.kitchenlab.feature.recipes.recipe.model.NewPlanDraft
import io.buszi.kitchenlab.feature.recipes.recipe.model.NewPlanUi
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import io.buszi.respawn.respawnMutableStateFlow
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
internal class RecipeViewModel(
    @InjectedParam private val route: RecipeRoute,
    savedStateHandle: SavedStateHandle,
    recipeRepository: RecipeRepository,
    private val plannedRecipeRepository: PlannedRecipeRepository,
    photoRepository: PhotoRepository,
    private val timeCalculator: TimeCalculator,
) : ViewModel() {

    private val mutableDraft = savedStateHandle.respawnMutableStateFlow(init = { NewPlanDraft() })

    private val planned = Channel<String>(Channel.BUFFERED)

    /** Ids of planned recipes to open. */
    val plannedIds: Flow<String> = planned.receiveAsFlow()

    val uiState: StateFlow<RecipeUiState> = combine(
        recipeRepository.observeRecipe(route.recipeId),
        mutableDraft,
        plannedRecipeRepository.observeLastWithResult(route.recipeId),
        photoRepository.observeRecipePictures(),
        timeCalculator.everyMinute(),
    ) { saved, draft, last, pictures, _ ->
        saved?.recipe?.let { RecipeUiState.Ready(it, createPlan(it, draft), saved.tags, last?.toLastResult(), pictures.ofSources[saved.id]) } ?: RecipeUiState.Missing
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeUiState.Loading)

    fun onEvent(event: RecipeEvent) {
        val state = uiState.value as? RecipeUiState.Ready ?: return
        when (event) {
            RecipeEvent.StartPlanning -> mutableDraft.value = NewPlanDraft(plannedFor = timeCalculator.nextAt(DINNER, timeCalculator.now() + 1.hours))
            is RecipeEvent.ChangeSize -> mutableDraft.update { it.copy(size = state.recipe.inSize(it.size).sizeAfter(event.change)) }
            is RecipeEvent.MoveDay -> move { timeCalculator.plusDays(it, event.days) }
            is RecipeEvent.MoveTime -> move { it + event.minutes.minutes }
            RecipeEvent.DismissPlan -> mutableDraft.value = NewPlanDraft()
            RecipeEvent.ConfirmPlan -> confirm()
        }
    }

    private fun move(change: (Instant) -> Instant) = mutableDraft.update { it.copy(plannedFor = it.plannedFor?.let(change)) }

    private fun confirm() {
        val draft = mutableDraft.value
        // Null after a double tap.
        val plannedFor = draft.plannedFor ?: return
        if (plannedFor <= timeCalculator.now()) return
        mutableDraft.value = NewPlanDraft()
        viewModelScope.launch {
            plannedRecipeRepository.planRecipe(route.recipeId, draft.size, plannedFor)?.let { planned.send(it) }
        }
    }

    private fun createPlan(recipe: Recipe, draft: NewPlanDraft): NewPlanUi? =
        draft.plannedFor?.let { NewPlanUi(recipe.inSize(draft.size), it, isInPast = it <= timeCalculator.now()) }

    private companion object {
        val DINNER = LocalTime(19, 0)
    }
}
