package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.planner.calculator.CalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class PizzaCalculatorViewModel(
    @InjectedParam plannerId: String,
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : CalculatorViewModel<PizzaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { PizzaConfig(startingStyle(plannerId)) }),
    planRepository = planRepository,
)

private fun startingStyle(plannerId: String): PizzaStyle =
    PizzaStyle.entries.find { it.plannerId == plannerId } ?: PizzaStyle.NAPOLETANA
