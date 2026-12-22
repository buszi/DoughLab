package io.buszi.doughlab.core.ai.model

import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import kotlinx.serialization.Serializable

/**
 * @property total everything to weigh out.
 * @property biga what to mix first, or null for a direct dough. Already part of [total].
 * @property finalDough what to add to the biga, or the same as [total] when there is none.
 * @property doughPerPanGrams how much risen dough each pan gets, in the order they were given. Empty for dough balls.
 */
@Serializable
data class DoughCalculation(
    val plannerId: String,
    val totalDoughGrams: Double,
    val hydrationPercent: Double,
    val total: DoughAmounts,
    val biga: DoughAmounts?,
    val finalDough: DoughAmounts,
    val doughPerPanGrams: List<Double>,
)

internal fun PizzaConfig.toCalculation(): DoughCalculation {
    val dough = calculate()
    return DoughCalculation(
        plannerId = plannerId,
        totalDoughGrams = dough.total.totalGrams.rounded(),
        hydrationPercent = dough.effectiveHydrationPercent.rounded(),
        total = dough.total.toAmounts(),
        biga = dough.biga?.toAmounts(),
        finalDough = dough.finalDough.toAmounts(),
        doughPerPanGrams = when (style) {
            PizzaStyle.NAPOLETANA -> emptyList()
            PizzaStyle.TEGLIA -> teglia.pans.map { teglia.doughWeightFor(it).rounded() }
        },
    )
}
