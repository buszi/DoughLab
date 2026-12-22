package io.buszi.kitchenlab.core.ui.format

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.number_decimal_separator
import io.buszi.kitchenlab.core.ui.resources.number_grouping_separator
import io.buszi.kitchenlab.core.ui.resources.unit_celsius
import io.buszi.kitchenlab.core.ui.resources.unit_centimeters
import io.buszi.kitchenlab.core.ui.resources.unit_grams
import io.buszi.kitchenlab.core.ui.resources.unit_hours
import io.buszi.kitchenlab.core.ui.resources.unit_minutes
import io.buszi.kitchenlab.core.ui.resources.unit_percent
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
fun gramsText(grams: Double): String = stringResource(Res.string.unit_grams, rememberNumberFormat().formatGrams(grams))

@Composable
fun percentText(percent: Double, decimals: Int = 1): String =
    stringResource(Res.string.unit_percent, rememberNumberFormat().format(percent, decimals))

@Composable
fun hoursText(hours: Double): String = stringResource(Res.string.unit_hours, rememberNumberFormat().format(hours, 1))

@Composable
fun celsiusText(celsius: Double): String =
    stringResource(Res.string.unit_celsius, rememberNumberFormat().format(celsius, 1))

@Composable
fun centimetersText(centimeters: Double): String =
    stringResource(Res.string.unit_centimeters, rememberNumberFormat().format(centimeters, 1))

/** "20 min", "2 h" or "1 h 40 min" */
@Composable
fun durationText(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return listOfNotNull(
        if (hours > 0) hoursText(hours.toDouble()) else null,
        if (rest > 0 || hours == 0) stringResource(Res.string.unit_minutes, rest) else null,
    ).joinToString(" ")
}

/** [percentText] for use outside of Compose. */
suspend fun loadPercentText(percent: Double, decimals: Int = 1): String {
    val format = NumberFormat(getString(Res.string.number_decimal_separator), getString(Res.string.number_grouping_separator))
    return getString(Res.string.unit_percent, format.format(percent, decimals))
}
