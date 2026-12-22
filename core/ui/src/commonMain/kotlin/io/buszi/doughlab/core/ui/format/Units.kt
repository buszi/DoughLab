package io.buszi.doughlab.core.ui.format

import androidx.compose.runtime.Composable
import io.buszi.doughlab.core.ui.resources.Res
import io.buszi.doughlab.core.ui.resources.unit_celsius
import io.buszi.doughlab.core.ui.resources.unit_centimeters
import io.buszi.doughlab.core.ui.resources.unit_grams
import io.buszi.doughlab.core.ui.resources.unit_hours
import io.buszi.doughlab.core.ui.resources.unit_percent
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
