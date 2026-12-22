package io.buszi.kitchenlab.core.pizza.napoletana

import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughFormula
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator

object NapoletanaCalculator {
    fun calculate(input: NapoletanaInput): DoughBreakdown {
        val bigaFlourPercent = input.bigaFlourPercent.takeIf { input.prefermentMode == PrefermentMode.BIGA }
        val yeastPercent = if (bigaFlourPercent == null) {
            input.yeastPercentOverride
                ?: YeastEstimator.freshYeastPercent(input.fermentation, input.hydrationPercent, input.saltPercent)
        } else {
            (input.yeastPercentOverride ?: Biga.FRESH_YEAST_PERCENT) * bigaFlourPercent / 100.0
        }
        return DoughFormula(
            hydrationPercent = input.hydrationPercent,
            saltPercent = input.saltPercent,
            yeastPercent = yeastPercent,
            bigaFlourPercent = bigaFlourPercent,
        ).breakdown(totalWeightGrams = input.ballCount.toDouble() * input.ballWeightGrams)
    }
}
