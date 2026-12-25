package io.buszi.kitchenlab.core.database.sync

/** Everything the app saves, in the form it is synced in, and what the server already has of it. */
interface SyncStore {
    suspend fun items(): List<SyncItem>

    suspend fun syncedItems(): List<SyncedItem>

    suspend fun server(): KnownServer

    /** Forgets what the server has, because it is another one or has lost data. */
    suspend fun startOver(instanceId: String)

    /** @param deleted items whose deletion the server knows of now. */
    suspend fun saveSynced(synced: List<SyncedItem>, deleted: List<SyncedItem>, latestRevision: Long)
}
