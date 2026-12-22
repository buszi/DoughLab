package io.buszi.kitchenlab.core.ai.usecase

import kotlinx.datetime.LocalDateTime

/** Such as "Friday 2026-12-25 18:00". Small models can't tell the day of the week from a date. */
fun LocalDateTime.toModelText(): String {
    val day = dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
    return "$day $date ${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}
