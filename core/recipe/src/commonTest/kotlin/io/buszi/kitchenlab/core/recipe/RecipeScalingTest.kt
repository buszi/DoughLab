package io.buszi.kitchenlab.core.recipe

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Quantity.Amount
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.scaling.roundedServings
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class RecipeScalingTest {

    private val scaled = testRecipe.scaled(testRecipe.factorForMainAmount(800.0))

    private fun ingredient(id: String) = scaled.ingredients.single { it.id == id }

    private fun assertAmount(from: Double, to: Double?, unit: RecipeUnit, actual: Quantity) {
        actual as Amount
        assertEquals(from, actual.from, 1e-9)
        if (to == null) assertNull(actual.to) else assertEquals(to, actual.to!!, 1e-9)
        assertEquals(unit, actual.unit)
    }

    private fun ScalableText.measured() = parts.filterIsInstance<TextPart.Measured>()

    @Test
    fun scalesEveryKindOfQuantityByTheMainIngredient() {
        assertAmount(800.0, null, RecipeUnit.GRAM, ingredient("barley").quantity)
        assertAmount(1.6, null, RecipeUnit.PIECE, ingredient("squash").quantity)
        assertAmount(6.4, 8.0, RecipeUnit.CLOVE, ingredient("garlic").quantity)
        assertAmount(2240.0, 2560.0, RecipeUnit.MILLILITER, ingredient("stock").quantity)
        assertEquals(Quantity.TextOnly("a few leaves"), ingredient("sage").quantity)
        assertAmount(4.8, null, RecipeUnit.TABLESPOON, ingredient("seeds").quantity)
    }

    @Test
    fun scalesAmountsInNotesAndSteps() {
        assertAmount(1440.0, null, RecipeUnit.GRAM, ingredient("squash").note.measured().single().amount)
        val (roast, cook) = scaled.stepSections.single().steps
        // Neither the time nor the temperature.
        assertEquals(testRecipe.stepSections.single().steps.first(), roast)
        val (before, stock, after) = cook.text.parts
        assertEquals(TextPart.Plain("Pour in ~"), before)
        assertAmount(2080.0, null, RecipeUnit.MILLILITER, (stock as TextPart.Measured).amount)
        assertNull(stock.written)
        assertEquals(TextPart.Plain(" of stock, cook for 20 minutes, then add the 30% cream."), after)
    }

    @Test
    fun scalesByServings() {
        val half = testRecipe.scaled(testRecipe.factorForServings(4.0))
        assertEquals(4.0, half.servings)
        assertEquals(250.0, half.mainAmount?.from)
        assertEquals(12.8, scaled.servings, 1e-9)
        assertEquals(13.0, scaled.roundedServings().from)
        assertEquals(true, scaled.roundedServings().isApproximate)
    }

    @Test
    fun keepsAmountsWhoseScalingIsTurnedOff() {
        val pot = TextPart.Measured(Amount(5000.0, unit = RecipeUnit.MILLILITER), written = "5 l", scales = false)
        assertEquals(listOf<TextPart>(pot), ScalableText(listOf(pot)).scaled(1.6).parts)
    }

    @Test
    fun changesNothingWithoutScaling() {
        assertSame(testRecipe, testRecipe.scaled(testRecipe.factorForMainAmount(500.0)))
    }

    @Test
    fun scalesOnlyByServingsWithoutAMainIngredient() {
        val recipe = testRecipe.copy(mainIngredientId = null)
        assertFailsWith<IllegalArgumentException> { recipe.factorForMainAmount(800.0) }
        assertEquals(1.5, recipe.factorForServings(12.0))
    }

    @Test
    fun rejectsRecipesThatCannotBeScaled() {
        for (id in listOf("garlic", "sage", "missing")) {
            assertFailsWith<IllegalArgumentException>(id) { testRecipe.copy(mainIngredientId = id) }
        }
        assertFailsWith<IllegalArgumentException> { testRecipe.copy(servings = 0.0) }
        assertFailsWith<IllegalArgumentException> { testRecipe.scaled(0.0) }
        assertFailsWith<IllegalArgumentException> {
            testRecipe.copy(ingredientSections = testRecipe.ingredientSections + testRecipe.ingredientSections)
        }
    }

    @Test
    fun survivesSerialization() {
        val described = testRecipe.copy(description = "A creamy one-pot dish.")
        assertEquals(described, Json.decodeFromString<Recipe>(Json.encodeToString(described)))
        // Saved before recipes had descriptions.
        assertEquals("", Json.decodeFromString<Recipe>("""{"title":"Soup","servings":4.0}""").description)
    }
}
