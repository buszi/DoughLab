package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * What the user can know about syncing.
 *
 * @property serverUrl null if they have no server.
 * @property lastCopyDate when the server made its last encrypted copy, as of the last sync. Null if it hasn't made any.
 */
data class SyncState(
    val serverUrl: String? = null,
    val isSyncing: Boolean = false,
    val connectedAt: Instant? = null,
    val lastSyncedAt: Instant? = null,
    val failure: SyncFailure? = null,
    val refusedCount: Int = 0,
    val lastCopyDate: LocalDate? = null,
) {
    /** Whether syncing has failed for so long that the user should know. */
    fun isOverdue(now: Instant): Boolean {
        val lastGood = lastSyncedAt ?: connectedAt ?: return false
        return failure != null && now - lastGood >= OVERDUE_AFTER
    }

    /** Whether the server's copies had stopped by the last sync. Later ones aren't known, so they don't count. */
    fun isCopyOverdue(time: TimeCalculator): Boolean {
        val syncedOn = lastSyncedAt?.let(time::toLocal)?.date ?: return false
        return lastCopyDate != null && lastCopyDate.daysUntil(syncedOn) >= OVERDUE_AFTER.inWholeDays
    }

    private companion object {
        val OVERDUE_AFTER = 3.days
    }
}
