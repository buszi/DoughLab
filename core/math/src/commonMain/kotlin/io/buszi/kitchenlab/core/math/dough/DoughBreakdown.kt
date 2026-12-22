package io.buszi.kitchenlab.core.math.dough

/**
 * @property total everything to weigh out; equals [biga] plus [finalDough].
 * @property biga null for a direct dough. Holds all the yeast.
 * @property finalDough what is added to the biga, or the whole dough when there is none.
 */
data class DoughBreakdown(
    val total: DoughPortion,
    val biga: DoughPortion?,
    val finalDough: DoughPortion,
) {
    val effectiveHydrationPercent: Double get() = total.waterGrams / total.flourGrams * 100.0

    /** Fresh yeast relative to all the flour, also when it is mixed into a biga. */
    val yeastPercent: Double get() = total.yeastGrams / total.flourGrams * 100.0
}
