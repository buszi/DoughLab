package io.buszi.kitchenlab.core.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.number_decimal_separator
import io.buszi.kitchenlab.core.ui.resources.number_grouping_separator
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong

class NumberFormat(private val decimalSeparator: String, private val groupingSeparator: String) {

    /** Rounds to at most [decimals] places and drops trailing zeros: 65.0 is "65", 2.80 is "2.8". */
    fun format(value: Double, decimals: Int = 0): String {
        var scale = 1L
        repeat(decimals) { scale *= 10 }
        val scaled = (abs(value) * scale).roundToLong()
        val whole = (scaled / scale).toString().reversed().chunked(3).joinToString(groupingSeparator.reversed()).reversed()
        val fraction = if (decimals == 0) "" else (scaled % scale).toString().padStart(decimals, '0').trimEnd('0')
        val sign = if (value < 0 && scaled > 0) "-" else ""
        return sign + whole + if (fraction.isEmpty()) "" else decimalSeparator + fraction
    }

    /** Without grouping, to be edited in a text field. */
    fun formatInput(value: Double, decimals: Int = 1): String = NumberFormat(decimalSeparator, groupingSeparator = "").format(value, decimals)

    /** Whole grams, tenths below 100 g, and hundredths below 1 g, where a tenth of yeast matters. */
    fun formatGrams(grams: Double): String = format(
        value = grams,
        decimals = when {
            grams < 0.995 -> 2
            grams < 99.95 -> 1
            else -> 0
        },
    )
}

@Composable
fun rememberNumberFormat(): NumberFormat {
    val decimal = stringResource(Res.string.number_decimal_separator)
    val grouping = stringResource(Res.string.number_grouping_separator)
    return remember(decimal, grouping) { NumberFormat(decimal, grouping) }
}
