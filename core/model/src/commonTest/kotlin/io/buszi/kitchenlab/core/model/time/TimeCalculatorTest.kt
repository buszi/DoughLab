package io.buszi.kitchenlab.core.model.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZoneContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class TimeCalculatorTest {

    private val morning = Instant.parse("2026-12-22T09:00:00Z") // 10:00 in Warsaw
    private val dinner = LocalTime(19, 0)

    private fun calculator(zoneId: String = "Europe/Warsaw") = TimeCalculator(
        clock = object : Clock { override fun now() = morning },
        timeZoneProvider = { TimeZoneContext.System.get(zoneId) },
    )

    @Test
    fun findsTheNextTimeOfDay() {
        val calculator = calculator()

        assertEquals(Instant.parse("2026-12-22T18:00:00Z"), calculator.nextAt(dinner, calculator.now() + 5.hours))
        assertEquals(Instant.parse("2026-12-22T18:00:00Z"), calculator.nextAt(dinner, calculator.now() + 9.hours))
        assertEquals(Instant.parse("2026-12-23T18:00:00Z"), calculator.nextAt(dinner, calculator.now() + 10.hours))
        assertEquals(Instant.parse("2026-12-24T18:00:00Z"), calculator.nextAt(dinner, calculator.now() + 48.hours))
    }

    @Test
    fun usesTheProvidedTimeZone() {
        assertEquals(Instant.parse("2026-12-22T10:00:00Z"), calculator("Asia/Tokyo").nextAt(dinner, morning))
    }

    @Test
    fun convertsToAndFromLocalTime() {
        val local = LocalDateTime(2026, 12, 22, 10, 0)

        assertEquals(local, calculator().toLocal(morning))
        assertEquals(morning, calculator().toInstant(local))
    }

    @Test
    fun movingByADayKeepsTheClockTimeAcrossDaylightSaving() {
        val saturday = Instant.parse("2027-03-27T18:00:00Z") // 19:00, clocks go forward that night

        assertEquals(Instant.parse("2027-03-28T17:00:00Z"), calculator().plusDays(saturday, 1))
        assertEquals(saturday, calculator().plusDays(Instant.parse("2027-03-28T17:00:00Z"), -1))
    }
}
