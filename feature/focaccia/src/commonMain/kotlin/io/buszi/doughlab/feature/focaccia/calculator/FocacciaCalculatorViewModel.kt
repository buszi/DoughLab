package io.buszi.doughlab.feature.focaccia.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.doughlab.core.database.repository.PlanRepository
import io.buszi.doughlab.core.focaccia.FocacciaConfig
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.planner.calculator.CalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class FocacciaCalculatorViewModel(
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
    timeCalculator: TimeCalculator,
) : CalculatorViewModel<FocacciaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { FocacciaConfig() }),
    planRepository = planRepository,
    timeCalculator = timeCalculator,
)
