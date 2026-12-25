package io.buszi.kitchenlab.feature.recipes.planned

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.feature.recipes.FakeKitchenTimerTracker
import io.buszi.kitchenlab.feature.recipes.FakePhotoRepository
import io.buszi.kitchenlab.feature.recipes.FakePlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.planned.model.PlannedRecipeUiState
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.scaling.SizeEvent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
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
import kotlinx.datetime.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class PlannedRecipeViewModelTest {

    private val barley = RecipeIngredient("barley", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val squash = RecipeIngredient("squash", "Squash", Quantity.Amount(170.0, unit = RecipeUnit.GRAM))
    private val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley, squash))), mainIngredientId = "barley")
    private val dinner = Instant.parse("2026-12-26T18:00:00Z")
    private val size = ChosenSize(800.0, "barley", RecipeUnit.GRAM)
    private val first = PlannedRecipe("1", "recipe", recipe.title, recipe, size, dinner, emptySet(), Instant.DISTANT_PAST, finishedAt = null)
    private val recipes = FakeRecipeRepository()
    private val repository = FakePlannedRecipeRepository(recipes, listOf(first, first.copy(id = "2")))
    private val photos = FakePhotoRepository()
    private val tracker = FakeKitchenTimerTracker()
    private val timeCalculator = TimeCalculator(
        clock = object : Clock { override fun now() = dinner + 1.days },
        timeZoneProvider = { TimeZone.UTC },
    )
    private val viewModel by lazy { PlannedRecipeViewModel(PlannedRecipeRoute("1"), SavedStateHandle(), repository, recipes, photos, timeCalculator, tracker) }
    private val state get() = viewModel.uiState.value as PlannedRecipeUiState.Ready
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
    fun showsTheDateAndTheChosenSize() = test {
        assertEquals(dinner, state.plannedFor)
        assertEquals(1.6, state.scaled.factor, 1e-9)
        assertEquals(emptySet(), state.tickedIds)
    }

    @Test
    fun knowsWhereCookingStopped() = test {
        assertEquals(0, state.cookingStep)
        repository.setCookingStep("1", 2)
        assertEquals(2, state.cookingStep)
    }

    @Test
    fun looksLikeTheRecipeItWasCopiedFrom() = test {
        assertEquals(RecipeLook(), state.look)
        recipes.recipes.value = listOf(
            SavedRecipe("recipe", recipe.title, recipe, Instant.DISTANT_PAST, Instant.DISTANT_PAST, listOf(RecipeTag.BuiltIn(BuiltInTag.SOUP))),
        )
        assertEquals(BuiltInTag.SOUP.look, state.look)
    }

    @Test
    fun ticksIngredientsAndClearsThem() = test {
        viewModel.onEvent(PlannedRecipeEvent.TickIngredient("barley", isTicked = true))
        viewModel.onEvent(PlannedRecipeEvent.TickIngredient("squash", isTicked = true))
        viewModel.onEvent(PlannedRecipeEvent.TickIngredient("barley", isTicked = false))
        assertEquals(setOf("squash"), state.tickedIds)
        viewModel.onEvent(PlannedRecipeEvent.ClearTicks)
        assertEquals(emptySet(), state.tickedIds)
    }

    @Test
    fun savesAnotherSizeAndKeepsTheTicks() = test {
        viewModel.onEvent(PlannedRecipeEvent.TickIngredient("squash", isTicked = true))
        viewModel.onEvent(PlannedRecipeEvent.ChangeSize(SizeEvent.StepMainAmount(isUp = true)))
        viewModel.onEvent(PlannedRecipeEvent.ChangeSize(SizeEvent.StepMainAmount(isUp = true)))
        assertEquals(1.8, state.scaled.factor, 1e-9)
        assertEquals(size.copy(amount = 900.0), saved.size)
        assertEquals(setOf("squash"), state.tickedIds)
        assertEquals(size, repository.planned.value.last().size)
    }

    @Test
    fun finishingArchivesIt() = test {
        viewModel.onEvent(PlannedRecipeEvent.TickIngredient("squash", isTicked = true))
        viewModel.onEvent(PlannedRecipeEvent.Finish(CookingResult(4, "More sage"), listOf("a", "b")))
        assertEquals(mapOf<PhotoOwner, List<String>>(PhotoOwner.PlannedRecipe("1") to listOf("a", "b")), photos.photos.value)
        assertEquals(PlannedRecipeUiState.Closed, viewModel.uiState.value)
        assertNotNull(saved.finishedAt)
        assertEquals(CookingResult(4, "More sage"), saved.result)
        val other = repository.planned.value.last()
        assertEquals(null to CookingResult(), other.finishedAt to other.result)
        assertEquals(setOf("squash"), saved.checkedIngredientIds)
    }

    @Test
    fun finishingNeedsNoResult() = test {
        assertNull(saved.finishedAt)
        viewModel.onEvent(PlannedRecipeEvent.Finish(CookingResult()))
        assertEquals(PlannedRecipeUiState.Closed, viewModel.uiState.value)
        assertNotNull(saved.finishedAt)
        assertEquals(CookingResult(), saved.result)
    }

    @Test
    fun deletingRemovesOnlyThisOne() = test {
        viewModel.onEvent(PlannedRecipeEvent.Delete)
        assertEquals(PlannedRecipeUiState.Closed, viewModel.uiState.value)
        assertEquals(listOf("2"), repository.planned.value.map { it.id })
    }

    @Test
    fun showsHowTheSameRecipeTurnedOutTheLastTime() = test {
        assertNull(state.lastResult)
        val last = first.copy(id = "last", plannedFor = dinner - 7.days, finishedAt = dinner, result = CookingResult(4, "More sage"))
        repository.planned.value = listOf(first, last, last.copy(id = "other", recipeId = "other", plannedFor = dinner))
        assertEquals(LastResultUi("last", dinner - 7.days, CookingResult(4, "More sage")), state.lastResult)

        repository.delete("last")
        assertNull(state.lastResult)
    }

    @Test
    fun anArchivedOneShowsNoOtherResult() = test(first.copy(finishedAt = dinner)) {
        repository.planned.value += first.copy(id = "last", plannedFor = dinner - 7.days, finishedAt = dinner, result = CookingResult(4))
        assertNull(state.lastResult)
    }

    @Test
    fun finishingOrDeletingStopsItsTimers() = test {
        tracker.start("1", "Stock", 5.minutes)
        tracker.start("2", "Pasta", 9.minutes)
        viewModel.onEvent(PlannedRecipeEvent.Finish(CookingResult()))
        assertEquals(listOf("Pasta"), tracker.timers.value.all.map { it.title })
        tracker.start("1", "Stock", 5.minutes)
        viewModel.onEvent(PlannedRecipeEvent.Delete)
        assertEquals(listOf("Pasta"), tracker.timers.value.all.map { it.title })
    }

    @Test
    fun closesWhenItIsFinishedOnAnotherScreen() = test {
        repository.finish("1")
        assertEquals(PlannedRecipeUiState.Closed, viewModel.uiState.value)
    }

    @Test
    fun oneFinishedBeforeIsShownAsArchivedInItsSize() = test(first.copy(finishedAt = dinner + 1.days, result = CookingResult(4, "More sage"))) {
        assertEquals(ArchivedUi(dinner, CookingResult(4, "More sage")), state.archived)
        assertEquals(1.6, state.scaled.factor, 1e-9)
    }

    @Test
    fun showsThePictureOfItsRecipe() = test {
        photos.sourcePictures.value = mapOf("recipe" to "a.jpg")
        assertEquals("a.jpg", state.photoPath)
    }

    @Test
    fun anArchivedOneShowsOnlyItsOwnPhotos() = test(first.copy(finishedAt = dinner)) {
        photos.sourcePictures.value = mapOf("recipe" to "a.jpg")
        assertNull(state.photoPath)
    }

    @Test
    fun thePhotosOfAnArchivedOneCanBeChanged() = test(first.copy(finishedAt = dinner)) {
        viewModel.onEvent(PlannedRecipeEvent.SaveResult(CookingResult(4), listOf("a", "b")))
        assertEquals(listOf("a", "b"), state.archived?.photos?.all?.map { it.id })
        viewModel.onEvent(PlannedRecipeEvent.ChangePhoto(PhotoChange.Delete("b")))
        assertEquals(listOf<PhotoChange>(PhotoChange.Delete("b")), photos.changes)
        assertEquals(false, state.archived?.photos?.hasSource)
        recipes.recipes.value = listOf(SavedRecipe("recipe", recipe.title, recipe, Instant.DISTANT_PAST, Instant.DISTANT_PAST, emptyList()))
        assertEquals(true, state.archived?.photos?.hasSource)
    }

    @Test
    fun anArchivedOneIsCookedAgainAsItWasThenAlsoWithoutItsRecipe() = test(
        first.copy(finishedAt = dinner, result = CookingResult(4), checkedIngredientIds = setOf("squash"), cookingStep = 2),
    ) {
        val archived = saved
        fun again(event: PlanningEvent) = viewModel.onEvent(PlannedRecipeEvent.CookAgain(event))
        assertNull(state.newPlan)
        again(PlanningEvent.StartPlanning)
        assertEquals(1.6, state.newPlan!!.scaled.factor, 1e-9)
        assertEquals(dinner + 1.days + 1.hours, state.newPlan?.plannedFor)
        again(PlanningEvent.ChangeSize(SizeEvent.StepMainAmount(isUp = true)))
        again(PlanningEvent.MoveDay(1))
        repeat(2) { again(PlanningEvent.ConfirmPlan) }

        assertNull(state.newPlan)
        assertEquals(archived, saved)
        val planned = repository.planned.value.drop(2).single()
        assertEquals(planned.id, viewModel.plannedIds.first())
        assertEquals(
            PlannedRecipe(planned.id, "recipe", recipe.title, recipe, size.copy(amount = 850.0), dinner + 2.days + 1.hours, emptySet(), planned.createdAt, finishedAt = null),
            planned,
        )
    }

    @Test
    fun onePlannedCannotBeCookedAgain() = test {
        viewModel.onEvent(PlannedRecipeEvent.CookAgain(PlanningEvent.StartPlanning))
        viewModel.onEvent(PlannedRecipeEvent.CookAgain(PlanningEvent.ConfirmPlan))
        assertNull(state.newPlan)
        assertEquals(2, repository.planned.value.size)
    }

    @Test
    fun anArchivedOneSaysWhenItsRecipeWasChanged() = test(first.copy(finishedAt = dinner)) {
        fun save(changed: Recipe) {
            recipes.recipes.value = listOf(SavedRecipe("recipe", changed.title, changed, Instant.DISTANT_PAST, Instant.DISTANT_PAST, emptyList()))
        }
        assertNull(state.changedRecipeId)
        save(recipe)
        assertNull(state.changedRecipeId)
        save(recipe.copy(servings = 4.0))
        assertEquals("recipe", state.changedRecipeId)
        // Not while it is planned, where nothing is about to be copied.
        repository.planned.value = listOf(first)
        assertNull((viewModel.uiState.value as? PlannedRecipeUiState.Ready)?.changedRecipeId)
    }

    @Test
    fun theResultOfAnArchivedOneCanBeChangedAndItCanBeDeleted() = test(first.copy(finishedAt = dinner - 1.days)) {
        assertEquals(ArchivedUi(dinner - 1.days, CookingResult()), state.archived)
        viewModel.onEvent(PlannedRecipeEvent.SaveResult(CookingResult(note = "Too salty"), emptyList()))
        assertEquals(CookingResult(note = "Too salty"), state.archived?.result)
        viewModel.onEvent(PlannedRecipeEvent.Delete)
        assertEquals(PlannedRecipeUiState.Closed, viewModel.uiState.value)
    }

    @Test
    fun anArchivedOneThatCannotBeReadKeepsItsResult() = test(first.copy(recipe = null, finishedAt = dinner, result = CookingResult(2))) {
        assertEquals(PlannedRecipeUiState.Unreadable("Barley", ArchivedUi(dinner, CookingResult(2))), viewModel.uiState.value)
    }

    @Test
    fun oneThatCannotBeReadCanBeDeleted() = test {
        repository.planned.value = listOf(first.copy(recipe = null))
        assertEquals(PlannedRecipeUiState.Unreadable("Barley"), viewModel.uiState.value)
        viewModel.onEvent(PlannedRecipeEvent.Delete)
        assertEquals(PlannedRecipeUiState.Closed, viewModel.uiState.value)
    }
}
