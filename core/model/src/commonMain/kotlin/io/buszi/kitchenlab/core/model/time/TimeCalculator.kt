package io.buszi.kitchenlab.core.model.time

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.koin.core.annotation.Single
import kotlin.time.Clock
import kotlin.time.Instant

/** The current time and calendar calculations in the user's time zone. Tests pass a fixed clock and zone. */
@Single
class TimeCalculator(
    private val clock: Clock,
    private val timeZoneProvider: TimeZoneProvider,
) {
    fun now(): Instant = clock.now()

    /** The current time now and at the start of every minute, which is when plan steps begin. */
    fun everyMinute(): Flow<Instant> = every(60_000L)

    /** The current time now and at the start of every second, for a countdown. */
    fun everySecond(): Flow<Instant> = every(1_000L)

    private fun every(milliseconds: Long): Flow<Instant> = flow {
        while (true) {
            val now = now()
            emit(now)
            delay(milliseconds - now.toEpochMilliseconds().mod(milliseconds))
        }
    }

    /** The first moment, no earlier than [notBefore], when clocks show [time]. */
    fun nextAt(time: LocalTime, notBefore: Instant): Instant {
        val earliest = toLocal(notBefore)
        val date = if (earliest.time <= time) earliest.date else earliest.date.plusDays(1)
        return toInstant(LocalDateTime(date, time))
    }

    /** Keeps the clock time when daylight saving changes in between. */
    fun plusDays(instant: Instant, days: Int): Instant {
        val local = toLocal(instant)
        return toInstant(LocalDateTime(local.date.plusDays(days), local.time))
    }

    /** What clocks show at [instant]. */
    fun toLocal(instant: Instant): LocalDateTime = instant.toLocalDateTime(timeZoneProvider.current())

    fun toInstant(local: LocalDateTime): Instant =
        local.toInstant(timeZoneProvider.current(), TransitionHandler.USE_OFFSET_BEFORE)

    private fun LocalDate.plusDays(days: Int): LocalDate = plus(DatePeriod(days = days))
}
