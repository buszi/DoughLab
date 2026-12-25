package io.buszi.kitchenlab.core.sync

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class SyncStateTest {
    private val now = Instant.parse("2026-12-25T10:00:00Z")
    private val failing = SyncState("https://example.com", connectedAt = now - 30.days, lastSyncedAt = now - 3.days, failure = SyncFailure.UNREACHABLE)

    @Test
    fun isOverdueAfterThreeDaysOfFailing() {
        assertTrue(failing.isOverdue(now))
        assertFalse(failing.isOverdue(now - 1.hours))
        assertTrue(failing.copy(lastSyncedAt = null).isOverdue(now))
        // The phone was only off for a while.
        assertFalse(failing.copy(failure = null).isOverdue(now))
        assertFalse(SyncState().isOverdue(now))
    }
}
