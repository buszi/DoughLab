package io.buszi.doughlab.feature.pizza.calculator.model

import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.dough.DoughBreakdown
import kotlin.time.Instant

/**
 * @property yeastPercent what the yeast stepper shows: relative to the biga's flour when there is a
 * biga, otherwise to all the flour.
 * @property startAt when the first step has to begin.
 * @property isStartInPast the chosen bake time can no longer be met.
 */
data class PizzaCalculatorUiState(
    val config: PizzaConfig,
    val breakdown: DoughBreakdown,
    val yeastPercent: Double,
    val startAt: Instant,
    val bakeAt: Instant,
    val isStartInPast: Boolean,
)
