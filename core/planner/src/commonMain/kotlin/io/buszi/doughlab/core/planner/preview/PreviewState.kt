package io.buszi.doughlab.core.planner.preview

import io.buszi.doughlab.core.math.dough.DoughConfig
import io.buszi.doughlab.core.planner.calculator.CalculatorUiState
import io.buszi.doughlab.core.planner.calculator.calculatorUiState

/** Sample calculator state for previews. */
fun <C : DoughConfig> previewState(config: C): CalculatorUiState<C> = calculatorUiState(config)
