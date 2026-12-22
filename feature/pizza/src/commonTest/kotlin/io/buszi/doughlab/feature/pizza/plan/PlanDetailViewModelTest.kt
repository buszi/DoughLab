package io.buszi.doughlab.feature.pizza.plan

import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.core.pizza.ingredient.PizzaIngredientKeys
import io.buszi.doughlab.core.pizza.timeline.PizzaStepKeys
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import io.buszi.doughlab.feature.pizza.FakePlanRepository
import io.buszi.doughlab.feature.pizza.FakeSessionTracker
import io.buszi.doughlab.feature.pizza.plan.component.parseGrams
import io.buszi.doughlab.feature.pizza.assistant.FakeAssistant
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.model.PlanTimer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class PlanDetailViewModelTest {

    private val bakeAt = Instant.parse("2026-12-25T18:00:00Z")
    private var now = bakeAt - 48.hours
    private val repository = FakePlanRepository()
    private val sessionTracker = FakeSessionTracker()
    private val timeCalculator = TimeCalculator(
        clock = object : Clock { override fun now() = now },
        timeZoneProvider = { TimeZone.UTC },
    )
    private val viewModel by lazy { PlanDetailViewModel("1", repository, timeCalculator, sessionTracker, FakeAssistant()) }

    private val ready get() = assertIs<PlanDetailUiState.Ready>(viewModel.uiState.value)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(
        configJson: String = PizzaConfig(PizzaStyle.NAPOLETANA).toJson(),
        body: suspend TestScope.() -> Unit,
    ) = runTest(UnconfinedTestDispatcher()) {
        val ingredients = PizzaConfig(PizzaStyle.NAPOLETANA).ingredients()
        repository.createPlan(PlanDraft("pizza_napoletana", "Friday", bakeAt, configJson, ingredients))
        backgroundScope.launch { viewModel.uiState.collect {} }
        body()
    }

    @Test
    fun splitsTheListIntoDoughAndToppings() = test {
        assertEquals("Friday", ready.title)
        assertEquals(4, ready.dough.size)
        assertEquals(PizzaIngredientKeys.TOMATOES, ready.toppings.first().nameKey)
        assertEquals(4, ready.toppings.size)
    }

    @Test
    fun savesChecksAndCustomToppings() = test {
        viewModel.onEvent(PlanDetailEvent.CheckIngredient(PizzaIngredientKeys.WATER, checked = true))
        assertEquals(listOf(PizzaIngredientKeys.WATER), ready.dough.filter { it.isChecked }.map { it.nameKey })

        viewModel.onEvent(PlanDetailEvent.AddTopping(" Nduja ", 60.0))
        assertEquals("Nduja" to 60.0, ready.toppings.last().run { nameKey to amountGrams })
    }

    @Test
    fun followsTheCurrentStep() = test {
        fun active() = ready.steps.filter { it.status == PrepTimelineStatus.ACTIVE }.map { it.titleKey }
        assertEquals(PizzaStepKeys.MIX_DOUGH, ready.steps.first().titleKey)
        assertEquals(PizzaStepKeys.BAKE, ready.steps.last().titleKey)
        assertEquals(emptyList(), active())

        now = bakeAt - 10.hours
        advanceTimeBy(2.minutes)
        assertEquals(listOf(PizzaStepKeys.COLD_FERMENT), active())
    }

    @Test
    fun keepsTheChecklistWhenTheInputsCannotBeRead() = test(configJson = "{}") {
        assertNull(ready.config)
        assertEquals(emptyList(), ready.steps)
        assertEquals(4, ready.dough.size)
    }

    @Test
    fun removesAToppingAndDeletesThePlan() = test {
        viewModel.onEvent(PlanDetailEvent.RemoveTopping(PizzaIngredientKeys.BASIL))
        assertEquals(3, ready.toppings.size)

        viewModel.onEvent(PlanDetailEvent.DeletePlan)
        assertEquals(PlanDetailUiState.Deleted, viewModel.uiState.value)
        assertEquals(emptyList(), repository.plans.value)
    }

    @Test
    fun startsAndStopsTheTimer() = test {
        assertEquals(PlanTimer.READY, ready.timer)

        viewModel.onEvent(PlanDetailEvent.StartTimer)
        assertEquals(PlanTimer.RUNNING, ready.timer)
        val session = sessionTracker.activeSession.value!!
        assertEquals(listOf("1", "pizza_napoletana", "Friday"), session.run { listOf(planId, plannerId, planTitle) })
        assertEquals(ready.steps.map { it.titleKey to it.startAt }, session.steps.map { it.titleKey to it.startAt })

        viewModel.onEvent(PlanDetailEvent.StopTimer)
        assertEquals(PlanTimer.READY, ready.timer)
    }

    @Test
    fun hasNoTimerOnceBakingStarts() = test {
        now = bakeAt
        advanceTimeBy(2.minutes)

        assertEquals(PlanTimer.UNAVAILABLE, ready.timer)
    }

    @Test
    fun deletingOnlyStopsThePlansOwnTimer() = test {
        viewModel.onEvent(PlanDetailEvent.StartTimer)
        val other = sessionTracker.activeSession.value!!.copy(planId = "2")
        sessionTracker.start(other)
        viewModel.onEvent(PlanDetailEvent.DeletePlan)
        assertEquals(other, sessionTracker.activeSession.value)
    }

    @Test
    fun deletingAPlanStopsItsTimer() = test {
        viewModel.onEvent(PlanDetailEvent.StartTimer)
        viewModel.onEvent(PlanDetailEvent.DeletePlan)
        assertNull(sessionTracker.activeSession.value)
    }

    @Test
    fun saysWhenThePlanIsGone() = test {
        repository.deletePlan("1")

        assertEquals(PlanDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun readsAmountsWithEitherDecimalSeparator() {
        assertEquals(12.5, parseGrams("12,5"))
        assertEquals(12.5, parseGrams(" 12.5"))
        assertEquals(0.0, parseGrams(""))
        for (text in listOf("abc", "-1", "NaN", "Infinity")) assertNull(parseGrams(text), text)
    }
}
