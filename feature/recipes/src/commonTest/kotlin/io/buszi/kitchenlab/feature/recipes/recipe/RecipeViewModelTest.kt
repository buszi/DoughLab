package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeViewModelTest {

    private val barley = RecipeIngredient("barley", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val squash = RecipeIngredient("squash", "Squash", Quantity.Amount(170.0, unit = RecipeUnit.GRAM))
    private val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley, squash))), mainIngredientId = "barley")
    private val repository = FakeRecipeRepository(listOf(FakeRecipeRepository.saved("1", recipe)))
    private val viewModel by lazy { RecipeViewModel(RecipeRoute("1"), SavedStateHandle(), repository) }
    private val state get() = viewModel.uiState.value as RecipeUiState.Ready

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        block()
    }

    private fun grams(amount: Double) = DisplayAmount(amount, null, DisplayUnit.GRAM)
    private fun servings(count: Double, isApproximate: Boolean = false) = DisplayAmount(count, null, DisplayUnit.NONE, isApproximate)
    private fun squashAmount() = state.displayAmount(squash, state.recipe.ingredients.last().quantity as Quantity.Amount)

    @Test
    fun scalesByTheMainIngredientAndBack() = test {
        assertFalse(state.isScaled)
        assertEquals(grams(500.0) to servings(8.0), state.mainAmount to state.servings)

        viewModel.onEvent(RecipeEvent.SetMainAmount(800.0))
        assertTrue(state.isScaled)
        assertEquals(1.6, state.factor, 1e-9)
        assertEquals(grams(800.0) to servings(13.0, isApproximate = true), state.mainAmount to state.servings)
        assertEquals(grams(270.0), squashAmount())

        viewModel.onEvent(RecipeEvent.ShowOriginal)
        assertEquals(recipe, state.recipe)
        assertFalse(state.isScaled)
        assertEquals(recipe, repository.recipes.value.single().recipe)
    }

    @Test
    fun scalesByServings() = test {
        viewModel.onEvent(RecipeEvent.SetServings(11.0))
        // 687.5 g, rounded because it was calculated.
        assertEquals(grams(690.0) to servings(11.0), state.mainAmount to state.servings)
        viewModel.onEvent(RecipeEvent.StepServings(isUp = true))
        assertEquals(grams(750.0) to servings(12.0), state.mainAmount to state.servings)
        viewModel.onEvent(RecipeEvent.SetServings(8.0))
        assertFalse(state.isScaled)
    }

    @Test
    fun showsTheChosenAmountAsItWasTyped() = test {
        viewModel.onEvent(RecipeEvent.SetMainAmount(812.0))
        assertEquals(grams(812.0), state.mainAmount)
        assertEquals(grams(812.0), state.displayAmount(barley, state.recipe.mainAmount!!))
        viewModel.onEvent(RecipeEvent.StepMainAmount(isUp = true))
        assertEquals(grams(850.0), state.mainAmount)
        // From 13.6 servings to the next whole one.
        viewModel.onEvent(RecipeEvent.StepServings(isUp = true))
        assertEquals(servings(14.0), state.servings)
    }

    @Test
    fun keepsTheChoiceWhenTheRecipeIsEdited() = test {
        viewModel.onEvent(RecipeEvent.SetMainAmount(800.0))
        val bigger = recipe.copy(ingredientSections = listOf(IngredientSection(ingredients = listOf(barley.copy(quantity = Quantity.Amount(400.0, unit = RecipeUnit.GRAM)), squash))))
        repository.updateRecipe("1", bigger)
        assertEquals(2.0, state.factor, 1e-9)

        // 800 g of barley says nothing about squash.
        repository.updateRecipe("1", recipe.copy(mainIngredientId = "squash"))
        assertFalse(state.isScaled)
        repository.updateRecipe("1", recipe.copy(mainIngredientId = null))
        assertNull(state.mainAmount)
        assertFalse(state.isScaled)
    }

    @Test
    fun ticksIngredientsAndClearsThemAtOnce() = test {
        viewModel.onEvent(RecipeEvent.SetMainAmount(800.0))
        viewModel.onEvent(RecipeEvent.TickIngredient("barley", isTicked = true))
        viewModel.onEvent(RecipeEvent.TickIngredient("squash", isTicked = true))
        viewModel.onEvent(RecipeEvent.TickIngredient("barley", isTicked = false))
        assertEquals(setOf("squash"), state.tickedIds)
        // Neither changes the other.
        assertEquals(grams(800.0), state.mainAmount)
        viewModel.onEvent(RecipeEvent.ShowOriginal)
        assertEquals(setOf("squash"), state.tickedIds)

        viewModel.onEvent(RecipeEvent.TickIngredient("barley", isTicked = true))
        viewModel.onEvent(RecipeEvent.ClearTicks)
        assertEquals(emptySet(), state.tickedIds)
        assertEquals(recipe, repository.recipes.value.single().recipe)
    }

    @Test
    fun noticesThatTheRecipeIsGone() = test {
        repository.deleteRecipe("1")
        assertEquals(RecipeUiState.Missing, viewModel.uiState.value)
    }

    @Test
    fun stepsThroughRoundNumbers() {
        fun steps(from: Double, unit: RecipeUnit) = stepAmount(from, unit, isUp = false) to stepAmount(from, unit, isUp = true)
        assertEquals(450.0 to 550.0, steps(500.0, RecipeUnit.GRAM))
        assertEquals(500.0 to 550.0, steps(520.0, RecipeUnit.GRAM))
        assertEquals(950.0 to 1100.0, steps(1000.0, RecipeUnit.MILLILITER))
        assertEquals(90.0 to 150.0, steps(100.0, RecipeUnit.GRAM))
        assertEquals(10.0 to 20.0, steps(10.0, RecipeUnit.GRAM))
        assertEquals(0.5 to 1.5, steps(1.0, RecipeUnit.TEASPOON))
        assertEquals(1.0 to 2.0, steps(1.0, RecipeUnit.PIECE))
        assertEquals(12.0 to 13.0, steps(12.8, RecipeUnit.NONE))
    }
}
