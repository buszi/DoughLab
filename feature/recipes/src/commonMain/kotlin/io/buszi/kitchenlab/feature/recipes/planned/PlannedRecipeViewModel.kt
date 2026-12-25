package io.buszi.kitchenlab.feature.recipes.planned

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.archive.toLastResult
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.planned.model.PlannedRecipeExtras
import io.buszi.kitchenlab.feature.recipes.planned.model.PlannedRecipeUiState
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.planning.RecipePlanning
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.Provided

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
internal class PlannedRecipeViewModel(
    @InjectedParam private val route: PlannedRecipeRoute,
    private val savedStateHandle: SavedStateHandle,
    private val repository: PlannedRecipeRepository,
    private val recipeRepository: RecipeRepository,
    private val photoRepository: PhotoRepository,
    timeCalculator: TimeCalculator,
    @Provided private val timerTracker: KitchenTimerTracker,
) : ViewModel() {

    private val owner = PhotoOwner.PlannedRecipe(route.plannedRecipeId)

    /** Shown before it is saved, so that quick taps on a stepper all count. Null until the user changes the size here. */
    private val chosenSize = MutableStateFlow<ChosenSize?>(null)

    private val planning = RecipePlanning(savedStateHandle, timeCalculator)

    /** What can be cooked again, or null while it is planned. */
    private val archived: StateFlow<PlannedRecipe?> = repository.observePlannedRecipe(route.plannedRecipeId)
        .map { planned -> planned?.takeIf { it.finishedAt != null } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val planned = Channel<String>(Channel.BUFFERED)

    /** Ids of planned recipes to open. */
    val plannedIds: Flow<String> = planned.receiveAsFlow()

    /** Whether it has been shown here unfinished, so it closes once it is finished, even on another screen. Otherwise it is shown as archived. */
    private var wasPlanned: Boolean
        get() = savedStateHandle["wasPlanned"] ?: false
        set(value) = savedStateHandle.set("wasPlanned", value)

    val uiState: StateFlow<PlannedRecipeUiState> =
        combine(repository.observePlannedRecipe(route.plannedRecipeId), chosenSize, observeLastResult(), observeRecipe(), observeExtras(timeCalculator), ::createState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlannedRecipeUiState.Loading)

    init {
        viewModelScope.launch {
            chosenSize.filterNotNull().collect { repository.setSize(route.plannedRecipeId, it) }
        }
    }

    fun onEvent(event: PlannedRecipeEvent) {
        val id = route.plannedRecipeId
        when (event) {
            is PlannedRecipeEvent.ChangeSize ->
                chosenSize.value = (uiState.value as? PlannedRecipeUiState.Ready)?.scaled?.sizeAfter(event.change) ?: return
            is PlannedRecipeEvent.TickIngredient -> viewModelScope.launch { repository.setIngredientChecked(id, event.ingredientId, event.isTicked) }
            PlannedRecipeEvent.ClearTicks -> viewModelScope.launch { repository.clearChecks(id) }
            is PlannedRecipeEvent.Finish -> viewModelScope.launch {
                // First, because the screen closes once the recipe is finished.
                repository.setResult(id, event.result)
                photoRepository.add(owner, event.photoIds)
                repository.finish(id)
                timerTracker.stopAll(id)
            }
            is PlannedRecipeEvent.SaveResult -> viewModelScope.launch {
                repository.setResult(id, event.result)
                photoRepository.replace(owner, event.photoIds)
            }
            is PlannedRecipeEvent.ChangePhoto -> viewModelScope.launch { photoRepository.change(event.change) }
            is PlannedRecipeEvent.CookAgain -> cookAgain(event.event)
            PlannedRecipeEvent.Delete -> viewModelScope.launch {
                repository.delete(id)
                timerTracker.stopAll(id)
            }
        }
    }

    private fun cookAgain(event: PlanningEvent) {
        val archived = archived.value ?: return
        planning.onEvent(event, archived.recipe ?: return, archived.size) { size, plannedFor ->
            viewModelScope.launch {
                repository.planAgain(route.plannedRecipeId, size, plannedFor)?.let { planned.send(it) }
            }
        }
    }

    private fun observeLastResult(): Flow<LastResultUi?> = repository.observePlannedRecipe(route.plannedRecipeId)
        .map { planned -> planned?.takeIf { it.finishedAt == null }?.recipeId }
        .distinctUntilChanged()
        .flatMapLatest { recipeId -> recipeId?.let { repository.observeLastWithResult(it) } ?: flowOf(null) }
        .map { it?.toLastResult() }

    /** What this is a copy of, if it still exists. The tags belong to it, and not to the copy. */
    private fun observeRecipe(): Flow<SavedRecipe?> = repository.observePlannedRecipe(route.plannedRecipeId)
        .map { it?.recipeId }
        .distinctUntilChanged()
        .flatMapLatest { recipeId -> recipeId?.let { recipeRepository.observeRecipe(it) } ?: flowOf(null) }

    private fun observeExtras(timeCalculator: TimeCalculator): Flow<PlannedRecipeExtras> = combine(
        photoRepository.observePhotos(owner),
        photoRepository.observeRecipePictures(),
        planning.draft,
        // The chosen time may pass while the sheet is open.
        timeCalculator.everyMinute(),
    ) { photos, pictures, draft, _ -> PlannedRecipeExtras(photos, pictures, draft) }

    private fun createState(
        planned: PlannedRecipe?,
        chosen: ChosenSize?,
        lastResult: LastResultUi?,
        source: SavedRecipe?,
        extras: PlannedRecipeExtras,
    ): PlannedRecipeUiState {
        val (photos, pictures, draft) = extras
        val look = source?.tags.orEmpty().look()
        val archived = planned?.cookedAt?.let { ArchivedUi(it, planned.result, ArchivePhotosUi(photos, hasSource = source != null)) }
        if (planned == null || archived != null && wasPlanned) return PlannedRecipeUiState.Closed
        wasPlanned = archived == null
        val recipe = planned.recipe ?: return PlannedRecipeUiState.Unreadable(planned.title, archived, look)
        return PlannedRecipeUiState.Ready(
            scaled = recipe.inSize(chosen ?: planned.size),
            plannedFor = planned.plannedFor,
            tickedIds = planned.checkedIngredientIds,
            archived = archived,
            lastResult = lastResult,
            look = look,
            cookingStep = planned.cookingStep,
            photoPath = if (archived == null) pictures.ofSources[planned.recipeId] else null,
            newPlan = if (archived == null) null else planning.show(recipe, draft),
            changedRecipeId = planned.recipeId.takeIf { archived != null && source?.recipe != null && source.recipe != recipe },
        )
    }
}
