package io.buszi.kitchenlab.core.ui.format

import kotlinx.datetime.TimeZoneContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class DateFormatTest {

    private val format = DateFormat(
        weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
        months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
        timeZone = TimeZoneContext.System.get("Europe/Warsaw"),
    )

    @Test
    fun showsLocalTime() {
        val instant = Instant.parse("2026-12-26T23:05:00Z")

        assertEquals("00:05", format.time(instant))
        assertEquals("Sun 27 Dec", format.day(instant))
        assertEquals("Sun 27 Dec 2026", format.dayAndYear(instant))
        assertEquals("Sun 00:05", format.weekdayAndTime(instant))
    }
}
