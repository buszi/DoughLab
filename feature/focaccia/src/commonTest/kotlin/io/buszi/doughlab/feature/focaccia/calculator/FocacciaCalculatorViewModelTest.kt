package io.buszi.doughlab.feature.focaccia.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.doughlab.core.focaccia.FocacciaConfig
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.planner.calculator.CalculatorEvent
import io.buszi.doughlab.feature.focaccia.FakePlanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class FocacciaCalculatorViewModelTest {

    private val repository = FakePlanRepository()
    private val viewModel = FocacciaCalculatorViewModel(
        savedStateHandle = SavedStateHandle(),
        planRepository = repository,
        timeCalculator = TimeCalculator(
            clock = object : Clock { override fun now() = Instant.parse("2026-12-22T10:00:00Z") },
            timeZoneProvider = { TimeZone.UTC },
        ),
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
            assertEquals(Instant.parse("2026-12-25T19:00:00Z"), state.bakeAt)
            val plan = repository.plans.value.single()
            assertEquals("focaccia", plan.plannerId)
            assertEquals(state.config.withBakeAt(state.bakeAt), FocacciaConfig.fromJson(plan.configJson))
            assertEquals(8, plan.ingredients.size)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
