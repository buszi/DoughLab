package io.buszi.kitchenlab.core.recipe.imported

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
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
    fun readsTheDescriptionAndTags() {
        val without = read(recipe)
        assertEquals("", without.description)
        assertTrue(without.builtInTags.isEmpty() && without.unknownTags.isEmpty())

        val details = "description: Kremowe danie z kaszy, na jesień.\ntags: dinner, Slow-cooked, `one pot`, dinner, do pracy, Do Pracy,"
        val read = read(recipe.replace("servings: 8", "servings: 8\n$details"))
        assertEquals("Kremowe danie z kaszy, na jesień.", read.description)
        assertEquals(setOf(BuiltInTag.DINNER, BuiltInTag.SLOW_COOKED, BuiltInTag.ONE_POT), read.builtInTags)
        assertEquals(listOf("do pracy"), read.unknownTags)
        assertEquals(without.title to without.servings, read.title to read.servings)
        assertEquals(without.steps.size, read.steps.size)
        assertEquals(emptyList(), read.problems)
    }

    @Test
    fun readsTheDescriptionAndTagsInAnyPlace() {
        val list = "## Ingredients\n- Rice | 500 g | main\n## Steps\n1. Cook it."
        for (before in listOf(
            "# Soup\ntags: soup\ndescription: A soup.\nservings: 4",
            "Soup\n**Opis:** A soup.\n**Tagi:** soup\n\n**Porcje:** 4",
            "# Soup\nservings: 4\n## Tags: #soup\n## Description: A\nDescription: soup.",
        )) {
            val read = read("$before\n$list")
            assertEquals("Soup" to "4", read.title to read.servings, before)
            assertEquals("A soup." to setOf(BuiltInTag.SOUP), read.description to read.builtInTags, before)
            assertEquals(emptyList(), read.problems, before)
        }
        val empty = read("# Soup\nservings: 4\ndescription:\ntags:\n$list")
        assertEquals(emptyList(), empty.problems)
        assertEquals("" to emptyList<String>(), empty.description to empty.unknownTags)
        // Without servings, neither is taken for the title.
        assertEquals("Soup", read("Soup\ndescription: A soup.\ntags: soup\n$list").title)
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

    private fun problems(text: String) = read(text).problems.map { it.kind to it.line }

    /** Finds problems of single lines in a recipe without any other. */
    private fun problemsWith(ingredient: String = "- Peas | 500 g", step: String = "2. Serve | Serve it.") =
        problems("# Soup\nservings: 4\n## Ingredients\n- Rice | 500 g | main\n$ingredient\n## Steps\n1. Cook | Cook it.\n$step")

    @Test
    fun findsNoProblemsInAGoodRecipe() {
        assertEquals(emptyList(), read(recipe).problems)
        assertEquals(emptyList(), problemsWith())
        assertEquals("Pęczak", read(recipe).mainIngredient?.name)
    }

    @Test
    fun findsMissingParts() {
        assertEquals(
            listOf<Pair<ImportProblemKind, Int?>>(
                ImportProblemKind.NO_TITLE to null, ImportProblemKind.NO_SERVINGS to null,
                ImportProblemKind.NO_INGREDIENTS to null, ImportProblemKind.NO_STEPS to null,
            ),
            problems("## Ingredients\n### To serve\n## Steps"),
        )
        for (servings in listOf("", "6-8", "8.5", "0", "a few")) {
            val text = "# Soup\nservings: $servings\n## Ingredients\n- Rice | 500 g | main\n## Steps\n1. Cook it."
            assertEquals(listOf<Pair<ImportProblemKind, Int?>>(ImportProblemKind.WRONG_SERVINGS to 2), problems(text), servings)
        }
    }

    @Test
    fun findsProblemsWithTheMainIngredient() {
        fun of(ingredients: String) = problems("# Soup\nservings: 4\n## Ingredients\n$ingredients\n## Steps\n1. Cook it.")
        assertEquals(listOf<Pair<ImportProblemKind, Int?>>(ImportProblemKind.NO_MAIN_INGREDIENT to null), of("- Rice | 500 g\n- Peas | 200 g"))
        // Nothing could be marked here.
        assertEquals(emptyList(), of("- Rice | some\n- Garlic | 4-5 cloves"))
        assertEquals(
            listOf<Pair<ImportProblemKind, Int?>>(ImportProblemKind.SEVERAL_MAIN_INGREDIENTS to 5, ImportProblemKind.SEVERAL_MAIN_INGREDIENTS to 6),
            of("- Rice | 500 g | main\n- Peas | 200 g | main\n- Leek | 1 | main"),
        )
        for (amount in listOf("400-500 g", "some")) {
            assertEquals(listOf<Pair<ImportProblemKind, Int?>>(ImportProblemKind.MAIN_WITHOUT_SINGLE_AMOUNT to 4), of("- Rice | $amount | main"))
        }
    }

    @Test
    fun findsProblemsInIngredients() {
        val expected = mapOf(
            "- Oil | 2 cups" to ImportProblemKind.UNKNOWN_UNIT,
            "- Oil | 1-2 duże chlusty" to ImportProblemKind.UNKNOWN_UNIT,
            "- Oil | 5-3 g" to ImportProblemKind.UNREADABLE_AMOUNT,
            "- Oil | 0 g" to ImportProblemKind.UNREADABLE_AMOUNT,
            "- Oil | 5OO g" to ImportProblemKind.UNREADABLE_AMOUNT,
            "- Oil | about 500 g" to ImportProblemKind.UNREADABLE_AMOUNT,
            "- Oil | 2 x 400 g" to ImportProblemKind.UNREADABLE_AMOUNT,
            "- | 500 g" to ImportProblemKind.NO_NAME,
            "- Oil | 1 | about {170 g" to ImportProblemKind.UNPAIRED_BRACE,
            "- Oil | 1 | about 170 g}" to ImportProblemKind.UNPAIRED_BRACE,
            "- Oil | 1 | about {one glug}" to ImportProblemKind.NO_AMOUNT_IN_BRACES,
            "Something odd" to ImportProblemKind.UNEXPECTED_LINE,
        )
        for ((line, kind) in expected) assertEquals(listOf<Pair<ImportProblemKind, Int?>>(kind to 5), problemsWith(ingredient = line), line)
    }

    @Test
    fun findsProblemsInSteps() {
        val expected = mapOf(
            "2. Fry | Add {2 tbsp of oil." to ImportProblemKind.UNPAIRED_BRACE,
            "2. Fry | Add {2 shallots}." to ImportProblemKind.NO_AMOUNT_IN_BRACES,
            "2. Fry |" to ImportProblemKind.NO_STEP_TEXT,
        )
        for ((line, kind) in expected) assertEquals(listOf<Pair<ImportProblemKind, Int?>>(kind to 8), problemsWith(step = line), line)
        // In a step of several lines, the one with the mistake counts.
        assertEquals(listOf<Pair<ImportProblemKind, Int?>>(ImportProblemKind.UNPAIRED_BRACE to 9), problemsWith(step = "2. Fry | Fry it\nin {2 tbsp of oil."))
        assertEquals(listOf<Pair<ImportProblemKind, Int?>>(ImportProblemKind.UNEXPECTED_LINE to 9), problemsWith(step = "\nEnjoy!"))
    }

    @Test
    fun findsAllProblemsAtOnce() {
        val text = "Here you are:\n```\n# Soup\n\n## Ingredients\n- Oil | 2 glugs | {some}\n- Rice | 500 g\n## Steps\n1. Cook | Add {500 g of rice.\n```"
        assertEquals(
            listOf(
                ImportProblem(ImportProblemKind.NO_SERVINGS),
                ImportProblem(ImportProblemKind.NO_MAIN_INGREDIENT),
                ImportProblem(ImportProblemKind.UNKNOWN_UNIT, 6, "- Oil | 2 glugs | {some}"),
                ImportProblem(ImportProblemKind.NO_AMOUNT_IN_BRACES, 6, "- Oil | 2 glugs | {some}"),
                ImportProblem(ImportProblemKind.UNPAIRED_BRACE, 9, "1. Cook | Add {500 g of rice."),
            ),
            read(text).problems,
        )
    }

    @Test
    fun findsNoRecipeInOtherTexts() {
        for (text in listOf("", "  \n ", "Hello!", "- milk\n- eggs", "The ingredients are rice and squash.")) assertNull(RecipeTextReader.read(text))
    }
}
