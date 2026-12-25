package io.buszi.kitchenlab.core.sync

import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

/** What the user can know about syncing. @property serverUrl null if they have no server. */
data class SyncState(
    val serverUrl: String? = null,
    val isSyncing: Boolean = false,
    val connectedAt: Instant? = null,
    val lastSyncedAt: Instant? = null,
    val failure: SyncFailure? = null,
    val refusedCount: Int = 0,
) {
    /** Whether syncing has failed for so long that the user should know. */
    fun isOverdue(now: Instant): Boolean {
        val lastGood = lastSyncedAt ?: connectedAt ?: return false
        return failure != null && now - lastGood >= OVERDUE_AFTER
    }

    private companion object {
        val OVERDUE_AFTER = 3.days
    }
}
