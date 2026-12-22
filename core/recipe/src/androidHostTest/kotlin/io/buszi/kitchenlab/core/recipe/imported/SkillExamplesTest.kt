package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.Quantity
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Keeps the skill for Gemini and [RecipeTextReader] in step. */
class SkillExamplesTest {

    private fun example(heading: String): ImportedRecipe {
        val skill = File("../../gemini/kitchenlab-recipe/SKILL.md").readText()
        return assertNotNull(RecipeTextReader.read(skill.substringAfter("## $heading\n").substringBefore("\n## Example")))
    }

    @Test
    fun bothExamplesAreReadAlike() {
        val english = example("Example in English")
        val polish = example("Example in Polish")
        assertEquals("Barley with roasted squash" to "Pęczak z pieczoną dynią", english.title to polish.title)
        for (recipe in listOf(english, polish)) {
            assertEquals("8", recipe.servings)
            assertTrue((recipe.ingredients + recipe.steps).none { it.isUnclear })
            val ingredients = recipe.ingredients.filterIsInstance<ImportedLine.Ingredient>()
            assertEquals(6, ingredients.count { it.quantity is Quantity.Amount })
            assertEquals(1, ingredients.count { it.isMain })
        }
        fun ImportedRecipe.amounts() = ingredients.filterIsInstance<ImportedLine.Ingredient>().map { it.quantity as? Quantity.Amount }
        assertEquals(english.amounts(), polish.amounts())
        assertEquals(english.ingredients.map { it.number - english.steps[0].number }, polish.ingredients.map { it.number - polish.steps[0].number })
    }
}
