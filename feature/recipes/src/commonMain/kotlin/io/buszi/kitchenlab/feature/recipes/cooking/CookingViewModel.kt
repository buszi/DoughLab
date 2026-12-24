package io.buszi.kitchenlab.feature.recipes.cooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import io.buszi.kitchenlab.core.ui.format.countdownText
import io.buszi.kitchenlab.feature.recipes.CookingRoute
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingStepUi
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingUiState
import io.buszi.kitchenlab.feature.recipes.cooking.model.KitchenTimerUi
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.Provided
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
internal class CookingViewModel(
    @InjectedParam private val route: CookingRoute,
    private val repository: PlannedRecipeRepository,
    private val photoRepository: PhotoRepository,
    @Provided private val timerTracker: KitchenTimerTracker,
    private val timeCalculator: TimeCalculator,
) : ViewModel() {

    /** Shown before it is saved, so that quick taps all count. Null until the user moves to another step here. */
    private val chosenStep = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<CookingUiState> =
        combine(repository.observePlannedRecipe(route.plannedRecipeId), chosenStep, observeTimers(), ::createState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CookingUiState.Loading)

    init {
        viewModelScope.launch {
            chosenStep.filterNotNull().collect { repository.setCookingStep(route.plannedRecipeId, it) }
        }
    }

    fun onEvent(event: CookingEvent) {
        when (event) {
            is CookingEvent.ShowStep -> chosenStep.value = event.index
            is CookingEvent.StartFoundTimer -> {
                val now = timeCalculator.now()
                val isRunning = timerTracker.timers.value.all.any {
                    it.plannedRecipeId == route.plannedRecipeId && it.title == event.title && it.duration == event.duration && !it.isRingingAt(now)
                }
                if (!isRunning) timerTracker.start(route.plannedRecipeId, event.title, event.duration)
            }
            is CookingEvent.StartOwnTimer -> timerTracker.start(route.plannedRecipeId, event.title, event.duration)
            is CookingEvent.AddMinute -> timerTracker.addTime(event.timerId, 1.minutes)
            is CookingEvent.StopTimer -> timerTracker.stop(event.timerId)
            is CookingEvent.Finish -> viewModelScope.launch {
                // First, because the screen closes once the recipe is finished.
                repository.setResult(route.plannedRecipeId, event.result)
                photoRepository.add(PhotoOwner.PlannedRecipe(route.plannedRecipeId), event.photoIds)
                repository.finish(route.plannedRecipeId)
                timerTracker.stopAll(route.plannedRecipeId)
            }
        }
    }

    /** Counts seconds only while there is a timer. */
    private fun observeTimers(): Flow<List<KitchenTimerUi>> = timerTracker.timers
        .flatMapLatest { timers ->
            if (timers.all.isEmpty()) return@flatMapLatest flowOf(emptyList())
            timeCalculator.everySecond().map { now ->
                timers.all.sortedByDescending { it.isRingingAt(now) }.map { timer ->
                    KitchenTimerUi(timer.id, timer.title, countdownText(timer.remainingAt(now)).takeUnless { timer.isRingingAt(now) })
                }
            }
        }
        .distinctUntilChanged()

    private fun createState(planned: PlannedRecipe?, chosen: Int?, timers: List<KitchenTimerUi>): CookingUiState {
        val scaled = planned?.takeIf { it.finishedAt == null }?.recipe?.inSize(planned.size) ?: return CookingUiState.Closed
        val steps = scaled.recipe.stepSections.flatMap { section -> section.steps.map { CookingStepUi(section.title, it) } }
        if (steps.isEmpty()) return CookingUiState.Closed
        return CookingUiState.Ready(scaled, steps, (chosen ?: planned.cookingStep).coerceIn(steps.indices), timers)
    }
}
