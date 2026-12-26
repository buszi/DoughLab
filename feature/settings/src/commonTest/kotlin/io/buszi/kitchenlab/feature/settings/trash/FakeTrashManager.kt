package io.buszi.kitchenlab.feature.settings.trash

import io.buszi.kitchenlab.core.sync.trash.TrashEntry
import io.buszi.kitchenlab.core.sync.trash.TrashManager
import io.buszi.kitchenlab.core.sync.trash.TrashProblem
import io.buszi.kitchenlab.core.sync.trash.TrashState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeTrashManager : TrashManager {
    val state = MutableStateFlow(TrashState())
    var problem: TrashProblem? = null

    /** Completes when an action may go on. */
    var gate = CompletableDeferred(Unit)
    var refreshCount = 0

    override fun observe() = state

    override suspend fun refresh() {
        refreshCount++
    }

    override suspend fun bringBack(entry: TrashEntry): TrashProblem? = remove(listOf(entry))

    override suspend fun deleteForGood(entries: List<TrashEntry>): TrashProblem? = remove(entries)

    private suspend fun remove(entries: List<TrashEntry>): TrashProblem? {
        gate.await()
        if (problem == null) state.update { it.copy(entries = it.entries - entries.toSet()) }
        return problem
    }
}
