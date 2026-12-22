package io.buszi.doughlab.core.pizza.yeast

import kotlin.math.exp
import kotlin.math.pow

/**
 * Fresh yeast needed for a direct dough, as a percentage of flour.
 *
 * Uses TXCraig1's baker's yeast prediction model (pizzamaking.com, topic 26831), the chart most
 * Neapolitan dough calculators are built on. Yeast speed follows the growth curve of Gänzle, Ehmann
 * & Hammes (1998) with Craig's fitted coefficients. Dough is treated as being at the given
 * temperature right away, so time spent cooling down and warming up is not modelled.
 *
 * Real doughs vary with flour, salt and fridge, so treat the result as a starting point. AVPN's own
 * examples (2008 regulations, 23 °C) use roughly half as much.
 */
object YeastEstimator {
    // rate(T) = x^B * e^(C * x), where x = 45 - T. The published scale factor cancels out.
    private const val MAX_GROWTH_CELSIUS = 45.0
    private const val B = 2.037020784
    private const val C = -0.198964236

    // Anchor: 0.048% instant yeast is ready in 12 h at 70 °F.
    private const val ANCHOR_CELSIUS = 21.1111
    private const val ANCHOR_HOURS = 12.0
    private const val ANCHOR_INSTANT_PERCENT = 0.048
    private const val EXPONENT = -1.6

    /** AVPN and Craig both use 3 g of fresh yeast for 1 g of dry. */
    private const val FRESH_PER_INSTANT = 3.0

    private val FRESH_PERCENT = 0.01..3.0

    fun freshYeastPercent(fermentation: FermentationProfile): Double {
        val hours = with(fermentation) {
            roomHours * relativeRate(roomCelsius) + coldHours * relativeRate(coldCelsius)
        }
        val instantPercent = ANCHOR_INSTANT_PERCENT * (hours / ANCHOR_HOURS).pow(EXPONENT)
        return (instantPercent * FRESH_PER_INSTANT).coerceIn(FRESH_PERCENT)
    }

    /** Yeast speed compared with the anchor temperature. */
    private fun relativeRate(celsius: Double): Double = rate(celsius) / rate(ANCHOR_CELSIUS)

    private fun rate(celsius: Double): Double {
        val x = MAX_GROWTH_CELSIUS - celsius
        return x.pow(B) * exp(C * x)
    }
}
