package io.buszi.doughlab.core.planner.calculator

import io.buszi.doughlab.core.math.dough.Biga
import io.buszi.doughlab.core.math.dough.DoughBreakdown
import io.buszi.doughlab.core.math.dough.DoughConfig
import kotlin.time.Instant

/**
 * @property yeastPercent what the yeast stepper shows: relative to the biga's flour when there is a
 * biga, otherwise to all the flour.
 * @property startAt when the first step has to begin.
 * @property isStartInPast the chosen bake time can no longer be met.
 */
data class CalculatorUiState<out C : DoughConfig>(
    val config: C,
    val breakdown: DoughBreakdown,
    val yeastPercent: Double,
    val startAt: Instant,
    val bakeAt: Instant,
    val isStartInPast: Boolean,
)

internal fun <C : DoughConfig> calculatorUiState(config: C, bakeAt: Instant, now: Instant): CalculatorUiState<C> {
    val breakdown = config.calculate()
    val startAt = config.timeline(bakeAt).startAt
    return CalculatorUiState(
        config = config,
        breakdown = breakdown,
        yeastPercent = config.yeastPercentOverride ?: if (config.usesBiga) Biga.FRESH_YEAST_PERCENT else breakdown.yeastPercent,
        startAt = startAt,
        bakeAt = bakeAt,
        isStartInPast = startAt < now,
    )
}
