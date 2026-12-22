package io.buszi.doughlab.core.model.time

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
    fun everyMinute(): Flow<Instant> = flow {
        while (true) {
            val now = now()
            emit(now)
            delay(60_000 - now.toEpochMilliseconds().mod(60_000L))
        }
    }

    /** The first moment, no earlier than [notBefore], when clocks show [time]. */
    fun nextAt(time: LocalTime, notBefore: Instant): Instant {
        val earliest = notBefore.toLocal()
        val date = if (earliest.time <= time) earliest.date else earliest.date.plusDays(1)
        return LocalDateTime(date, time).toInstant()
    }

    /** Keeps the clock time when daylight saving changes in between. */
    fun plusDays(instant: Instant, days: Int): Instant {
        val local = instant.toLocal()
        return LocalDateTime(local.date.plusDays(days), local.time).toInstant()
    }

    private fun LocalDate.plusDays(days: Int): LocalDate = plus(DatePeriod(days = days))

    private fun Instant.toLocal(): LocalDateTime = toLocalDateTime(timeZoneProvider.current())

    private fun LocalDateTime.toInstant(): Instant =
        toInstant(timeZoneProvider.current(), TransitionHandler.USE_OFFSET_BEFORE)
}
