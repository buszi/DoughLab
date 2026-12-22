package io.buszi.kitchenlab.core.planner.calculator

import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfig

/**
 * @property yeastPercent what the yeast stepper shows: relative to the biga's flour when there is a
 * biga, otherwise to all the flour.
 */
data class CalculatorUiState<out C : DoughConfig>(
    val config: C,
    val breakdown: DoughBreakdown,
    val yeastPercent: Double,
)

internal fun <C : DoughConfig> calculatorUiState(config: C): CalculatorUiState<C> {
    val breakdown = config.calculate()
    return CalculatorUiState(
        config = config,
        breakdown = breakdown,
        yeastPercent = config.yeastPercentOverride ?: if (config.usesBiga) Biga.FRESH_YEAST_PERCENT else breakdown.yeastPercent,
    )
}
