package io.buszi.kitchenlab.feature.recipes.cooking

import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.feature.recipes.CookingRoute
import io.buszi.kitchenlab.feature.recipes.FakePlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingStepUi
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.Instant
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
    private val viewModel by lazy { CookingViewModel(CookingRoute("1"), repository) }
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
    fun finishingArchivesItWithItsResultAndCloses() = test {
        viewModel.onEvent(CookingEvent.Finish(CookingResult(4, "More sage")))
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
