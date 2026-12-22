package io.buszi.doughlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.core.planner.calculator.CalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.core.annotation.InjectedParam
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PizzaCalculatorViewModel(
    @InjectedParam plannerId: String,
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
    timeCalculator: TimeCalculator,
) : CalculatorViewModel<PizzaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { PizzaConfig(startingStyle(plannerId)) }),
    planRepository = planRepository,
    timeCalculator = timeCalculator,
)

private fun startingStyle(plannerId: String): PizzaStyle =
    PizzaStyle.entries.find { it.plannerId == plannerId } ?: PizzaStyle.NAPOLETANA
