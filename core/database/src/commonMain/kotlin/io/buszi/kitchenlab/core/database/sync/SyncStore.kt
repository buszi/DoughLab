package io.buszi.kitchenlab.core.database.sync

import kotlinx.coroutines.flow.Flow

/** Everything the app saves, in the form it is synced in, and what the server already has of it. */
interface SyncStore {
    suspend fun items(): List<SyncItem>

    /** Emits at once, and then after every change that could concern [items]. */
    fun observeChanges(): Flow<Unit>

    suspend fun syncedItems(): List<SyncedItem>

    /** Nothing else changes the database meanwhile, and nothing in [block] is saved if it fails. */
    suspend fun <T> inTransaction(block: suspend () -> T): T

    /**
     * Puts the items in place of those on the phone. A photo is left out if what it belongs to isn't here.
     *
     * @return those that can't be read and so were left alone.
     */
    suspend fun apply(received: List<ReceivedItem>): List<ReceivedItem>

    /** @param revision up to which everything on the server is known now. */
    suspend fun savePulled(revision: Long)

    suspend fun server(): KnownServer

    /** Forgets what the server has, because it is another one or has lost data. */
    suspend fun startOver(instanceId: String)

    /** @param deleted items whose deletion the server knows of now. */
    suspend fun saveSynced(synced: List<SyncedItem>, deleted: List<SyncedItem>, latestRevision: Long)

    /** Of all photos the phone knows, whether or not their files are here. */
    suspend fun photoIds(): Set<String>

    /** The photos whose files the server has, as far as the phone knows. */
    suspend fun photoIdsOnServer(): Set<String>

    /** Instead of those known before. */
    suspend fun savePhotosOnServer(photoIds: Set<String>)

    suspend fun addPhotoOnServer(photoId: String)

    /** Like [observeChanges], for [photoIds] and [photoIdsOnServer]. */
    fun observePhotos(): Flow<Unit>
}
