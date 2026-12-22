package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.dough.DoughPortion
import kotlinx.serialization.Serializable

/** Ingredients to weigh out, rounded to 0.01 g. The yeast is fresh. */
@Serializable
data class DoughAmounts(
    val flourGrams: Double,
    val waterGrams: Double,
    val saltGrams: Double,
    val freshYeastGrams: Double,
    val oliveOilGrams: Double,
)

internal fun DoughPortion.toAmounts() = DoughAmounts(
    flourGrams = flourGrams.rounded(),
    waterGrams = waterGrams.rounded(),
    saltGrams = saltGrams.rounded(),
    freshYeastGrams = yeastGrams.rounded(),
    oliveOilGrams = oilGrams.rounded(),
)
