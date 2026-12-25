package io.buszi.kitchenlab.core.sync

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Keeps the user's server up to date with the phone. */
interface SyncManager {
    val state: StateFlow<SyncState>

    /**
     * Uses this server from now on, if it answers and accepts the key.
     *
     * @return what is wrong with it, or null.
     */
    suspend fun connect(address: SyncAddress): SyncFailure?

    /** Leaves everything on the server and on the phone. */
    fun disconnect()

    /** Null without a server. */
    suspend fun sync(): SyncResult?

    /** Has changes sent shortly after they were made. Runs until it is cancelled. */
    suspend fun syncAfterChanges()

    /** How many items the server doesn't have yet in their current form. */
    fun observeWaitingCount(): Flow<Int>
}
