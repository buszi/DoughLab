package io.buszi.doughlab.core.planner.plan

import androidx.lifecycle.SavedStateHandle
import io.buszi.doughlab.core.math.dough.DoughIngredientKeys
import io.buszi.doughlab.core.math.dough.DoughStepKeys
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.planner.FakePlanRepository
import io.buszi.doughlab.core.planner.FakeSessionTracker
import io.buszi.doughlab.core.planner.assistant.FakeAssistant
import io.buszi.doughlab.core.planner.fakeRegistry
import io.buszi.doughlab.core.planner.plan.component.parseGrams
import io.buszi.doughlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.doughlab.core.planner.plan.model.PlanTimer
import io.buszi.doughlab.core.planner.preview.PreviewDoughConfig
import io.buszi.doughlab.core.ui.component.PrepTimelineStatus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone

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
    private var openedId = "1"
    private val viewModel by lazy { PlanDetailViewModel(openedId, SavedStateHandle(), repository, fakeRegistry, timeCalculator, sessionTracker, FakeAssistant()) }

    private val ready get() = assertIs<PlanDetailUiState.Ready>(viewModel.uiState.value)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(
        configJson: String = PreviewDoughConfig().toJson(),
        isBaking: Boolean = true,
        body: suspend TestScope.() -> Unit,
    ) = runTest(UnconfinedTestDispatcher()) {
        val ingredients = PreviewDoughConfig().ingredients()
        repository.createPlan(PlanDraft("preview", "Friday", configJson, ingredients))
        if (isBaking) openedId = repository.startBake("1", bakeAt)!!
        backgroundScope.launch { viewModel.uiState.collect {} }
        body()
    }

    @Test
    fun splitsTheListIntoDoughAndToppings() = test {
        assertEquals("Friday", ready.title)
        assertEquals(4, ready.dough.size)
        assertEquals("Basil", ready.toppings.single().nameKey)
    }

    @Test
    fun savesChecksAndCustomToppings() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.CheckIngredient(DoughIngredientKeys.WATER, checked = true))
        assertEquals(listOf(DoughIngredientKeys.WATER), ready.dough.filter { it.isChecked }.map { it.nameKey })

        viewModel.onEvent(PlanDetailEvent.AddTopping(" Nduja ", 60.0))
        assertEquals("Nduja" to 60.0, ready.toppings.last().run { nameKey to amountGrams })
    }

    @Test
    fun namesOnlyWhatTheAppKnows() = test {
        assertEquals("Name of ${DoughIngredientKeys.WATER}", ready.names[DoughIngredientKeys.WATER])
        assertEquals("Name of ${DoughStepKeys.BAKE}", ready.names[DoughStepKeys.BAKE])
        assertNull(ready.names["Basil"])
    }

    @Test
    fun followsTheCurrentStep() = test {
        fun active() = ready.steps.filter { it.status == PrepTimelineStatus.ACTIVE }.map { it.titleKey }
        assertEquals(DoughStepKeys.MIX_DOUGH, ready.steps.first().titleKey)
        assertEquals(DoughStepKeys.BAKE, ready.steps.last().titleKey)
        assertEquals(emptyList(), active())

        now = bakeAt - 10.hours
        advanceTimeBy(2.minutes)
        assertEquals(listOf(DoughStepKeys.COLD_FERMENT), active())
    }

    @Test
    fun keepsTheChecklistWhenTheInputsCannotBeRead() = test(configJson = "{}") {
        assertNull(ready.config)
        assertEquals(emptyList(), ready.steps)
        assertEquals(4, ready.dough.size)
    }

    @Test
    fun removesAToppingAndDeletesThePlan() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.RemoveTopping("basil"))
        assertEquals(0, ready.toppings.size)

        viewModel.onEvent(PlanDetailEvent.DeletePlan)
        assertEquals(PlanDetailUiState.Deleted, viewModel.uiState.value)
        assertEquals(emptyList(), repository.plans.value)
    }

    @Test
    fun savedPlanHasNoDatesOrTimer() = test(isBaking = false) {
        assertFalse(ready.isBaking)
        assertEquals(PlanTimer.UNAVAILABLE, ready.timer)
        assertTrue(ready.steps.all { it.startAt == null && it.status == PrepTimelineStatus.UPCOMING })
        assertEquals(24 * 60, ready.steps.last().offsetMinutes)

        viewModel.onEvent(PlanDetailEvent.StartTimer)
        assertNull(sessionTracker.activeSession.value)
    }

    @Test
    fun startsBakingAtTheChosenTime() = test(isBaking = false) {
        // 18:00 now and 24 hours of preparation make tomorrow's dinner the first possible one.
        viewModel.onEvent(PlanDetailEvent.ScheduleBake)
        assertEquals(Instant.parse("2026-12-24T19:00:00Z"), ready.newBake?.bakeAt)
        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), ready.newBake?.startAt)

        viewModel.onEvent(PlanDetailEvent.MoveBakeDay(1))
        viewModel.onEvent(PlanDetailEvent.MoveBakeTime(-60))
        val plan = repository.plans.value.single()
        // The second tap must not start another bake.
        repeat(2) { viewModel.onEvent(PlanDetailEvent.StartBaking) }

        assertNull(ready.newBake)
        assertFalse(ready.isBaking)
        assertEquals("2", viewModel.startedBakeIds.first())
        assertEquals(listOf(plan.id to null, "2" to bakeAt), repository.plans.value.map { it.id to it.targetBakeAt })
    }

    @Test
    fun warnsAboutALateStartAndRefusesAPastBake() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.ScheduleBake)
        viewModel.onEvent(PlanDetailEvent.MoveBakeDay(-1))
        assertEquals(true to false, ready.newBake?.run { isStartInPast to isBakeInPast })

        viewModel.onEvent(PlanDetailEvent.MoveBakeDay(-1))
        assertEquals(true, ready.newBake?.isBakeInPast)
        viewModel.onEvent(PlanDetailEvent.StartBaking)
        assertEquals(1, repository.plans.value.size)

        viewModel.onEvent(PlanDetailEvent.DismissSchedule)
        assertNull(ready.newBake)
    }

    @Test
    fun endingABakeKeepsThePlanAndStopsItsTimer() = test {
        assertTrue(ready.isBaking)
        assertEquals(bakeAt, ready.steps.last().startAt)
        val plan = repository.plans.value.first()
        viewModel.onEvent(PlanDetailEvent.CheckIngredient(ready.dough.first().id, checked = true))
        viewModel.onEvent(PlanDetailEvent.AddTopping("Nduja", 60.0))
        viewModel.onEvent(PlanDetailEvent.StartTimer)
        viewModel.onEvent(PlanDetailEvent.DeletePlan)

        assertEquals(PlanDetailUiState.Deleted, viewModel.uiState.value)
        assertNull(sessionTracker.activeSession.value)
        assertEquals(listOf(plan), repository.plans.value)
    }

    @Test
    fun startsAndStopsTheTimer() = test {
        assertEquals(PlanTimer.READY, ready.timer)

        viewModel.onEvent(PlanDetailEvent.StartTimer)
        assertEquals(PlanTimer.RUNNING, ready.timer)
        val session = sessionTracker.activeSession.value!!
        assertEquals(listOf("2", "preview", "Friday"), session.run { listOf(planId, plannerId, planTitle) })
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
        val other = sessionTracker.activeSession.value!!.copy(planId = "3")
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
        repository.deletePlan(openedId)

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
