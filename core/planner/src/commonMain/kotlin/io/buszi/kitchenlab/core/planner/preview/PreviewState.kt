package io.buszi.kitchenlab.core.planner.preview

import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.calculator.calculatorUiState

/** Sample calculator state for previews. */
fun <C : DoughConfig> previewState(config: C): CalculatorUiState<C> = calculatorUiState(config)
