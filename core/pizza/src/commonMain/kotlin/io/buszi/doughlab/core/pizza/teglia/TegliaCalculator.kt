package io.buszi.doughlab.core.pizza.teglia

import io.buszi.doughlab.core.pizza.dough.DoughBreakdown
import io.buszi.doughlab.core.pizza.dough.DoughFormula
import io.buszi.doughlab.core.pizza.yeast.YeastEstimator

object TegliaCalculator {
    /** The yeast formula's author doubles the dose for pan pizza. */
    private const val YEAST_FACTOR = 2.0

    fun calculate(input: TegliaInput): DoughBreakdown = DoughFormula(
        hydrationPercent = input.hydrationPercent,
        saltPercent = input.saltPercent,
        oilPercent = input.oilPercent,
        yeastPercent = input.yeastPercentOverride ?: estimatedYeastPercent(input),
        bigaFlourPercent = null,
    ).breakdown(totalWeightGrams = input.doughWeightGrams)

    private fun estimatedYeastPercent(input: TegliaInput): Double {
        val percent = YeastEstimator.freshYeastPercent(
            fermentation = input.fermentation,
            hydrationPercent = input.hydrationPercent,
            saltPercent = input.saltPercent,
            oilPercent = input.oilPercent,
        )
        return (percent * YEAST_FACTOR).coerceAtMost(TegliaInput.YEAST_PERCENT.endInclusive)
    }
}
