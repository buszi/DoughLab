package io.buszi.doughlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.doughlab.core.math.pan.RoundPan
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent.UpdateFermentation
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent.UpdateNapoletana
import io.buszi.doughlab.feature.pizza.calculator.PizzaCalculatorEvent.UpdateTeglia
import io.buszi.doughlab.feature.pizza.FakePlanRepository
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZoneContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class PizzaCalculatorViewModelTest {

    private val now = Instant.parse("2026-12-22T10:00:00Z")

    private val timeCalculator = TimeCalculator(
        clock = object : Clock { override fun now() = now },
        timeZoneProvider = { TimeZoneContext.System.get("Europe/Warsaw") },
    )

    private val repository = FakePlanRepository()

    private fun viewModel(plannerId: String = "pizza_napoletana") =
        PizzaCalculatorViewModel(plannerId, SavedStateHandle(), repository, timeCalculator)

    private val PizzaCalculatorViewModel.state get() = uiState.value
    private val PizzaCalculatorViewModel.totalGrams get() = state.breakdown.total.totalGrams

    @Test
    fun startsInTheStyleOfTheTappedPlanner() {
        assertEquals(PizzaStyle.NAPOLETANA, viewModel().state.config.style)
        assertEquals(PizzaStyle.TEGLIA, viewModel("pizza_teglia").state.config.style)
    }

    @Test
    fun plansTheFirstPossibleDinner() {
        val viewModel = viewModel()
        assertEquals(Instant.parse("2026-12-23T18:00:00Z"), viewModel.state.bakeAt)

        viewModel.onEvent(PizzaCalculatorEvent.MoveBakeDay(1))
        assertEquals(Instant.parse("2026-12-24T18:00:00Z"), viewModel.state.bakeAt)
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
            assertEquals(viewModel.state.bakeAt, plan.targetBakeAt)
            assertEquals(viewModel.state.config.copy(bakeAt = plan.targetBakeAt), PizzaConfig.fromJson(plan.configJson))
            assertEquals(9, plan.ingredients.size)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun recalculatesOnEveryChange() {
        val viewModel = viewModel()
        assertEquals(1040.0, viewModel.totalGrams, 0.01)

        viewModel.onEvent(UpdateNapoletana { it.copy(ballCount = it.ballCount + 1) })
        assertEquals(1300.0, viewModel.totalGrams, 0.01)
    }

    @Test
    fun switchingStylesKeepsBothInputs() {
        val viewModel = viewModel()
        viewModel.onEvent(UpdateNapoletana { it.copy(ballCount = 6) })
        viewModel.onEvent(PizzaCalculatorEvent.SelectStyle(PizzaStyle.TEGLIA))
        viewModel.onEvent(UpdateTeglia { it.copy(pans = it.pans + RoundPan(32.0)) })
        // 40 × 30 × 0.6 + π × 16² × 0.6
        assertEquals(1202.55, viewModel.totalGrams, 0.01)

        viewModel.onEvent(PizzaCalculatorEvent.SelectStyle(PizzaStyle.NAPOLETANA))
        assertEquals(1560.0, viewModel.totalGrams, 0.01)
    }

    @Test
    fun yeastFollowsTheFermentationUntilChangedByHand() {
        val viewModel = viewModel()
        val automatic = viewModel.state.yeastPercent
        viewModel.onEvent(UpdateFermentation { it.copy(totalHours = 48.0) })
        assertTrue(viewModel.state.yeastPercent < automatic)

        viewModel.onEvent(PizzaCalculatorEvent.IncreaseYeast)
        val manual = viewModel.state.yeastPercent
        viewModel.onEvent(UpdateFermentation { it.copy(totalHours = 6.0) })
        assertEquals(manual, viewModel.state.yeastPercent)
        assertEquals(manual, viewModel.state.breakdown.yeastPercent, 1e-9)

        viewModel.onEvent(PizzaCalculatorEvent.ResetYeast)
        assertNull(viewModel.state.config.yeastPercentOverride)
        assertTrue(viewModel.state.yeastPercent > automatic)
    }

    @Test
    fun yeastStaysInRangeHoweverOftenItIsStepped() {
        val viewModel = viewModel()
        repeat(100) { viewModel.onEvent(PizzaCalculatorEvent.DecreaseYeast) }
        assertEquals(0.01, viewModel.state.yeastPercent)
        repeat(200) { viewModel.onEvent(PizzaCalculatorEvent.IncreaseYeast) }
        assertEquals(3.0, viewModel.state.yeastPercent)
    }

    @Test
    fun choosingBigaAdaptsAnUntouchedScheduleAndDropsTheYeastOverride() {
        val viewModel = viewModel()
        viewModel.onEvent(PizzaCalculatorEvent.IncreaseYeast)
        viewModel.onEvent(PizzaCalculatorEvent.SelectPreferment(PrefermentMode.BIGA))

        assertEquals(0.0, viewModel.state.config.fermentation.coldHours)
        assertEquals(1.0, viewModel.state.yeastPercent)
        assertNotNull(viewModel.state.breakdown.biga)
    }

    @Test
    fun choosingBigaKeepsAScheduleSetByTheUser() {
        val viewModel = viewModel()
        viewModel.onEvent(UpdateFermentation { it.copy(totalHours = 12.0) })
        viewModel.onEvent(PizzaCalculatorEvent.SelectPreferment(PrefermentMode.BIGA))

        assertEquals(12.0, viewModel.state.config.fermentation.totalHours)
    }

    @Test
    fun bakeTimeIsAlwaysReachableUntilTheUserPicksOne() {
        val viewModel = viewModel()
        for (hours in listOf(6.0, 24.0, 72.0)) {
            viewModel.onEvent(UpdateFermentation { it.copy(totalHours = hours) })
            assertFalse(viewModel.state.isStartInPast, "$hours h")
            assertTrue(viewModel.state.startAt - now < 1.days, "$hours h")
        }

        repeat(5) { viewModel.onEvent(PizzaCalculatorEvent.MoveBakeDay(-1)) }
        assertTrue(viewModel.state.isStartInPast)
    }
}
