package io.buszi.kitchenlab.feature.settings.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.sync.trash.TrashEntry
import io.buszi.kitchenlab.core.sync.trash.TrashManager
import io.buszi.kitchenlab.core.sync.trash.TrashProblem
import io.buszi.kitchenlab.core.sync.trash.TrashState
import io.buszi.kitchenlab.feature.settings.trash.model.TrashItemUi
import io.buszi.kitchenlab.feature.settings.trash.model.TrashUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
internal class TrashViewModel(private val trash: TrashManager, private val registry: PlannerRegistry) : ViewModel() {

    private val mutableIsWorking = MutableStateFlow(false)
    private val mutableProblem = MutableStateFlow<TrashProblem?>(null)
    private val state: StateFlow<TrashState> = trash.observe().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrashState())

    val uiState: StateFlow<TrashUiState> = combine(state, mutableIsWorking, mutableProblem) { state, isWorking, problem ->
        TrashUiState(state.entries.map { it.toUi() }, state.hasServer, state.isLoading, isWorking, state.failure, problem)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrashUiState())

    fun onEvent(event: TrashEvent) {
        when (event) {
            is TrashEvent.BringBack -> find(event.id)?.let { entry -> work { trash.bringBack(entry) } }
            is TrashEvent.DeleteForGood -> find(event.id)?.let { entry -> work { trash.deleteForGood(listOf(entry)) } }
            TrashEvent.Empty -> state.value.entries.let { entries -> work { trash.deleteForGood(entries) } }
            TrashEvent.Retry -> work {
                trash.refresh()
                null
            }
        }
    }

    private fun work(block: suspend () -> TrashProblem?) {
        if (mutableIsWorking.value) return
        mutableIsWorking.value = true
        mutableProblem.value = null
        viewModelScope.launch {
            mutableProblem.value = block()
            mutableIsWorking.value = false
        }
    }

    private fun find(id: String): TrashEntry? = state.value.entries.find { it.uiId() == id }

    private fun TrashEntry.uiId() = "${item.kind.key}/${item.id}"

    private suspend fun TrashEntry.toUi() = TrashItemUi(
        id = uiId(),
        type = type,
        name = description.title?.let { title ->
            // A classic one has a key for a name, which every planner of its category knows.
            val planner = registry.planners.find { it.category == description.category }.takeIf { type == ItemType.TOPPING_SET }
            planner?.ingredientName(title) ?: title
        },
        deletedAt = item.deletedAt,
        photoCount = item.photoIds.size,
        photoPaths = photoPaths,
    )
}
