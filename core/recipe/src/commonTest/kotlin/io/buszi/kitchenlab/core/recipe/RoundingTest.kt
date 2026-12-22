package io.buszi.kitchenlab.core.recipe

import io.buszi.kitchenlab.core.recipe.model.Quantity.Amount
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.recipe.scaling.rounded
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoundingTest {

    private fun assertRounded(value: Double, unit: RecipeUnit, expected: Double, expectedUnit: DisplayUnit) {
        val rounded = Amount(value, unit = unit).rounded()
        assertEquals(expected, rounded.from, 1e-9, "$value $unit")
        assertEquals(expectedUnit, rounded.unit, "$value $unit")
    }

    @Test
    fun roundsWeightsAndVolumesByTheirSize() {
        assertRounded(4.48, RecipeUnit.GRAM, 4.5, DisplayUnit.GRAM)
        assertRounded(33.6, RecipeUnit.GRAM, 34.0, DisplayUnit.GRAM)
        assertRounded(272.0, RecipeUnit.GRAM, 270.0, DisplayUnit.GRAM)
        assertRounded(998.0, RecipeUnit.GRAM, 1.0, DisplayUnit.KILOGRAM)
        assertRounded(1284.0, RecipeUnit.GRAM, 1.28, DisplayUnit.KILOGRAM)
        assertRounded(2080.0, RecipeUnit.MILLILITER, 2.1, DisplayUnit.LITER)
    }

    @Test
    fun roundsSpoonsToWhatCanBeMeasured() {
        assertRounded(4.8, RecipeUnit.TABLESPOON, 5.0, DisplayUnit.TABLESPOON)
        assertRounded(0.8, RecipeUnit.TEASPOON, 0.75, DisplayUnit.TEASPOON)
        assertRounded(0.05, RecipeUnit.TEASPOON, 0.25, DisplayUnit.TEASPOON)
    }

    @Test
    fun marksRoundedPiecesAsApproximate() {
        assertRounded(4.8, RecipeUnit.PIECE, 5.0, DisplayUnit.PIECE)
        assertTrue(Amount(4.8, unit = RecipeUnit.PIECE).rounded().isApproximate)
        assertRounded(1.6, RecipeUnit.PIECE, 1.6, DisplayUnit.PIECE)
        assertFalse(Amount(1.6, unit = RecipeUnit.PIECE).rounded().isApproximate)
        // 3 * 1.1 / 1.1 isn't exactly 3.
        assertFalse(Amount(3 * 1.1 / 1.1, unit = RecipeUnit.PIECE).rounded().isApproximate)
        assertFalse(Amount(272.0, unit = RecipeUnit.GRAM).rounded().isApproximate)
    }

    @Test
    fun keepsBothEndsOfARangeInOneUnit() {
        val stock = Amount(800.0, 1200.0, RecipeUnit.MILLILITER).rounded()
        assertEquals(0.8, stock.from, 1e-9)
        assertEquals(1.2, stock.to!!, 1e-9)
        assertEquals(DisplayUnit.LITER, stock.unit)
        // 3.6 and 4.4 are both about 4.
        assertNull(Amount(3.6, 4.4, RecipeUnit.CLOVE).rounded().to)
    }

    @Test
    fun showsUnscaledAmountsExactly() {
        assertEquals(1.287, Amount(1287.0, unit = RecipeUnit.GRAM).exact().from, 1e-9)
        assertEquals(272.0, Amount(272.0, unit = RecipeUnit.GRAM).exact().from)
    }
}
