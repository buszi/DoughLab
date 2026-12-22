package io.buszi.doughlab.core.pizza.dough

/** Ingredients to weigh out, in grams. */
data class DoughPortion(
    val flourGrams: Double,
    val waterGrams: Double,
    val saltGrams: Double,
    val yeastGrams: Double,
) {
    val totalGrams: Double get() = flourGrams + waterGrams + saltGrams + yeastGrams
}
