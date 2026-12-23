package io.buszi.kitchenlab.core.ui.share

import kotlin.test.Test
import kotlin.test.assertEquals

class ListTextTest {

    @Test
    fun lineLeavesOutWhatIsMissing() {
        assertEquals("Garlic – 5 cloves (sliced)", listLine("Garlic", "5 cloves", "sliced"))
        assertEquals("Garlic – 5 cloves", listLine("Garlic", "5 cloves"))
        assertEquals("Garlic (sliced)", listLine("Garlic", note = "sliced"))
        assertEquals("Lemonade", listLine("Lemonade", amount = " "))
    }

    @Test
    fun everyItemIsOneLine() {
        assertEquals("Flour – 500 g\nThyme (fresh or dried)", listText(listOf("Flour – 500 g", "", "Thyme (fresh\nor dried) ")))
        assertEquals("", listText(emptyList()))
    }
}
