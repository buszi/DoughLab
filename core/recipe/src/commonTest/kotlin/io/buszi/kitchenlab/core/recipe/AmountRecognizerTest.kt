package io.buszi.kitchenlab.core.recipe

import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit.GRAM
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit.MILLILITER
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit.TABLESPOON
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit.TEASPOON
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountRecognizerTest {

    private fun measured(text: String) = recognize(text).parts.filterIsInstance<TextPart.Measured>()

    private fun assertFinds(text: String, from: Double, unit: RecipeUnit, written: String, to: Double? = null) {
        val found = measured(text).single()
        assertEquals(from, found.amount.from, 1e-6, text)
        if (to == null) assertNull(found.amount.to, text) else assertEquals(to, found.amount.to!!, 1e-6, text)
        assertEquals(unit, found.amount.unit, text)
        assertEquals(written, found.written, text)
    }

    @Test
    fun readsEnglish() {
        assertFinds("Add ~1.3 l of stock", 1300.0, MILLILITER, "1.3 l")
        assertFinds("about 170g, diced", 170.0, GRAM, "170g")
        assertFinds("Use 150 to 200 grams.", 150.0, GRAM, "150 to 200 grams", to = 200.0)
        assertFinds("Stir in 2 tbsp of flour", 2.0, TABLESPOON, "2 tbsp")
        assertFinds("Add 1 1/2 teaspoons of salt", 1.5, TEASPOON, "1 1/2 teaspoons")
        assertFinds("Knead 1,500 g of flour", 1500.0, GRAM, "1,500 g")
    }

    @Test
    fun readsPolish() {
        assertFinds("Wlej ~1,3 l bulionu", 1300.0, MILLILITER, "1,3 l")
        assertFinds("Dolej 1,4–1,6 l wody", 1400.0, MILLILITER, "1,4–1,6 l", to = 1600.0)
        assertFinds("Wsyp 20 dag mąki", 200.0, GRAM, "20 dag")
        assertFinds("Odlej ½ litra wody", 500.0, MILLILITER, "½ litra")
        assertFinds("Dodaj 2 do 3 łyżek oliwy", 2.0, TABLESPOON, "2 do 3 łyżek", to = 3.0)
        assertFinds("Dodaj 1 łyżeczkę soli", 1.0, TEASPOON, "1 łyżeczkę")
        assertFinds("Smaż na 1 łyżce oleju", 1.0, TABLESPOON, "1 łyżce")
        assertFinds("Wymieszaj z 2 łyżeczkami soli", 2.0, TEASPOON, "2 łyżeczkami")
        assertFinds("Odważ 1 500 gramów mąki", 1500.0, GRAM, "1 500 gramów")
        assertFinds("Wlej 1,250 l mleka", 1250.0, MILLILITER, "1,250 l")
    }

    @Test
    fun ignoresEverythingElse() {
        val texts = listOf(
            "Cook for 8-10 min", "Gotuj 2 godziny", "Heat to 180 °C", "Dodaj śmietankę 30%", "Pokrój 2 lemons and 3 garlic cloves",
            "Add 0 g", "Add 5-3 g", "Add 1/0 l", "Zdejmij łyżką", "Cut into 2 large pieces", "",
        )
        for (text in texts) assertEquals(emptyList(), measured(text), text)
    }

    @Test
    fun weightOfOnePieceDoesNotScale() {
        for (text in listOf("2 x 125 g", "2×125 g", "kulki po 125 g", "125 g each", "125 g każda")) {
            assertEquals(false, measured(text).single().scales, text)
        }
        // "Tempo" only ends with "po".
        assertEquals(true, measured("tempo 125 g").single().scales)
    }

    @Test
    fun keepsTheWholeText() {
        val text = "Melt 50 g butter, add 1,5 l stock (or 1 l and 200 ml wine), cook 5 min."
        val parts = recognize(text).parts
        assertEquals(4, parts.count { it is TextPart.Measured })
        assertEquals(
            text,
            parts.joinToString("") {
                when (it) {
                    is TextPart.Plain -> it.text
                    is TextPart.Measured -> it.written!!
                }
            },
        )
    }
}
