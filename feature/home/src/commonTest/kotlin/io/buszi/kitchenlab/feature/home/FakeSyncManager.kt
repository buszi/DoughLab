package io.buszi.kitchenlab.feature.home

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
    override suspend fun connect(address: SyncAddress): SyncFailure? = null
    override fun disconnect() = Unit
    override suspend fun sync(): SyncResult? = null
    override suspend fun syncAfterChanges() = Unit
    override fun observeWaitingCount(): Flow<Int> = flowOf(0)
}
