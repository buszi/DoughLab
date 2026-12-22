package io.buszi.kitchenlab.core.pizza.teglia

import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughFormula
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator

object TegliaCalculator {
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
        return (percent * YeastEstimator.PAN_FACTOR).coerceAtMost(YeastEstimator.FRESH_PERCENT.endInclusive)
    }
}
