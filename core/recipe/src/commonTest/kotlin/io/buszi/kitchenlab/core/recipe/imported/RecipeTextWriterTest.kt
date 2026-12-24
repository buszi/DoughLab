package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Quantity.Amount
import io.buszi.kitchenlab.core.recipe.model.Quantity.TextOnly
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.testRecipe
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RecipeTextWriterTest {

    private fun readBack(recipe: Recipe, tags: Set<BuiltInTag> = emptySet()) =
        assertNotNull(RecipeTextReader.read(RecipeTextWriter.write(recipe, tags)))

    /** What the text says, without the ids and line numbers. */
    private fun ImportedRecipe.lines() = (ingredients + steps).map { line ->
        when (line) {
            is ImportedLine.Heading -> line.title
            is ImportedLine.Ingredient -> listOf(line.name, line.quantity, line.note, line.isMain)
            is ImportedLine.Step -> line.title to line.text
        }
    }

    private fun Recipe.lines() = ingredientSections.flatMap { section ->
        listOfNotNull(section.title) + section.ingredients.map { listOf(it.name, it.quantity, it.note, it.id == mainIngredientId) }
    } + stepSections.flatMap { section -> listOfNotNull(section.title) + section.steps.map { it.title to it.text } }

    private fun assertUnchanged(recipe: Recipe, tags: Set<BuiltInTag> = emptySet()) {
        val read = readBack(recipe, tags)
        assertEquals(emptyList(), read.problems)
        assertEquals(recipe.lines(), read.lines())
        assertEquals(recipe.title, read.title)
        assertEquals(recipe.servings, read.servings.toDouble())
        assertEquals(recipe.description, read.description)
        assertEquals(tags, read.builtInTags)
        assertEquals(emptyList(), read.unknownTags)
    }

    private fun recipeOf(quantity: Quantity, note: ScalableText = ScalableText()) = Recipe(
        title = "Soup",
        servings = 4.0,
        ingredientSections = listOf(
            IngredientSection(ingredients = listOf(RecipeIngredient("rice", "Rice", Amount(500.0, unit = RecipeUnit.GRAM)), RecipeIngredient("other", "Other", quantity, note))),
        ),
        stepSections = listOf(StepSection(steps = listOf(RecipeStep("Cook", recognize("Cook for 5 min."))))),
        mainIngredientId = "rice",
    )

    @Test
    fun recipeWithEverythingIsReadBackUnchanged() {
        val recipe = testRecipe.copy(
            description = "Creamy barley with squash.",
            stepSections = testRecipe.stepSections + StepSection("To serve", listOf(RecipeStep("", recognize("Top with 2 x 125 g of cheese.")))),
        )
        assertUnchanged(recipe, setOf(BuiltInTag.DINNER, BuiltInTag.RICE_AND_GROATS))
    }

    @Test
    fun choiceOfWhatScalesIsKept() {
        fun TextPart.flipped() = if (this is TextPart.Measured) copy(scales = !scales) else this
        val text = recognize("Dodaj 1,3 l bulionu i 2 łyżki masła, potem 2 x 125 g sera.")
        val flipped = ScalableText(text.parts.map { it.flipped() })
        assertUnchanged(recipeOf(TextOnly("trochę"), note = flipped))
        assertUnchanged(recipeOf(TextOnly("trochę"), note = text))
    }

    @Test
    fun everyUnitAndRangeIsReadBack() {
        for (unit in RecipeUnit.entries) {
            for (amount in listOf(Amount(2.0, unit = unit), Amount(0.5, unit = unit), Amount(1.5, 2.25, unit), Amount(800.0, 1200.0, unit), Amount(12500.0, unit = unit))) {
                assertUnchanged(recipeOf(amount))
            }
        }
    }

    @Test
    fun amountsWithManyDecimalsStayClose() {
        for (unit in RecipeUnit.entries) {
            for (value in listOf(1.125, 1.0 / 3, 1234.5678, 0.004)) {
                val read = readBack(recipeOf(Amount(value, unit = unit))).ingredients[1] as ImportedLine.Ingredient
                assertEquals(value, (read.quantity as Amount).from, absoluteTolerance = 0.0061, message = "$value $unit")
            }
        }
    }

    @Test
    fun missingFieldsAreReadBack() {
        assertUnchanged(recipeOf(TextOnly("")))
        assertUnchanged(recipeOf(TextOnly(""), note = recognize("fresh")))
    }

    @Test
    fun sectionsNamedLikeTheListsStaySections() {
        val recipe = recipeOf(TextOnly("a bit")).copy(
            stepSections = listOf(StepSection("Przygotowanie", listOf(RecipeStep("Peel", recognize("Peel it.")))), StepSection("Składniki", listOf(RecipeStep("Cook", recognize("Cook it."))))),
        )
        assertUnchanged(recipe)
    }

    @Test
    fun charactersOfTheFormatAreReplaced() {
        val recipe = recipeOf(TextOnly("a bit"), recognize("red | green {or any}\nfresh")).copy(title = "# Soup\nof the day")
        val read = readBack(recipe)
        assertEquals(emptyList(), read.problems)
        assertEquals("Soup of the day", read.title)
        assertEquals("red / green (or any) fresh", (read.ingredients[1] as ImportedLine.Ingredient).note.written)
    }

    @Test
    fun scaledRecipeIsRefused() {
        assertFailsWith<IllegalArgumentException> { RecipeTextWriter.write(testRecipe.scaled(2.0), emptySet()) }
    }

    @Test
    fun promptHoldsTheRecipeAndEveryTag() {
        val prompt = RecipeChangePrompt.write(testRecipe, setOf(BuiltInTag.DINNER))
        assertTrue(prompt.endsWith("```\n${RecipeTextWriter.write(testRecipe, setOf(BuiltInTag.DINNER))}\n```"))
        val tagLine = prompt.lines().single { it.startsWith("- `tags:`") }
        assertTrue(BuiltInTag.entries.all { it.key in tagLine })
    }
}
