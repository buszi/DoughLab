package io.buszi.kitchenlab.core.database

import kotlin.time.Clock
import kotlin.time.Instant

/** Stands still until a test moves it. */
class TestClock : Clock {
    var now = Instant.parse("2026-12-25T10:00:00Z")
    override fun now() = now
}
