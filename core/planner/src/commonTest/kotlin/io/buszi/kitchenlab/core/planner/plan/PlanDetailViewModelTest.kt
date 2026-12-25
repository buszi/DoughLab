package io.buszi.kitchenlab.core.planner.plan

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.planner.FakePhotoRepository
import io.buszi.kitchenlab.core.planner.FakePlanRepository
import io.buszi.kitchenlab.core.planner.FakeSessionTracker
import io.buszi.kitchenlab.core.planner.FakeToppingSetRepository
import io.buszi.kitchenlab.core.planner.assistant.FakeAssistant
import io.buszi.kitchenlab.core.planner.fakeRegistry
import io.buszi.kitchenlab.core.planner.plan.component.parseGrams
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanTimer
import io.buszi.kitchenlab.core.planner.plan.model.ToppingDraft
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetDraft
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetOrigin
import io.buszi.kitchenlab.core.planner.plan.model.ToppingSetUi
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.core.ui.component.PrepTimelineStatus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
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
    private val toppingSets = FakeToppingSetRepository()
    private val photos = FakePhotoRepository()
    private val sessionTracker = FakeSessionTracker()
    private val timeCalculator = TimeCalculator(
        clock = object : Clock { override fun now() = now },
        timeZoneProvider = { TimeZone.UTC },
    )
    private var openedId = "1"
    private val viewModel by lazy { PlanDetailViewModel(openedId, SavedStateHandle(), repository, toppingSets, photos, fakeRegistry, timeCalculator, sessionTracker, FakeAssistant()) }

    private val ready get() = assertIs<PlanDetailUiState.Ready>(viewModel.uiState.value)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(
        configJson: String = PreviewDoughConfig().toJson(),
        isBaking: Boolean = true,
        beforeOpening: suspend () -> Unit = {},
        body: suspend TestScope.() -> Unit,
    ) = runTest(UnconfinedTestDispatcher()) {
        repository.createPlan(PreviewDoughConfig().toDraft("Friday").copy(configJson = configJson))
        if (isBaking) openedId = repository.startBake("1", bakeAt)!!
        beforeOpening()
        backgroundScope.launch { viewModel.uiState.collect {} }
        body()
    }

    private val shoppingList get() = ready.shoppingList.associate { it.nameKey to it.grams }

    @Test
    fun showsDoughPizzasAndTheShoppingListApart() = test {
        assertEquals("Friday", ready.title)
        assertEquals(4, ready.dough.size)
        assertEquals(List(4) { "Margherita" }, ready.portions.map { it.nameKey })
        assertEquals(mapOf("ingredient_cheese" to 320.0, "Basil" to 8.0), shoppingList)
        assertEquals(listOf(4, 4), ready.shoppingList.map { it.portionCount })
    }

    @Test
    fun choosingToppingsForOnePizzaChangesTheShoppingList() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.CheckIngredient("Basil", checked = true))
        viewModel.onEvent(PlanDetailEvent.AddItem("Lemonade", 0.0))
        viewModel.onEvent(PlanDetailEvent.ChooseToppings(portion = 1, setId = "ham"))

        assertEquals(listOf("Margherita", "Ham and cheese", "Margherita", "Margherita"), ready.portions.map { it.nameKey })
        assertEquals(mapOf("ingredient_cheese" to 300.0, "Basil" to 6.0, "Ham" to 35.0, "Lemonade" to 0.0), shoppingList)
        assertEquals(listOf("Basil"), ready.shoppingList.filter { it.isChecked }.map { it.nameKey })
        assertEquals(1, ready.shoppingList.single { it.nameKey == "Ham" }.portionCount)
    }

    @Test
    fun ownToppingsAreSavedAndUsed() = test(isBaking = false) {
        val draft = ToppingSetDraft(name = " Funghi ", toppings = listOf(ToppingDraft("name of INGREDIENT_CHEESE", "90,5"), ToppingDraft("Mushrooms"), ToppingDraft()))
        assertTrue(draft.canSave)
        viewModel.onEvent(PlanDetailEvent.SaveToppings(2, draft.toToppingSet(scale = 1.0, ready::keyOf)))

        assertEquals("Funghi", ready.portions[2].nameKey)
        assertEquals(330.5, shoppingList["ingredient_cheese"])
        assertEquals(0.0, shoppingList["Mushrooms"])
        assertEquals("own1" to ToppingSetOrigin.OWN, ready.toppingSets.last().run { set.id to origin })

        // Deleting it only takes it off the list to choose from.
        viewModel.onEvent(PlanDetailEvent.DeleteToppings("own1"))
        assertEquals(listOf("margherita", "ham"), ready.toppingSets.map { it.set.id })
        assertEquals("Funghi", ready.portions[2].nameKey)
    }

    @Test
    fun aChangedClassicReplacesItInThisPlanAndCanBeRestored() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.ChooseToppings(0, "ham"))
        val classic = ready.toppingSets.first().set
        viewModel.onEvent(PlanDetailEvent.SaveToppings(0, classic.copy(toppings = classic.toppings.take(1))))

        assertEquals(mapOf("ingredient_cheese" to 320.0), shoppingList)
        assertEquals(listOf(ToppingSetOrigin.CHANGED_CLASSIC, ToppingSetOrigin.CLASSIC), ready.toppingSets.map { it.origin })

        viewModel.onEvent(PlanDetailEvent.DeleteToppings(classic.id))
        assertEquals(ToppingSetUi(classic, ToppingSetOrigin.CLASSIC), ready.toppingSets.first())
    }

    @Test
    fun plansWithoutChosenToppingsGetTheFirstClassic() = test {
        repository.plans.update { plans -> plans.map { it.copy(toppings = emptyList()) } }
        assertEquals(List(4) { "Margherita" }, ready.portions.map { it.nameKey })
    }

    @Test
    fun toppingsOfABakeLeaveThePlanAlone() = test {
        val plan = repository.plans.value.first()
        viewModel.onEvent(PlanDetailEvent.ChooseToppings(0, "ham"))

        assertEquals("Ham and cheese", ready.portions.first().nameKey)
        assertEquals(plan, repository.plans.value.first())
    }

    @Test
    fun savesTicksAndItemsAddedByHand() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.CheckIngredient("ingredient_cheese", checked = true))
        assertEquals(listOf("ingredient_cheese"), ready.shoppingList.filter { it.isChecked }.map { it.nameKey })

        viewModel.onEvent(PlanDetailEvent.AddItem(" Nduja ", 60.0))
        assertEquals(Triple("Nduja", 60.0, true), ready.shoppingList.last().run { Triple(nameKey, grams, isAddedByHand) })
        viewModel.onEvent(PlanDetailEvent.RemoveItem("Nduja"))
        assertEquals(2, ready.shoppingList.size)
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
        val current = ready.steps.single { it.status == PrepTimelineStatus.ACTIVE }
        val minutesOver = (now - current.startAt!!).inWholeMinutes
        assertEquals(minutesOver / current.durationMinutes!!.toFloat(), current.progress!!, 0.001f)
        assertTrue(ready.steps.all { it == current || it.progress == null })
    }

    @Test
    fun keepsTheShoppingListWhenTheInputsCannotBeRead() = test(configJson = "{}") {
        assertNull(ready.config)
        assertEquals(emptyList(), ready.steps)
        assertEquals(2, ready.shoppingList.size)
    }

    @Test
    fun deletesThePlan() = test(isBaking = false) {
        viewModel.onEvent(PlanDetailEvent.DeletePlan)
        assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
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
    fun aBakeCannotBeBakedAgain() = test {
        viewModel.onEvent(PlanDetailEvent.ScheduleBake)
        viewModel.onEvent(PlanDetailEvent.StartBaking)

        assertNull(ready.newBake)
        // The plan and this bake.
        assertEquals(2, repository.plans.value.size)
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
    fun deletingABakeKeepsThePlanAndStopsItsTimer() = test {
        assertTrue(ready.isBaking)
        assertEquals(bakeAt, ready.steps.last().startAt)
        val plan = repository.plans.value.first()
        viewModel.onEvent(PlanDetailEvent.CheckIngredient(ready.shoppingList.first().id, checked = true))
        viewModel.onEvent(PlanDetailEvent.AddItem("Nduja", 60.0))
        viewModel.onEvent(PlanDetailEvent.StartTimer)
        viewModel.onEvent(PlanDetailEvent.DeletePlan)

        assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
        assertNull(sessionTracker.activeSession.value)
        assertEquals(listOf(plan), repository.plans.value)
    }

    @Test
    fun finishingABakeArchivesItWithItsResultAndStopsItsTimer() = test {
        val plan = repository.plans.value.first()
        viewModel.onEvent(PlanDetailEvent.CheckIngredient(ready.shoppingList.first().id, checked = true))
        viewModel.onEvent(PlanDetailEvent.StartTimer)
        val bake = repository.plans.value.last()
        viewModel.onEvent(PlanDetailEvent.FinishBake(CookingResult(4, "Less yeast"), listOf("a", "b")))

        assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
        assertNull(sessionTracker.activeSession.value)
        val finished = repository.plans.value.last()
        assertNotNull(finished.finishedAt)
        assertEquals(listOf(plan, bake.copy(finishedAt = finished.finishedAt, result = CookingResult(4, "Less yeast"))), repository.plans.value)
        assertEquals(mapOf<PhotoOwner, List<String>>(PhotoOwner.Bake(bake.id) to listOf("a", "b")), photos.photos.value)
    }

    @Test
    fun finishingNeedsNoResultAndLeavesAnotherTimerRunning() = test {
        viewModel.onEvent(PlanDetailEvent.StartTimer)
        val other = sessionTracker.activeSession.value!!.copy(planId = "3")
        sessionTracker.start(other)
        viewModel.onEvent(PlanDetailEvent.FinishBake(CookingResult()))

        assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
        assertEquals(other, sessionTracker.activeSession.value)
        assertEquals(CookingResult(), repository.plans.value.last().result)
        assertNotNull(repository.plans.value.last().finishedAt)
    }

    /** Bakes the first plan and finishes it with [result]. */
    private suspend fun bakeBefore(bakeAt: Instant, result: CookingResult): String {
        val id = repository.startBake("1", bakeAt)!!
        repository.setBakeResult(id, result)
        repository.finishBake(id)
        return id
    }

    @Test
    fun aSavedPlanShowsItsLatestResult() = test(isBaking = false) {
        assertNull(ready.lastResult)
        val first = bakeBefore(bakeAt - 9.days, CookingResult(3, "Less yeast"))
        val second = bakeBefore(bakeAt - 2.days, CookingResult(4))
        bakeBefore(bakeAt - 1.days, CookingResult())
        assertEquals(LastResultUi(second, bakeAt - 2.days, CookingResult(4)), ready.lastResult)

        repository.deletePlan(second)
        assertEquals(LastResultUi(first, bakeAt - 9.days, CookingResult(3, "Less yeast")), ready.lastResult)
        repository.deletePlan(first)
        assertNull(ready.lastResult)
    }

    @Test
    fun aBakeShowsTheLastResultOfItsPlan() = test {
        val last = bakeBefore(bakeAt - 7.days, CookingResult(note = "Less yeast"))
        assertEquals(LastResultUi(last, bakeAt - 7.days, CookingResult(note = "Less yeast")), ready.lastResult)

        // The plan can be gone, but the bake still remembers it.
        repository.deletePlan("1")
        assertEquals(last, ready.lastResult?.id)
    }

    @Test
    fun anArchivedBakeShowsNoOtherResult() = test(
        beforeOpening = {
            bakeBefore(bakeAt - 7.days, CookingResult(4))
            archive(CookingResult(5), finishedAt = bakeAt)
        },
    ) {
        assertNull(ready.lastResult)
    }

    @Test
    fun aBakeThatDoesNotKnowItsPlanShowsNoLastResult() = test {
        bakeBefore(bakeAt - 7.days, CookingResult(4))
        repository.plans.update { plans -> plans.map { it.copy(sourcePlanId = if (it.id == openedId) null else it.sourcePlanId) } }
        assertNull(ready.lastResult)
    }

    /** As if the bake that is open had been finished before. */
    private suspend fun archive(result: CookingResult, finishedAt: Instant) {
        repository.setBakeResult(openedId, result)
        repository.plans.value = repository.plans.value.map { if (it.id == openedId) it.copy(finishedAt = finishedAt) else it }
    }

    @Test
    fun aBakeFinishedBeforeIsShownAsArchived() = test(beforeOpening = { archive(CookingResult(4, "Less yeast"), finishedAt = bakeAt + 60.minutes) }) {
        assertEquals(ArchivedUi(bakeAt, CookingResult(4, "Less yeast"), ArchivePhotosUi(hasSource = true)), ready.archived)
        assertFalse(ready.isBaking)
        assertEquals(PlanTimer.UNAVAILABLE, ready.timer)
        assertEquals(bakeAt, ready.steps.last().startAt)
        assertEquals(setOf(PrepTimelineStatus.COMPLETED), ready.steps.map { it.status }.toSet())
        assertEquals(4, ready.portions.size)

        // One finished early shows that day.
        archive(CookingResult(), finishedAt = bakeAt - 60.minutes)
        assertEquals(bakeAt - 60.minutes, ready.archived?.cookedAt)
    }

    @Test
    fun aBakeShowsThePictureOfItsPlan() = test {
        photos.sourcePictures.value = mapOf("1" to "a.jpg")
        assertEquals("a.jpg", ready.photoPath)
    }

    @Test
    fun aSavedPlanShowsItsPicture() = test(isBaking = false) {
        photos.sourcePictures.value = mapOf("1" to "a.jpg")
        assertEquals("a.jpg", ready.photoPath)
    }

    @Test
    fun anArchivedBakeShowsOnlyItsOwnPhotos() = test(beforeOpening = { archive(CookingResult(4), finishedAt = bakeAt) }) {
        photos.sourcePictures.value = mapOf("1" to "a.jpg")
        assertNull(ready.photoPath)
    }

    @Test
    fun thePhotosOfAnArchivedBakeCanBeChanged() = test(beforeOpening = { archive(CookingResult(4), finishedAt = bakeAt) }) {
        viewModel.onEvent(PlanDetailEvent.SaveResult(CookingResult(4), listOf("a", "b")))
        assertEquals(listOf("a", "b"), ready.archived?.photos?.all?.map { it.id })
        viewModel.onEvent(PlanDetailEvent.ChangePhoto(PhotoChange.MakeMain("b")))
        assertEquals(listOf<PhotoChange>(PhotoChange.MakeMain("b")), photos.changes)
        repository.deletePlan("1")
        assertEquals(false, ready.archived?.photos?.hasSource)
    }

    @Test
    fun theResultOfAnArchivedBakeCanBeChangedAndTheBakeDeleted() = test(beforeOpening = { archive(CookingResult(4), finishedAt = bakeAt) }) {
        val plan = repository.plans.value.first()
        viewModel.onEvent(PlanDetailEvent.SaveResult(CookingResult(note = "Too salty"), emptyList()))
        assertEquals(CookingResult(note = "Too salty"), ready.archived?.result)

        viewModel.onEvent(PlanDetailEvent.DeletePlan)
        assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
        assertEquals(listOf(plan), repository.plans.value)
    }

    @Test
    fun anArchivedBakeWithUnreadableInputsKeepsItsResult() = test(configJson = "{}", beforeOpening = { archive(CookingResult(2, "Burnt"), finishedAt = bakeAt) }) {
        assertNull(ready.config)
        assertEquals(CookingResult(2, "Burnt"), ready.archived?.result)
        assertEquals(PlanTimer.UNAVAILABLE, ready.timer)
    }

    @Test
    fun anArchivedBakeIsBakedAgainAsItWasThenAlsoWithoutItsPlan() = test(
        beforeOpening = {
            repository.setIngredientChecked("2-Basil", checked = true)
            archive(CookingResult(4, "Less yeast"), finishedAt = bakeAt - 60.hours)
            repository.deletePlan("1")
        },
    ) {
        val archived = repository.plans.value.single()
        viewModel.onEvent(PlanDetailEvent.ScheduleBake)
        assertEquals(Instant.parse("2026-12-24T19:00:00Z"), ready.newBake?.bakeAt)
        assertNull(ready.changedPlanId)
        viewModel.onEvent(PlanDetailEvent.MoveBakeDay(1))
        repeat(2) { viewModel.onEvent(PlanDetailEvent.StartBaking) }

        val (kept, again) = repository.plans.value
        assertEquals(again.id, viewModel.startedBakeIds.first())
        assertEquals(archived, kept)
        assertEquals(archived.run { listOf(title, configJson, toppings, sourcePlanId) }, again.run { listOf(title, configJson, toppings, sourcePlanId) })
        assertEquals(Instant.parse("2026-12-25T19:00:00Z"), again.targetBakeAt)
        assertEquals(null to CookingResult(), again.finishedAt to again.result)
        assertTrue(again.ingredients.none { it.isChecked })
    }

    /** Changes the plan as the app does, which also sets when it was saved. */
    private fun changePlan(change: (SavedPlan) -> SavedPlan) = repository.plans.update { plans ->
        plans.map { if (it.id == "1") change(it).copy(updatedAt = it.updatedAt + 1.days) else it }
    }

    @Test
    fun anArchivedBakeSaysWhenItsPlanWasChanged() = test(beforeOpening = { archive(CookingResult(4), finishedAt = bakeAt) }) {
        assertNull(ready.changedPlanId)
        // Saved again without a change.
        changePlan { it }
        assertNull(ready.changedPlanId)
        val ham = PreviewDoughConfig().classicToppings.last()
        changePlan { it.copy(toppings = List(4) { ham }) }
        assertEquals("1", ready.changedPlanId)
        repository.deletePlan("1")
        assertNull(ready.changedPlanId)
    }

    @Test
    fun anArchivedBakeWithToppingsOfItsOwnDoesNotSayThatItsPlanWasChanged() = test(
        beforeOpening = {
            val ham = PreviewDoughConfig().classicToppings.last()
            repository.plans.update { plans -> plans.map { if (it.id == openedId) it.copy(toppings = List(4) { ham }) else it } }
            archive(CookingResult(4), finishedAt = bakeAt)
        },
    ) {
        assertNull(ready.changedPlanId)
    }

    @Test
    fun aBakeThatIsNotFinishedDoesNotSayThatItsPlanWasChanged() = test {
        changePlan { it.copy(title = "Saturday") }
        assertNull(ready.changedPlanId)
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
    fun closesWhenItIsFinishedOrDeletedOnAnotherScreen() {
        test {
            archive(CookingResult(4), finishedAt = bakeAt)
            assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
        }
        PlanDetailViewModelTest().run {
            test(isBaking = false) {
                repository.deletePlan(openedId)
                assertEquals(PlanDetailUiState.Closed, viewModel.uiState.value)
            }
        }
    }

    @Test
    fun saysWhenThePlanIsGone() = test(beforeOpening = { repository.deletePlan(openedId) }) {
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
