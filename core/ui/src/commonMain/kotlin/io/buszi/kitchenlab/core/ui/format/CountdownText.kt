package io.buszi.kitchenlab.core.ui.format

import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.DurationUnit

/** "4:05" or "1:20:00", the same in every language. Rounded up, so that it reaches 0:00 only at the end. */
fun countdownText(remaining: Duration): String {
    val seconds = ceil(remaining.toDouble(DurationUnit.SECONDS)).toLong().coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = seconds / 60 % 60
    val rest = (seconds % 60).toString().padStart(2, '0')
    return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$rest" else "$minutes:$rest"
}
