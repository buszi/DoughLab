package io.buszi.kitchenlab.core.math.dough

/** Ingredients to weigh out, in grams. */
data class DoughPortion(
    val flourGrams: Double,
    val waterGrams: Double,
    val saltGrams: Double,
    val yeastGrams: Double,
    val oilGrams: Double = 0.0,
) {
    val totalGrams: Double get() = flourGrams + waterGrams + saltGrams + yeastGrams + oilGrams
}
