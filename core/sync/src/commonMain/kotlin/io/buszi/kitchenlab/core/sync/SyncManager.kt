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

    /**
     * Null without a server. The files of photos wait for Wi-Fi.
     *
     * @param photosOnAnyNetwork whether the user wants them copied now, also without Wi-Fi.
     */
    suspend fun sync(photosOnAnyNetwork: Boolean = false): SyncResult?

    /** Copies the files of photos also without Wi-Fi. Goes on in the background if it is cancelled or fails. */
    suspend fun syncPhotosNow(): SyncResult?

    /** Has changes sent shortly after they were made. Runs until it is cancelled. */
    suspend fun syncAfterChanges()

    fun observeWaiting(): Flow<Waiting>
}
