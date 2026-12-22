package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.DoughAmounts

/** Dough ingredients to weigh out. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionDoughAmounts(
    /** Flour in grams. */
    val flourGrams: Double,
    /** Water in grams. */
    val waterGrams: Double,
    /** Salt in grams. */
    val saltGrams: Double,
    /** Fresh yeast in grams, not dry yeast. */
    val freshYeastGrams: Double,
    /** Olive oil for the dough in grams. */
    val oliveOilGrams: Double,
)

internal fun DoughAmounts.toAppFunction() =
    AppFunctionDoughAmounts(flourGrams, waterGrams, saltGrams, freshYeastGrams, oliveOilGrams)
