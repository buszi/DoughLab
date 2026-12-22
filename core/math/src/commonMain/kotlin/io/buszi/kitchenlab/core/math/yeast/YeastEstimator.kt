package io.buszi.kitchenlab.core.math.yeast

import kotlin.math.exp
import kotlin.math.pow

/**
 * Fresh yeast needed for a direct dough, as a percentage of flour.
 *
 * Uses the empirical formula common in Italian pizza calculators, as published on
 * massimodesantis.com/calcolatore-impasti-pizza-e-focaccia.html. An hour in the fridge counts as a
 * tenth of an hour at room temperature. The formula ignores the fridge's temperature; here that tenth
 * holds at 4 °C and is scaled for other temperatures.
 *
 * Real doughs vary with flour and fridge, so treat the result as a starting point. TXCraig1's chart,
 * the other widely used model, gives about a third more for a three-day dough.
 */
object YeastEstimator {
    private const val FRIDGE_HOUR = 0.1
    private const val FRIDGE_CELSIUS = 4.0

    /** Above this the formula would ask for more yeast again, so its author caps it here. */
    private const val MAX_HYDRATION_PERCENT = 4.2 / 0.061

    /** Allowed doses of fresh yeast. */
    val FRESH_PERCENT = 0.01..3.0

    /** The formula's author doubles the dose for doughs baked in a pan. */
    const val PAN_FACTOR = 2.0

    fun freshYeastPercent(
        fermentation: FermentationProfile,
        hydrationPercent: Double,
        saltPercent: Double,
        oilPercent: Double = 0.0,
    ): Double {
        val hours = with(fermentation) {
            roomHours + coldHours * FRIDGE_HOUR * growthRate(coldCelsius) / growthRate(FRIDGE_CELSIUS)
        }
        val saltPerLiter = saltPercent / hydrationPercent * 1000
        val oilPerLiter = oilPercent / hydrationPercent * 1000
        val hydration = hydrationPercent.coerceAtMost(MAX_HYDRATION_PERCENT)

        val inhibition = (1 + saltPerLiter / 200) * (1 + oilPerLiter / 300)
        val waterFactor = 4.2 * hydration - 80 - 0.0305 * hydration * hydration
        val yeastPerFlour = 2250 * inhibition / (waterFactor * fermentation.roomCelsius.pow(2.5) * hours.pow(1.2))
        return (yeastPerFlour * 100).coerceIn(FRESH_PERCENT)
    }

    /** Yeast growth curve of Gänzle, Ehmann & Hammes (1998) with TXCraig1's coefficients, unscaled. */
    private fun growthRate(celsius: Double): Double {
        val x = 45 - celsius
        return x.pow(2.037020784) * exp(-0.198964236 * x)
    }
}
