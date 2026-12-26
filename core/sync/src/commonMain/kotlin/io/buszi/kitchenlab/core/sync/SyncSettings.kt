package io.buszi.kitchenlab.core.sync

import kotlinx.serialization.Serializable

/**
 * The connection to the user's server and how the last sync went.
 *
 * @property connectedAtEpochMillis when the user entered [address].
 * @property lastSyncedAtEpochMillis when everything was last sent, or null if it never was.
 * @property failure why the last sync failed, or null if it didn't.
 * @property refusedCount as in [SyncResult.Done].
 * @property lastCopyDate as in [SyncResult.Done].
 */
@Serializable
data class SyncSettings(
    val address: SyncAddress,
    val connectedAtEpochMillis: Long,
    val lastSyncedAtEpochMillis: Long? = null,
    val failure: SyncFailure? = null,
    val refusedCount: Int = 0,
    val lastCopyDate: String? = null,
)
