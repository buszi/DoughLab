package io.buszi.kitchenlab.feature.recipes.cooking

import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.feature.recipes.CookingRoute
import io.buszi.kitchenlab.feature.recipes.FakePhotoRepository
import io.buszi.kitchenlab.feature.recipes.FakePlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingStepUi
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingUiState
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.feature.recipes.FakeKitchenTimerTracker
import io.buszi.kitchenlab.feature.recipes.cooking.model.KitchenTimerUi
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CookingViewModelTest {

    private val stock = RecipeStep("Stock", recognize("Boil 1 l of stock."))
    private val barley = RecipeStep("Barley", recognize("Cook it for 20 min."))
    private val serve = RecipeStep("", recognize("Add thyme."))
    private val recipe = Recipe("Barley", 8.0, emptyList(), listOf(StepSection(steps = listOf(stock, barley)), StepSection("To serve", listOf(serve))))
    private val first = PlannedRecipe("1", "recipe", recipe.title, recipe, ChosenSize(), Instant.DISTANT_PAST, emptySet(), Instant.DISTANT_PAST, finishedAt = null)
    private val repository = FakePlannedRecipeRepository(FakeRecipeRepository())
    private val photos = FakePhotoRepository()
    private var now = Instant.parse("2026-12-24T12:00:00Z")
    private val timeCalculator = TimeCalculator(object : Clock { override fun now() = now }, timeZoneProvider = { TimeZone.UTC })
    private val tracker = FakeKitchenTimerTracker { now }
    private val viewModel by lazy { CookingViewModel(CookingRoute("1"), repository, photos, tracker, timeCalculator) }
    private val state get() = viewModel.uiState.value as CookingUiState.Ready
    private val saved get() = repository.planned.value.first()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(opened: PlannedRecipe = first, block: suspend TestScope.() -> Unit) = runTest {
        repository.planned.value = listOf(opened, first.copy(id = "2"))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        block()
    }

    @Test
    fun showsTheStepsOfAllSectionsInThePlannedSize() = test(first.copy(size = ChosenSize(16.0))) {
        assertEquals(listOf(null, null, "To serve"), state.steps.map { it.section })
        assertEquals(CookingStepUi(null, stock.copy(text = stock.text.scaled(2.0))), state.steps.first())
        assertEquals(0, state.stepIndex)
    }

    @Test
    fun savesTheStepOfThisOneOnly() = test {
        viewModel.onEvent(CookingEvent.ShowStep(1))
        viewModel.onEvent(CookingEvent.ShowStep(2))
        assertEquals(2, state.stepIndex)
        assertEquals(listOf(2, 0), repository.planned.value.map { it.cookingStep })
    }

    @Test
    fun goesOnFromTheSavedStep() = test(first.copy(cookingStep = 1)) { assertEquals(1, state.stepIndex) }

    @Test
    fun aSavedStepThatDoesNotExistIsTheLastOne() = test(first.copy(cookingStep = 9)) { assertEquals(2, state.stepIndex) }

    @Test
    fun severalTimersCountDownAndRingingOnesAreFirst() = test {
        viewModel.onEvent(CookingEvent.StartFoundTimer("Barley", 20.minutes))
        viewModel.onEvent(CookingEvent.StartOwnTimer("Stock", 1.minutes))
        assertEquals(listOf(KitchenTimerUi(1, "Barley", "20:00"), KitchenTimerUi(2, "Stock", "1:00")), state.timers)

        now += 61.seconds
        delay(1.seconds)
        assertEquals(listOf(KitchenTimerUi(2, "Stock", null), KitchenTimerUi(1, "Barley", "18:59")), state.timers)

        viewModel.onEvent(CookingEvent.AddMinute(2))
        assertEquals("1:00", state.timers.last().remaining)
        viewModel.onEvent(CookingEvent.StopTimer(1))
        assertEquals(listOf("Stock"), state.timers.map { it.title })
    }

    @Test
    fun aDoubleTapOnATimeStartsOneTimer() = test {
        repeat(2) { viewModel.onEvent(CookingEvent.StartFoundTimer("Barley", 20.minutes)) }
        viewModel.onEvent(CookingEvent.StartFoundTimer("Barley", 5.minutes))
        assertEquals(listOf("20:00", "5:00"), state.timers.map { it.remaining })
    }

    @Test
    fun finishingStopsOnlyItsOwnTimers() = test {
        viewModel.onEvent(CookingEvent.StartFoundTimer("Barley", 20.minutes))
        tracker.start("2", "Pasta", 9.minutes)
        assertEquals(listOf("Barley", "Pasta"), state.timers.map { it.title })
        viewModel.onEvent(CookingEvent.Finish(CookingResult()))
        assertEquals(listOf("Pasta"), tracker.timers.value.all.map { it.title })
    }

    @Test
    fun finishingArchivesItWithItsResultAndCloses() = test {
        viewModel.onEvent(CookingEvent.Finish(CookingResult(4, "More sage"), listOf("a")))
        assertEquals(mapOf<PhotoOwner, List<String>>(PhotoOwner.PlannedRecipe("1") to listOf("a")), photos.photos.value)
        assertEquals(CookingUiState.Closed, viewModel.uiState.value)
        assertNotNull(saved.finishedAt)
        assertEquals(CookingResult(4, "More sage"), saved.result)
        assertEquals(null, repository.planned.value.last().finishedAt)
    }

    @Test
    fun closesWhenItIsDeletedOnAnotherScreen() = test {
        repository.delete("1")
        assertEquals(CookingUiState.Closed, viewModel.uiState.value)
    }

    @Test
    fun aFinishedOneCannotBeCooked() = test(first.copy(finishedAt = Instant.DISTANT_PAST)) {
        assertEquals(CookingUiState.Closed, viewModel.uiState.value)
    }
}
