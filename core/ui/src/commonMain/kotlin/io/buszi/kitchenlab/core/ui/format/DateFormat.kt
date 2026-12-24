package io.buszi.kitchenlab.core.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.months_short
import io.buszi.kitchenlab.core.ui.resources.weekdays_short
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringArrayResource
import kotlin.time.Instant

/**
 * @param weekdays short names from Monday to Sunday.
 * @param months short names from January to December.
 */
class DateFormat(
    private val weekdays: List<String>,
    private val months: List<String>,
    private val timeZone: TimeZone,
) {
    /** "19:00" */
    fun time(instant: Instant): String = local(instant).run { "${twoDigits(hour)}:${twoDigits(minute)}" }

    /** "Sat 26 Dec" */
    fun day(instant: Instant): String = local(instant).run { "${weekday()} $day ${months.getOrElse(month.number - 1) { "" }}" }

    /** "Sat 26 Dec 2026", for dates that can be long ago. */
    fun dayAndYear(instant: Instant): String = "${day(instant)} ${local(instant).year}"

    /** "Sat 19:00" */
    fun weekdayAndTime(instant: Instant): String = "${local(instant).weekday()} ${time(instant)}"

    private fun local(instant: Instant): LocalDateTime = instant.toLocalDateTime(timeZone)

    private fun LocalDateTime.weekday(): String = weekdays.getOrElse(dayOfWeek.isoDayNumber - 1) { "" }

    private fun twoDigits(number: Int): String = number.toString().padStart(2, '0')
}

@Composable
fun rememberDateFormat(): DateFormat {
    val weekdays = stringArrayResource(Res.array.weekdays_short)
    val months = stringArrayResource(Res.array.months_short)
    return remember(weekdays, months) { DateFormat(weekdays, months, TimeZoneContext.System.currentTimeZone()) }
}
