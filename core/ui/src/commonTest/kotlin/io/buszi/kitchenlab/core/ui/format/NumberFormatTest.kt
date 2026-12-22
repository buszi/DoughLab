package io.buszi.kitchenlab.core.ui.format

import kotlin.test.Test
import kotlin.test.assertEquals

class NumberFormatTest {

    private val english = NumberFormat(".", ",")
    private val polish = NumberFormat(",", "\u00A0")

    @Test
    fun groupsThousands() {
        assertEquals("1,040", english.format(1040.0))
        assertEquals("1\u00A0040", polish.format(1040.0))
        assertEquals("1,234,567", english.format(1234567.0))
        assertEquals("999", english.format(999.4))
    }

    @Test
    fun roundsAndDropsTrailingZeros() {
        assertEquals("65", english.format(65.0, 1))
        assertEquals("2,8", polish.format(2.8, 2))
        assertEquals("0.05", english.format(0.05, 2))
        assertEquals("1", english.format(0.999, 2))
        assertEquals("-1.5", english.format(-1.5, 1))
        assertEquals("0", english.format(-0.01, 1))
    }

    @Test
    fun smallerWeightsGetMoreDecimals() {
        assertEquals("0.72", english.formatGrams(0.722))
        assertEquals("1", english.formatGrams(0.996))
        assertEquals("2.5", english.formatGrams(2.47))
        assertEquals("99.9", english.formatGrams(99.94))
        assertEquals("100", english.formatGrams(99.96))
        assertEquals("403", english.formatGrams(402.5))
    }
}
