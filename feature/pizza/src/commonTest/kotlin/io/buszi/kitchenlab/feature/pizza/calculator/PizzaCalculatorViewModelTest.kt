package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent.UpdateFermentation
import io.buszi.kitchenlab.feature.pizza.FakePlanRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PizzaCalculatorViewModelTest {

    private val repository = FakePlanRepository()

    private fun viewModel(plannerId: String = "pizza_napoletana") =
        PizzaCalculatorViewModel(plannerId, SavedStateHandle(), repository)

    private val PizzaCalculatorViewModel.state get() = uiState.value
    private val PizzaCalculatorViewModel.totalGrams get() = state.breakdown.total.totalGrams

    @Test
    fun startsInTheStyleOfTheTappedPlanner() {
        assertEquals(PizzaStyle.NAPOLETANA, viewModel().state.config.style)
        assertEquals(PizzaStyle.TEGLIA, viewModel("pizza_teglia").state.config.style)
    }

    @Test
    fun savesTheShownPlanOnceEvenWhenTappedTwice() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val viewModel = viewModel("pizza_teglia")
            viewModel.savePlan(" Friday ")
            viewModel.savePlan(" Friday ")
            assertEquals("1", viewModel.savedPlanIds.first())
            advanceUntilIdle()

            val plan = repository.plans.value.single()
            assertEquals("Friday" to "pizza_teglia", plan.title to plan.plannerId)
            assertNull(plan.targetBakeAt)
            assertEquals(viewModel.state.config, PizzaConfig.fromJson(plan.configJson))
            assertEquals(3, plan.ingredients.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun recalculatesOnEveryChange() {
        val viewModel = viewModel()
        assertEquals(1040.0, viewModel.totalGrams, 0.01)

        viewModel.update { config -> config.copy(napoletana = config.napoletana.let { it.copy(ballCount = it.ballCount + 1) }) }
        assertEquals(1300.0, viewModel.totalGrams, 0.01)
    }

    @Test
    fun switchingStylesKeepsBothInputs() {
        val viewModel = viewModel()
        viewModel.update { config -> config.copy(napoletana = config.napoletana.let { it.copy(ballCount = 6) }) }
        viewModel.update { it.copy(style = PizzaStyle.TEGLIA) }
        viewModel.update { config -> config.copy(teglia = config.teglia.let { it.copy(pans = it.pans + RoundPan(32.0)) }) }
        // 40 × 30 × 0.6 + π × 16² × 0.6
        assertEquals(1202.55, viewModel.totalGrams, 0.01)

        viewModel.update { it.copy(style = PizzaStyle.NAPOLETANA) }
        assertEquals(1560.0, viewModel.totalGrams, 0.01)
    }

    @Test
    fun yeastFollowsTheFermentationUntilChangedByHand() {
        val viewModel = viewModel()
        val automatic = viewModel.state.yeastPercent
        viewModel.onEvent(UpdateFermentation { it.copy(totalHours = 48.0) })
        assertTrue(viewModel.state.yeastPercent < automatic)

        viewModel.onEvent(CalculatorEvent.IncreaseYeast)
        val manual = viewModel.state.yeastPercent
        viewModel.onEvent(UpdateFermentation { it.copy(totalHours = 6.0) })
        assertEquals(manual, viewModel.state.yeastPercent)
        assertEquals(manual, viewModel.state.breakdown.yeastPercent, 1e-9)

        viewModel.onEvent(CalculatorEvent.ResetYeast)
        assertNull(viewModel.state.config.yeastPercentOverride)
        assertTrue(viewModel.state.yeastPercent > automatic)
    }

    @Test
    fun yeastStaysInRangeHoweverOftenItIsStepped() {
        val viewModel = viewModel()
        repeat(100) { viewModel.onEvent(CalculatorEvent.DecreaseYeast) }
        assertEquals(0.01, viewModel.state.yeastPercent)
        repeat(200) { viewModel.onEvent(CalculatorEvent.IncreaseYeast) }
        assertEquals(3.0, viewModel.state.yeastPercent)
    }

    @Test
    fun choosingBigaAdaptsAnUntouchedScheduleAndDropsTheYeastOverride() {
        val viewModel = viewModel()
        viewModel.onEvent(CalculatorEvent.IncreaseYeast)
        viewModel.update { it.copy(napoletana = it.napoletana.withPreferment(PrefermentMode.BIGA)) }

        assertEquals(0.0, viewModel.state.config.fermentation.coldHours)
        assertEquals(1.0, viewModel.state.yeastPercent)
        assertNotNull(viewModel.state.breakdown.biga)
    }

    @Test
    fun choosingBigaKeepsAScheduleSetByTheUser() {
        val viewModel = viewModel()
        viewModel.onEvent(UpdateFermentation { it.copy(totalHours = 12.0) })
        viewModel.update { it.copy(napoletana = it.napoletana.withPreferment(PrefermentMode.BIGA)) }

        assertEquals(12.0, viewModel.state.config.fermentation.totalHours)
    }
}
