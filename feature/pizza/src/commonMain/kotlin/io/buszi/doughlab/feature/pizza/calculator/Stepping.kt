package io.buszi.doughlab.feature.pizza.calculator

import io.buszi.doughlab.core.pizza.yeast.FermentationProfile
import io.buszi.doughlab.core.pizza.yeast.FermentationProfile.Companion.MIN_RISE_HOURS
import kotlin.math.roundToLong

internal fun Int.step(by: Int, range: IntRange): Int = (this + by).coerceIn(range)

/** Rounded to hundredths, so that repeated steps don't drift. */
internal fun Double.step(by: Double, range: ClosedFloatingPointRange<Double>): Double =
    (((this + by) * 100).roundToLong() / 100.0).coerceIn(range)

/** Changes only the fridge time, so the total can't get shorter than both rises. */
internal fun FermentationProfile.withTotalHours(hours: Double): FermentationProfile =
    copy(totalHours = hours.coerceIn(roomHours, FermentationProfile.TOTAL_HOURS.endInclusive))

/** Takes the time from the fridge, or gives it back. */
internal fun FermentationProfile.stepFirstRise(by: Double): FermentationProfile =
    copy(firstRiseHours = firstRiseHours.step(by, MIN_RISE_HOURS..totalHours - finalRiseHours))

/** Takes the time from the fridge, or gives it back. */
internal fun FermentationProfile.stepFinalRise(by: Double): FermentationProfile =
    copy(finalRiseHours = finalRiseHours.step(by, MIN_RISE_HOURS..totalHours - firstRiseHours))
