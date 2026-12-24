package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.testRecipe
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RecipeComparisonTest {

    private val old = """
        # Barley with squash
        servings: 8
        description: Creamy barley.
        ## Ingredients
        - Barley | 500 g | rinsed | main
        - Squash | 1.5 kg | diced
        - Butter | 2 tbsp
        ### To serve
        - Butter | 1 tsp
        - Thyme | a few sprigs
        ## Steps
        1. Roast the squash | Roast the squash at 200°C for 30 min.
        2. Cook | Fry the shallots for 5 min, then add the barley and {200 ml} of stock.
        3. Finish | Stir in {2 tbsp} of butter and the squash.
        ### To serve
        4. Serve | Top with thyme.
    """.trimIndent()

    private fun read(text: String) = assertNotNull(RecipeTextReader.read(text))

    private fun changes(vararg replaced: Pair<String, String>): RecipeChanges {
        val new = replaced.fold(old) { text, (from, to) ->
            assertTrue(from in text, from)
            text.replace(from, to)
        }
        return read(new).changesFrom(read(old))
    }

    private fun RecipeChanges.changed() = changedLines.values.map {
        when (it) {
            is ImportedLine.Heading -> it.title
            is ImportedLine.Ingredient -> it.name
            is ImportedLine.Step -> it.title
        }
    }

    @Test
    fun sameRecipeHasNoChanges() {
        assertTrue(changes().isEmpty)
        val written = RecipeTextWriter.write(testRecipe, emptySet())
        assertTrue(read(written).changesFrom(read(written)).isEmpty)
        // Blank lines and a chat around it aren't changes, though the line numbers differ.
        assertTrue(read("Here you are:\n\n```\n$old\n```").changesFrom(read(old)).isEmpty)
    }

    @Test
    fun findsChangesOfTheWholeRecipe() {
        val changes = changes("# Barley with squash" to "# Barley", "servings: 8" to "servings: 4", "Creamy barley." to "Light barley.", " | main" to "", "diced" to "diced | main")
        assertEquals(RecipeChanges("Barley with squash", "8", "Creamy barley.", "Barley"), changes)
    }

    @Test
    fun findsChangedAmountsAndNotes() {
        val changes = changes("1.5 kg" to "1 kg", "rinsed" to "soaked")
        assertEquals(listOf("Barley", "Squash"), changes.changed())
        val squash = changes.changedLines.getValue(6) as ImportedLine.Ingredient
        assertEquals(1500.0, (squash.quantity as Quantity.Amount).from)
        assertEquals(emptySet(), changes.addedLines)
        assertEquals(0, changes.removedCount)
        assertFalse(changes.isRearranged)
    }

    @Test
    fun renamedIngredientIsRemovedAndAdded() {
        val changes = changes("- Squash | 1.5 kg | diced" to "- Mushrooms | 1 kg | sliced")
        assertEquals(setOf(6), changes.addedLines)
        assertEquals(listOf("Squash"), changes.removedIngredients.map { it.name })
        assertEquals(emptyMap(), changes.changedLines)
        assertFalse(changes.isRearranged)
    }

    @Test
    fun sameIngredientInTwoSectionsIsNotMixedUp() {
        val changes = changes("- Butter | 1 tsp" to "- Butter | 2 tsp")
        assertEquals(1.0, ((changes.changedLines.values.single() as ImportedLine.Ingredient).quantity as Quantity.Amount).from)
        assertEquals(1, changes("- Butter | 2 tbsp\n" to "").removedCount)
    }

    @Test
    fun findsChangedSteps() {
        val changes = changes(
            // Only the title is the same.
            "Stir in {2 tbsp} of butter and the squash." to "Season it.",
            // Only a part of the text is the same.
            "2. Cook | Fry the shallots for 5 min" to "2. Cook the barley | Fry the shallots for 8 min",
        )
        assertEquals(listOf("Cook", "Finish"), changes.changed().sorted())
        assertEquals(0, changes.addedLines.size + changes.removedCount)
    }

    @Test
    fun newAndReplacedStepsAreFound() {
        val changes = changes("1. Roast the squash | Roast the squash at 200°C for 30 min." to "1. Fry | Fry the mushrooms.\n2. Wait | Do nothing until they are brown.")
        assertEquals(2, changes.addedLines.size)
        assertEquals(listOf("Roast the squash"), changes.removedSteps.map { it.title })
        assertEquals(emptyMap(), changes.changedLines)
        assertFalse(changes.isRearranged)
    }

    @Test
    fun whatScalesIsCompared() {
        assertEquals(listOf("Cook"), changes("{200 ml}" to "200 ml").changed())
    }

    @Test
    fun orderAndSectionsAreCompared() {
        val line = "- Barley | 500 g | rinsed | main\n"
        for (moved in listOf(changes(line to "", "- Butter | 2 tbsp" to "- Butter | 2 tbsp\n${line.trim()}"), changes("### To serve" to "### Topping"))) {
            assertEquals(RecipeChanges(isRearranged = true), moved)
        }
    }
}
