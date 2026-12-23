package io.buszi.kitchenlab.feature.recipes.scaling

import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScaledRecipeTest {

    private val barley = RecipeIngredient("barley", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val squash = RecipeIngredient("squash", "Squash", Quantity.Amount(170.0, unit = RecipeUnit.GRAM))
    private val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley, squash))), mainIngredientId = "barley")
    private val original = recipe.inSize(ChosenSize())

    private fun after(scaled: ScaledRecipe, event: SizeEvent) = recipe.inSize(scaled.sizeAfter(event))
    private fun grams(amount: Double) = DisplayAmount(amount, null, DisplayUnit.GRAM)
    private fun servings(count: Double, isApproximate: Boolean = false) = DisplayAmount(count, null, DisplayUnit.NONE, isApproximate)

    @Test
    fun scalesByTheMainIngredientAndBack() {
        assertFalse(original.isScaled)
        assertEquals(grams(500.0) to servings(8.0), original.mainAmount to original.servings)

        val bigger = after(original, SizeEvent.SetMainAmount(800.0))
        assertTrue(bigger.isScaled)
        assertEquals(1.6, bigger.factor, 1e-9)
        assertEquals(grams(800.0) to servings(13.0, isApproximate = true), bigger.mainAmount to bigger.servings)
        assertEquals(grams(270.0), bigger.displayAmount(squash, bigger.recipe.ingredients.last().quantity as Quantity.Amount))

        assertEquals(original, after(bigger, SizeEvent.ShowOriginal))
    }

    @Test
    fun scalesByServings() {
        val eleven = after(original, SizeEvent.SetServings(11.0))
        // 687.5 g, rounded because it was calculated.
        assertEquals(grams(690.0) to servings(11.0), eleven.mainAmount to eleven.servings)
        val twelve = after(eleven, SizeEvent.StepServings(isUp = true))
        assertEquals(grams(750.0) to servings(12.0), twelve.mainAmount to twelve.servings)
        assertFalse(after(twelve, SizeEvent.SetServings(8.0)).isScaled)
    }

    @Test
    fun showsTheChosenAmountAsItWasTyped() {
        val typed = after(original, SizeEvent.SetMainAmount(812.0))
        assertEquals(grams(812.0), typed.mainAmount)
        assertEquals(grams(812.0), typed.displayAmount(barley, typed.recipe.mainAmount!!))
        val stepped = after(typed, SizeEvent.StepMainAmount(isUp = true))
        assertEquals(grams(850.0), stepped.mainAmount)
        // From 13.6 servings to the next whole one.
        assertEquals(servings(14.0), after(stepped, SizeEvent.StepServings(isUp = true)).servings)
    }

    @Test
    fun keepsTheChoiceWhenTheRecipeIsEdited() {
        val size = original.sizeAfter(SizeEvent.SetMainAmount(800.0))
        val lessBarley = barley.copy(quantity = Quantity.Amount(400.0, unit = RecipeUnit.GRAM))
        assertEquals(2.0, recipe.copy(ingredientSections = listOf(IngredientSection(ingredients = listOf(lessBarley, squash)))).inSize(size).factor, 1e-9)

        // 800 g of barley says nothing about squash.
        assertFalse(recipe.copy(mainIngredientId = "squash").inSize(size).isScaled)
        val withoutMain = recipe.copy(mainIngredientId = null).inSize(size)
        assertNull(withoutMain.mainAmount)
        assertFalse(withoutMain.isScaled)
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
