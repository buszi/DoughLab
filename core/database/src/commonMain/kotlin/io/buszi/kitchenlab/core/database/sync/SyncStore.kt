package io.buszi.kitchenlab.core.database.sync

import kotlinx.coroutines.flow.Flow

/** Everything the app saves, in the form it is synced in, and what the server already has of it. */
interface SyncStore {
    suspend fun items(): List<SyncItem>

    /** Emits at once, and then after every change that could concern [items]. */
    fun observeChanges(): Flow<Unit>

    suspend fun syncedItems(): List<SyncedItem>

    suspend fun server(): KnownServer

    /** Forgets what the server has, because it is another one or has lost data. */
    suspend fun startOver(instanceId: String)

    /** @param deleted items whose deletion the server knows of now. */
    suspend fun saveSynced(synced: List<SyncedItem>, deleted: List<SyncedItem>, latestRevision: Long)
}
