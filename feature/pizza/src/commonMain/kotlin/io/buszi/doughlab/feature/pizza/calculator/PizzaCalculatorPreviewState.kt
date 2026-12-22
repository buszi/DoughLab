package io.buszi.doughlab.feature.pizza.calculator

import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaCalculatorUiState
import kotlin.time.Instant

/** Sample state for previews. */
internal fun previewState(config: PizzaConfig, isStartInPast: Boolean = false): PizzaCalculatorUiState {
    val bakeAt = Instant.parse("2026-12-26T18:00:00Z")
    val breakdown = config.calculate()
    return PizzaCalculatorUiState(
        config = config,
        breakdown = breakdown,
        yeastPercent = breakdown.yeastPercent,
        startAt = config.timeline(bakeAt).startAt,
        bakeAt = bakeAt,
        isStartInPast = isStartInPast,
    )
}
