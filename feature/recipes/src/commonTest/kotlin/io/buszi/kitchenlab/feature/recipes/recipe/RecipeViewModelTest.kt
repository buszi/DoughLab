package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.feature.recipes.FakePhotoRepository
import io.buszi.kitchenlab.feature.recipes.FakePlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZoneContext

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeViewModelTest {

    private val barley = RecipeIngredient("barley", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley))), mainIngredientId = "barley")
    private val repository = FakeRecipeRepository(listOf(FakeRecipeRepository.saved("1", recipe, setOf("dinner", "Family"))))
    private val plannedRepository = FakePlannedRecipeRepository(repository)
    // An hour ahead of UTC, and the clocks go back on 25 October.
    private var now = Instant.parse("2026-10-24T10:00:00Z")
    private val timeCalculator = TimeCalculator(
        clock = object : Clock { override fun now() = now },
        timeZoneProvider = { TimeZoneContext.System.get("Europe/London") },
    )
    private val photos = FakePhotoRepository()
    private val viewModel by lazy { RecipeViewModel(RecipeRoute("1"), SavedStateHandle(), repository, plannedRepository, photos, timeCalculator) }
    private val state get() = viewModel.uiState.value as RecipeUiState.Ready

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        block()
    }

    @Test
    fun showsItsPicture() = test {
        assertNull(state.photoPath)
        photos.sourcePictures.value = mapOf("1" to "a.jpg", "2" to "b.jpg")
        assertEquals("a.jpg", state.photoPath)
    }

    @Test
    fun showsTheTags() = test {
        assertEquals(listOf("dinner", "Family"), state.tags.map { it.id })
    }

    @Test
    fun suggestsTheNextDinnerInTheOriginalSize() = test {
        assertNull(state.newPlan)
        viewModel.onEvent(PlanningEvent.StartPlanning)
        assertEquals(Instant.parse("2026-10-24T18:00:00Z"), state.newPlan?.plannedFor)
        assertEquals(false, state.newPlan?.scaled?.isScaled)

        // Too late to cook for 19:00.
        now = Instant.parse("2026-10-24T17:30:00Z")
        viewModel.onEvent(PlanningEvent.StartPlanning)
        assertEquals(Instant.parse("2026-10-25T19:00:00Z"), state.newPlan?.plannedFor)
    }

    @Test
    fun plansACopyInTheChosenSizeAndTime() = test {
        viewModel.onEvent(PlanningEvent.StartPlanning)
        viewModel.onEvent(PlanningEvent.ChangeSize(SizeEvent.SetMainAmount(800.0)))
        viewModel.onEvent(PlanningEvent.MoveDay(1))
        viewModel.onEvent(PlanningEvent.MoveTime(-30))
        assertEquals(recipe, state.recipe)
        assertEquals(1.6, state.newPlan!!.scaled.factor, 1e-9)

        viewModel.onEvent(PlanningEvent.ConfirmPlan)
        viewModel.onEvent(PlanningEvent.ConfirmPlan)
        val planned = plannedRepository.planned.value.single()
        assertEquals(planned.id, viewModel.plannedIds.first())
        assertEquals(ChosenSize(800.0, "barley", RecipeUnit.GRAM), planned.size)
        // Still 18:30 on the clock after the change of time.
        assertEquals(Instant.parse("2026-10-25T18:30:00Z"), planned.plannedFor)
        assertEquals(recipe, repository.recipes.value.single().recipe)
        assertNull(state.newPlan)
    }

    @Test
    fun doesNotPlanForThePast() = test {
        viewModel.onEvent(PlanningEvent.StartPlanning)
        viewModel.onEvent(PlanningEvent.MoveDay(-1))
        assertTrue(state.newPlan!!.isInPast)
        viewModel.onEvent(PlanningEvent.ConfirmPlan)
        assertEquals(emptyList(), plannedRepository.planned.value)

        viewModel.onEvent(PlanningEvent.MoveDay(1))
        assertFalse(state.newPlan!!.isInPast)
        // The sheet was left open for long.
        now += 24.hours
        viewModel.onEvent(PlanningEvent.ConfirmPlan)
        assertEquals(emptyList(), plannedRepository.planned.value)
    }

    @Test
    fun forgetsTheChoiceWhenDismissed() = test {
        viewModel.onEvent(PlanningEvent.StartPlanning)
        viewModel.onEvent(PlanningEvent.ChangeSize(SizeEvent.StepServings(isUp = true)))
        viewModel.onEvent(PlanningEvent.DismissPlan)
        assertNull(state.newPlan)
        viewModel.onEvent(PlanningEvent.StartPlanning)
        assertFalse(state.newPlan!!.scaled.isScaled)
    }

    @Test
    fun showsHowItTurnedOutTheLastTime() = test {
        assertNull(state.lastResult)
        fun finished(id: String, day: Int, result: CookingResult) =
            PlannedRecipe(id, "1", "Barley", recipe, ChosenSize(), now - day.days, emptySet(), now, finishedAt = now, result)
        plannedRepository.planned.value = listOf(
            finished("old", 9, CookingResult(3, "More sage")),
            finished("latest", 2, CookingResult(4)),
            finished("without", 1, CookingResult()),
            finished("other", 1, CookingResult(1)).copy(recipeId = "2"),
        )
        assertEquals(LastResultUi("latest", now - 2.days, CookingResult(4)), state.lastResult)
        plannedRepository.delete("latest")
        assertEquals("old", state.lastResult?.id)
        plannedRepository.delete("old")
        assertNull(state.lastResult)
    }

    @Test
    fun noticesThatTheRecipeIsGone() = test {
        repository.deleteRecipe("1")
        assertEquals(RecipeUiState.Missing, viewModel.uiState.value)
    }
}
