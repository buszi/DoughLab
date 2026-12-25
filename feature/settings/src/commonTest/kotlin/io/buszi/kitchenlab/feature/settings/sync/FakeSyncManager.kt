package io.buszi.kitchenlab.feature.settings.sync

import io.buszi.kitchenlab.core.sync.SyncAddress
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncManager
import io.buszi.kitchenlab.core.sync.SyncResult
import io.buszi.kitchenlab.core.sync.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeSyncManager : SyncManager {
    override val state = MutableStateFlow(SyncState())
    var failure: SyncFailure? = null
    val addresses = mutableListOf<SyncAddress>()
    var syncCount = 0

    override suspend fun connect(address: SyncAddress): SyncFailure? {
        addresses += address
        if (failure == null) state.value = SyncState(address.url)
        return failure
    }

    override fun disconnect() {
        state.value = SyncState()
    }

    override suspend fun sync(): SyncResult? {
        if (state.value.serverUrl == null) return null
        syncCount++
        return SyncResult.Done(refusedCount = 0)
    }

    override suspend fun syncAfterChanges() = Unit
    override fun observeWaitingCount(): Flow<Int> = flowOf(3)
}
