package io.buszi.kitchenlab.feature.focaccia.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class FocacciaCalculatorViewModel(
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : CalculatorViewModel<FocacciaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { FocacciaConfig() }),
    planRepository = planRepository,
)
