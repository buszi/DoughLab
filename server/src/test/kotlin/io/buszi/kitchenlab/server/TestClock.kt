package io.buszi.kitchenlab.server

import kotlin.time.Clock
import kotlin.time.Instant

class TestClock(var time: Instant = Instant.parse("2026-12-25T12:00:00Z")) : Clock {
    override fun now(): Instant = time
}
