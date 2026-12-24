package io.buszi.kitchenlab.core.model.timer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class KitchenTimersTest {

    private val now = Instant.parse("2026-12-24T12:00:00Z")
    private val timers = KitchenTimers()
        .started("1", "Stock", 20.minutes, now)
        .started("1", "Barley", 5.minutes, now + 1.minutes)

    private val KitchenTimers.titles get() = all.map { it.title }

    @Test
    fun severalRunAtOnce() {
        assertEquals(listOf("Stock", "Barley"), timers.titles)
        assertEquals(listOf(1, 2), timers.all.map { it.id })
        assertEquals(listOf(18.minutes, 4.minutes), timers.all.map { it.remainingAt(now + 2.minutes) })
    }

    @Test
    fun needsADuration() {
        assertFailsWith<IllegalArgumentException> { timers.started("1", "Stock", Duration.ZERO, now) }
    }

    @Test
    fun ringsFromItsEndUntilItIsStopped() {
        val end = now + 6.minutes
        assertEquals(emptyList(), timers.ringingAt(end - 1.seconds))
        assertEquals(listOf("Barley"), timers.ringingAt(end).map { it.title })
        assertEquals(listOf("Stock", "Barley"), timers.ringingAt(now + 60.minutes).map { it.title })
        assertEquals(Duration.ZERO, timers.all.last().remainingAt(now + 60.minutes))
        assertEquals(listOf("Stock"), timers.stopped(2).ringingAt(now + 60.minutes).map { it.title })
    }

    @Test
    fun timeIsAddedToWhatIsLeft() {
        val extended = timers.extended(1, 1.minutes, now + 2.minutes)
        assertEquals(now + 21.minutes, extended.all.first().endsAt)
        assertEquals(20.minutes, extended.all.first().duration)
        assertEquals(timers.all.last(), extended.all.last())
    }

    @Test
    fun aRingingOneGetsTheWholeAddedTime() {
        val late = now + 10.minutes
        val extended = timers.extended(2, 1.minutes, late)
        assertEquals(emptyList(), extended.ringingAt(late))
        assertEquals(late + 1.minutes, extended.all.last().endsAt)
    }

    @Test
    fun knowsWhenTheNextOneEnds() {
        assertEquals(now + 6.minutes, timers.nextEndAfter(now))
        assertEquals(now + 20.minutes, timers.nextEndAfter(now + 6.minutes))
        assertNull(timers.nextEndAfter(now + 20.minutes))
    }

    @Test
    fun finishingARecipeStopsOnlyItsTimers() {
        val both = timers.started("2", "Pasta", 9.minutes, now)
        assertEquals(listOf("Pasta"), both.stoppedFor("1").titles)
    }

    @Test
    fun oldOnesAreForgotten() {
        assertEquals(listOf("Stock"), timers.withoutEndedBefore(now + 7.minutes).titles)
    }
}
