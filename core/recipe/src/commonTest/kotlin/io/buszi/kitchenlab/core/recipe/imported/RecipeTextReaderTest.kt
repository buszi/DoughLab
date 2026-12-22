package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecipeTextReaderTest {

    /** Invented, with everything a real answer contained. */
    private val recipe = """
        # Pęczak z dynią
        servings: 8

        ## Ingredients
        - Pęczak | 500 g | lub ryż arborio | main
        - Śmietanka 30% | 200 ml
        - Kiełbasa | 1 | około {170 g}, w kostkę
        - Czosnek | 4-5 cloves | posiekany
        - Tymianek | kilka gałązek | świeże listki
        ### Do podania
        - Natka | do smaku

        ## Steps
        1. Zagotuj bulion | Zagotuj {1,3 l} bulionu w garnku 3 l o średnicy min. 30-32 cm przez 8-10 min.
        2. Wykończ | Wlej {200 ml} śmietanki 30% i dodaj {2 łyżki} masła.
        ### Do podania
        3. Podaj | Posyp natką.
    """.trimIndent()

    private fun read(text: String) = assertNotNull(RecipeTextReader.read(text))
    private fun ingredient(line: String) = read("## Ingredients\n$line").ingredients.single() as ImportedLine.Ingredient
    private fun step(line: String) = read("## Steps\n$line").steps.single() as ImportedLine.Step
    private fun ScalableText.scaling() = parts.filterIsInstance<TextPart.Measured>().filter { it.scales }.map { it.written }
    private fun amount(from: Double, unit: RecipeUnit, to: Double? = null) = Quantity.Amount(from, to, unit)

    @Test
    fun readsAWholeRecipe() {
        val read = read(recipe)
        assertEquals("Pęczak z dynią" to "8", read.title to read.servings)
        assertTrue((read.ingredients + read.steps).none { it.isUnclear })

        val ingredients = read.ingredients.filterIsInstance<ImportedLine.Ingredient>()
        assertEquals(listOf("Pęczak", "Śmietanka 30%", "Kiełbasa", "Czosnek", "Tymianek", "Natka"), ingredients.map { it.name })
        assertEquals(
            listOf(
                amount(500.0, RecipeUnit.GRAM), amount(200.0, RecipeUnit.MILLILITER), amount(1.0, RecipeUnit.NONE),
                amount(4.0, RecipeUnit.CLOVE, to = 5.0), Quantity.TextOnly("kilka gałązek"), Quantity.TextOnly("do smaku"),
            ),
            ingredients.map { it.quantity },
        )
        assertEquals(listOf("Pęczak"), ingredients.filter { it.isMain }.map { it.name })
        assertEquals("lub ryż arborio", ingredients.first().note.written)
        assertEquals("około 170 g, w kostkę", ingredients[2].note.written)
        assertEquals(listOf<String?>("170 g"), ingredients[2].note.scaling())
        assertEquals(ImportedLine.Heading(10, "Do podania"), read.ingredients[5])

        val steps = read.steps.filterIsInstance<ImportedLine.Step>()
        assertEquals(listOf("Zagotuj bulion", "Wykończ", "Podaj"), steps.map { it.title })
        assertEquals("Zagotuj 1,3 l bulionu w garnku 3 l o średnicy min. 30-32 cm przez 8-10 min.", steps[0].text.written)
        assertEquals(listOf<String?>("1,3 l"), steps[0].text.scaling())
        assertEquals(listOf<String?>("200 ml", "2 łyżki"), steps[1].text.scaling())
        assertEquals(ImportedLine.Heading(16, "Do podania"), read.steps[2])
    }

    @Test
    fun leavesOutTheChatAroundTheRecipe() {
        val inBlock = read("Oto przepis:\n\n```markdown\n$recipe\n```\n\nSmacznego!")
        assertEquals(read(recipe).steps.size, inBlock.steps.size)
        assertEquals("Pęczak z dynią", inBlock.title)
        assertEquals(5, inBlock.ingredients.first().number - 3)

        // Without a block, the end can't be told from the recipe, so it is kept and marked.
        val loose = read("Oto przepis:\n$recipe\n\nSmacznego!")
        assertEquals("Pęczak z dynią", loose.title)
        val last = loose.steps.last() as ImportedLine.Step
        assertEquals("Smacznego!" to true, last.text.written to last.isUnclear)
        assertEquals(1, loose.steps.count { it.isUnclear })
    }

    @Test
    fun readsATextThatLostItsMarks() {
        val plain = recipe.lines().joinToString("\r\n") { it.replace(Regex("^(#+|-|\\d\\.) "), "") }
        val read = read(plain)
        assertEquals("Pęczak z dynią" to "8", read.title to read.servings)
        assertEquals(6, read.ingredients.count { it is ImportedLine.Ingredient && !it.isUnclear })
        // The section names can't be recognised any more, but they aren't lost.
        assertEquals(listOf("Do podania"), read.ingredients.filter { it.isUnclear }.map { (it as ImportedLine.Ingredient).name })
        assertEquals(3, read.steps.size)
        assertTrue("Do podania" in (read.steps[1] as ImportedLine.Step).text.written)
    }

    @Test
    fun readsAmountsWrittenInDifferentWays() {
        fun quantity(text: String) = ingredient("- X | $text").also { assertFalse(it.isUnclear, text) }.quantity
        assertEquals(amount(1500.0, RecipeUnit.GRAM), quantity("1,5 kg"))
        assertEquals(amount(1500.0, RecipeUnit.GRAM), quantity("1.5 kg"))
        for (dash in listOf("-", "–", "—", " - ")) {
            assertEquals(amount(1400.0, RecipeUnit.MILLILITER, to = 1600.0), quantity("1.4${dash}1.6 l"))
            assertEquals(amount(4.0, RecipeUnit.CLOVE, to = 5.0), quantity("4${dash}5 cloves"))
        }
        assertEquals(amount(200.0, RecipeUnit.GRAM), quantity("20 dag"))
        assertEquals(amount(2.0, RecipeUnit.TABLESPOON), quantity("2 łyżki"))
        assertEquals(amount(0.5, RecipeUnit.TEASPOON), quantity("1/2 tsp"))
        assertEquals(amount(3.0, RecipeUnit.PIECE), quantity("3 pcs"))
        assertEquals(amount(3.0, RecipeUnit.PIECE), quantity("3 szt."))
        assertEquals(amount(1.5, RecipeUnit.NONE), quantity("1,5"))
        assertEquals(Quantity.TextOnly("a few sprigs"), quantity("a few sprigs"))
    }

    @Test
    fun marksAmountsItCannotRead() {
        for (text in listOf("2 cups", "5-3 g", "0 g", "1-2-3", "about 500 g", "5OO g")) {
            val read = ingredient("- X | $text")
            assertEquals(Quantity.TextOnly(text) to true, read.quantity to read.isUnclear)
        }
    }

    @Test
    fun acceptsMissingFields() {
        val name = ingredient("- Salt")
        assertEquals("Salt" to Quantity.TextOnly(""), name.name to name.quantity)
        assertEquals(true to "", ingredient("- Rice | 500 g | main").let { it.isMain to it.note.written })
        assertEquals("a, b", ingredient("- Rice | 500 g | a | b").note.written)
        assertEquals("" to "Cook it.", step("1. Cook it.").let { it.title to it.text.written })

        val read = read("## Ingredients\n- Rice | 500 g")
        assertEquals("" to "", read.title to read.servings)
        assertEquals("8", read("servings: 8 porcji\n## Steps").servings)
        assertEquals("6-8", read("servings: 6-8\n## Steps").servings)
    }

    @Test
    fun marksBracesItCannotRead() {
        val words = step("1. Fry | Fry {2 shallots} in {2 tbsp} of oil.")
        assertEquals("Fry 2 shallots in 2 tbsp of oil." to true, words.text.written to words.isUnclear)
        assertEquals(listOf<String?>("2 tbsp"), words.text.scaling())
        val open = step("1. Fry | Add {200 ml of cream.")
        assertEquals("Add {200 ml of cream." to true, open.text.written to open.isUnclear)
        assertEquals(emptyList(), open.text.scaling())
    }

    @Test
    fun losesNoLine() {
        val read = read("# Soup\nA family recipe.\nservings: 4\n## Ingredients\nSomething odd\n- Rice | 500 g\n## Steps\n1. Cook | Cook it\nfor 20 min.")
        assertEquals("Something odd" to true, (read.ingredients.first() as ImportedLine.Ingredient).let { it.name to it.isUnclear })
        val steps = read.steps.map { it as ImportedLine.Step }
        assertEquals(listOf("A family recipe." to true, "Cook it for 20 min." to false), steps.map { it.text.written to it.isUnclear })
    }

    @Test
    fun findsNoRecipeInOtherTexts() {
        for (text in listOf("", "  \n ", "Hello!", "- milk\n- eggs", "The ingredients are rice and squash.")) assertNull(RecipeTextReader.read(text))
    }
}
