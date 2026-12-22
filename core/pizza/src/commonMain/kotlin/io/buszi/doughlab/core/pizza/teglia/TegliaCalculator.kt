package io.buszi.doughlab.core.pizza.teglia

import io.buszi.doughlab.core.pizza.dough.DoughBreakdown
import io.buszi.doughlab.core.pizza.dough.DoughFormula
import io.buszi.doughlab.core.pizza.yeast.YeastEstimator

object TegliaCalculator {
    fun calculate(input: TegliaInput): DoughBreakdown = DoughFormula(
        hydrationPercent = input.hydrationPercent,
        saltPercent = input.saltPercent,
        oilPercent = input.oilPercent,
        yeastPercent = input.yeastPercentOverride ?: YeastEstimator.freshYeastPercent(input.fermentation),
        bigaFlourPercent = null,
    ).breakdown(totalWeightGrams = input.doughWeightGrams)
}
