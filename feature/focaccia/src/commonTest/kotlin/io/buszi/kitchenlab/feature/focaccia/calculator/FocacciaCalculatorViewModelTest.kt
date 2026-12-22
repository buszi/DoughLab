package io.buszi.kitchenlab.feature.focaccia.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.feature.focaccia.FakePlanRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FocacciaCalculatorViewModelTest {

    private val repository = FakePlanRepository()
    private val viewModel = FocacciaCalculatorViewModel(
        savedStateHandle = SavedStateHandle(),
        planRepository = repository,
    )

    @Test
    fun savesTheShownPlan() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            viewModel.update { it.copy(input = it.input.copy(hydrationPercent = 100.0)) }
            viewModel.onEvent(CalculatorEvent.UpdateFermentation { it.copy(totalHours = 72.0) })
            viewModel.savePlan("Friday")
            viewModel.savedPlanIds.first()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            val plan = repository.plans.value.single()
            assertEquals("focaccia", plan.plannerId)
            assertNull(plan.targetBakeAt)
            assertEquals(state.config, FocacciaConfig.fromJson(plan.configJson))
            assertEquals(1, plan.ingredients.size)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
