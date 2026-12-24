package io.buszi.kitchenlab.core.ui.format

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class CountdownTextTest {
    @Test
    fun showsMinutesAndSeconds() {
        assertEquals("20:00", countdownText(20.minutes))
        assertEquals("4:05", countdownText(4.minutes + 5.seconds))
        assertEquals("0:09", countdownText(9.seconds))
    }

    @Test
    fun showsHoursOnlyWhenThereAreAny() {
        assertEquals("1:00:00", countdownText(1.hours))
        assertEquals("12:03:04", countdownText(12.hours + 3.minutes + 4.seconds))
    }

    @Test
    fun reachesZeroOnlyAtTheEnd() {
        assertEquals("0:01", countdownText(1.milliseconds))
        assertEquals("1:00", countdownText(59.seconds + 1.milliseconds))
        assertEquals("0:00", countdownText(Duration.ZERO))
        assertEquals("0:00", countdownText((-5).seconds))
    }
}
