package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.DoughCalculation

/** A calculated pizza dough. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class AppFunctionDoughCalculation(
    /** The weight of the whole dough in grams. */
    val totalDoughGrams: Double,
    /** Water as a percentage of flour weight. */
    val hydrationPercent: Double,
    /** Everything to weigh out for the dough. */
    val total: AppFunctionDoughAmounts,
    /** The part of the total to mix first as the biga. Null for a direct dough. */
    val biga: AppFunctionDoughAmounts?,
    /** The part of the total to add to the ripe biga. Same as the total for a direct dough. */
    val finalDough: AppFunctionDoughAmounts,
    /** Grams of dough for each pan, in the order the pans were given. Empty for dough balls. */
    val doughPerPanGrams: DoubleArray,
)

internal fun DoughCalculation.toAppFunction() = AppFunctionDoughCalculation(
    totalDoughGrams = totalDoughGrams,
    hydrationPercent = hydrationPercent,
    total = total.toAppFunction(),
    biga = biga?.toAppFunction(),
    finalDough = finalDough.toAppFunction(),
    doughPerPanGrams = doughPerPanGrams.toDoubleArray(),
)
