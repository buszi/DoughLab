package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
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

internal fun DoughConfig.toCalculation(): DoughCalculation {
    val dough = calculate()
    return DoughCalculation(
        plannerId = plannerId,
        totalDoughGrams = dough.total.totalGrams.rounded(),
        hydrationPercent = dough.effectiveHydrationPercent.rounded(),
        total = dough.total.toAmounts(),
        biga = dough.biga?.toAmounts(),
        finalDough = dough.finalDough.toAmounts(),
        doughPerPanGrams = (batch as? DoughBatch.Pans)?.gramsPerPan.orEmpty().map { it.rounded() },
    )
}
