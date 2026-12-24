package io.buszi.kitchenlab.core.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RolledDigitsTest {
    @Test
    fun `a larger number rolls up and a smaller one down`() {
        for ((small, large) in listOf(
            "260 g" to "270 g",
            "9.8 g" to "10 g",
            "2,8%" to "2,9%",
            "980 g" to "1,040 g",
            "980 g" to "1\u00A0040 g",
            "19:00" to "19:30",
            "5 h 50 min" to "6 h",
            "Fri 25 Dec" to "Sat 26 Dec",
        )) {
            assertTrue(isRollingUp(small, large), "$small to $large")
            assertFalse(isRollingUp(large, small), "$large to $small")
        }
    }

    @Test
    fun `characters are paired from the end so that the unit stays`() {
        assertEquals(listOf(null, 0, 1, 2), replacedIndices("9 g", "10 g"))
        assertEquals(listOf(1, 2, 3), replacedIndices("10 g", "9 g"))
        assertEquals(listOf(null), replacedIndices("", "1"))
    }
}
