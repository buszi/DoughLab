package io.buszi.doughlab.core.planner.preview

import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.planner.calculator.CalculatorUiState
import io.buszi.doughlab.core.planner.calculator.calculatorUiState
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

private val previewBakeAt = Instant.parse("2026-12-26T18:00:00Z")

/** Sample calculator state for previews. */
fun <C : DoughConfig> previewState(config: C, isStartInPast: Boolean = false): CalculatorUiState<C> =
    calculatorUiState(config, bakeAt = previewBakeAt, now = if (isStartInPast) previewBakeAt else previewBakeAt - 30.days)
