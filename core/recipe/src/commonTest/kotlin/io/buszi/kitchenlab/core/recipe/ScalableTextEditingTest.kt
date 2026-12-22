package io.buszi.kitchenlab.core.recipe

import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.readNumber
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.recipe.text.retyped
import io.buszi.kitchenlab.core.recipe.text.withScaling
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class ScalableTextEditingTest {

    /** "Use a 2 l pot, add 500 g of rice", where the pot stays the same. */
    private val rice = recognize("Use a 2 l pot, add 500 g of rice").withScaling(1, false)

    private fun ScalableText.scaling() = parts.filterIsInstance<TextPart.Measured>().map { it.written to it.scales }

    @Test
    fun turnsScalingOfOneAmountOffAndOn() {
        assertEquals(listOf("2 l" to false, "500 g" to true), rice.scaling())
        assertEquals(listOf("2 l" to true, "500 g" to true), rice.withScaling(1, true).scaling())
        assertEquals("Use a 2 l pot, add 500 g of rice", rice.written)
    }

    @Test
    fun keepsTheChoiceWhenTheTextAroundChanges() {
        assertEquals(listOf("2 l" to false, "500 g" to true), rice.retyped("Use a 2 l pot, add 500 g of brown rice").scaling())
        assertEquals(listOf("2 l" to false, "500 g" to true), rice.retyped("Take and use a 2 l pot, add 500 g of rice").scaling())
        assertEquals(listOf("50 g" to true, "2 l" to false, "500 g" to true), rice.retyped("Melt 50 g. Use a 2 l pot, add 500 g of rice").scaling())
    }

    @Test
    fun keepsTheChoiceWhenTheNumberIsCorrected() {
        assertEquals(listOf("3 l" to false, "500 g" to true), rice.retyped("Use a 3 l pot, add 500 g of rice").scaling())
    }

    @Test
    fun suggestsAgainWhatTheUserDidNotChoose() {
        assertEquals(listOf("125 g" to false), recognize("balls, 125 g").retyped("balls, 2 x 125 g").scaling())
        assertEquals(listOf("500 g" to true), rice.retyped("add 500 g of rice").scaling())
    }

    @Test
    fun leavesAnUnchangedTextAsItWasSaved() {
        // Saved before "2 l" was recognised.
        val saved = ScalableText(listOf(TextPart.Plain("Use a 2 l pot")))
        assertSame(saved, saved.retyped("Use a 2 l pot"))
        assertEquals(ScalableText(), rice.retyped(""))
    }

    @Test
    fun readsNumbersOnTheirOwn() {
        assertEquals(1.5, readNumber(" 1,5 ", DisplayUnit.LITER))
        assertEquals(1500.0, readNumber("1,500", DisplayUnit.GRAM))
        assertEquals(1.25, readNumber("1.250", DisplayUnit.KILOGRAM))
        assertEquals(0.5, readNumber("1/2", DisplayUnit.TEASPOON))
        for (text in listOf("", "a few", "4-5", "-1", "5 g")) assertNull(readNumber(text, DisplayUnit.NONE), text)
    }

    @Test
    fun displayedAmountsLeadBackToTheSavedOnes() {
        for (unit in RecipeUnit.entries) {
            val amount = Quantity.Amount(1250.0, 1500.0, unit)
            assertEquals(amount, amount.exact().toAmount())
        }
        assertEquals(Quantity.Amount(2.0, unit = RecipeUnit.CLOVE), DisplayAmount(2.0, null, DisplayUnit.CLOVE).toAmount())
    }
}
