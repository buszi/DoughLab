package io.buszi.kitchenlab.core.sync

import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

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

    @Test
    fun aCopyIsOverdueIfItWasOldAtTheLastSync() {
        val time = TimeCalculator(object : Clock { override fun now() = now }, timeZoneProvider = { TimeZone.UTC })
        val synced = SyncState("https://example.com", lastSyncedAt = now)
        assertTrue(synced.copy(lastCopyDate = LocalDate(2026, 12, 22)).isCopyOverdue(time))
        assertFalse(synced.copy(lastCopyDate = LocalDate(2026, 12, 23)).isCopyOverdue(time))
        // An older server or one without copies.
        assertFalse(synced.isCopyOverdue(time))
        // The phone hasn't asked since.
        assertFalse(synced.copy(lastSyncedAt = now - 9.days, lastCopyDate = LocalDate(2026, 12, 15)).isCopyOverdue(time))
    }
}
