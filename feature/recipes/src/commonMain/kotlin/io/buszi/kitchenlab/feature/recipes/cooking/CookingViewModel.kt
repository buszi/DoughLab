package io.buszi.kitchenlab.feature.recipes.cooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.CookingRoute
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingStepUi
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingUiState
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
internal class CookingViewModel(
    @InjectedParam private val route: CookingRoute,
    private val repository: PlannedRecipeRepository,
) : ViewModel() {

    /** Shown before it is saved, so that quick taps all count. Null until the user moves to another step here. */
    private val chosenStep = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<CookingUiState> =
        combine(repository.observePlannedRecipe(route.plannedRecipeId), chosenStep, ::createState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CookingUiState.Loading)

    init {
        viewModelScope.launch {
            chosenStep.filterNotNull().collect { repository.setCookingStep(route.plannedRecipeId, it) }
        }
    }

    fun onEvent(event: CookingEvent) {
        when (event) {
            is CookingEvent.ShowStep -> chosenStep.value = event.index
            is CookingEvent.Finish -> viewModelScope.launch {
                // First, because the screen closes once the recipe is finished.
                repository.setResult(route.plannedRecipeId, event.result)
                repository.finish(route.plannedRecipeId)
            }
        }
    }

    private fun createState(planned: PlannedRecipe?, chosen: Int?): CookingUiState {
        val scaled = planned?.takeIf { it.finishedAt == null }?.recipe?.inSize(planned.size) ?: return CookingUiState.Closed
        val steps = scaled.recipe.stepSections.flatMap { section -> section.steps.map { CookingStepUi(section.title, it) } }
        if (steps.isEmpty()) return CookingUiState.Closed
        return CookingUiState.Ready(scaled, steps, (chosen ?: planned.cookingStep).coerceIn(steps.indices))
    }
}
