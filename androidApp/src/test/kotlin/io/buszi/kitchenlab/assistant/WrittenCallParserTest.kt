package io.buszi.kitchenlab.assistant

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class WrittenCallParserTest {
    private fun parse(text: String) = WrittenCallParser.parse(text, PlanTool.NAMES)

    private fun tick(name: String) =
        WrittenCall("updateIngredientChecked", mapOf("planId" to "Standard 6 kulek", "ingredientName" to name, "checked" to true))

    @Test
    fun readsSeveralCalls() {
        val text = """
            updateIngredientChecked{planId: <ctrl46> Standard 6 kulek<ctrl46>, ingredientName:<ctrl46> Sól<ctrl46>,checked:true}
            updateIngredientChecked{planId:<ctrl46>Standard 6 kulek<ctrl46>,ingredientName: <ctrl46> Mąka 1000.76g<ctrl46>,checked:true}<ctrl43>
        """.trimIndent()
        assertEquals(listOf(tick("Sól"), tick("Mąka 1000.76g")), parse(text))
    }

    @Test
    fun readsNestedValues() {
        val calls = parse("""calculatePizzaDough{dough:{style:"teglia",hydrationPercent:82.5,ballCount:null,pans:[{lengthCm:40,widthCm:30},{diameterCm:32}]}}""")
        val pans = listOf(mapOf("lengthCm" to 40, "widthCm" to 30), mapOf("diameterCm" to 32))
        val dough = mapOf("style" to "teglia", "hydrationPercent" to 82.5, "pans" to pans)
        assertEquals(listOf(WrittenCall("calculatePizzaDough", mapOf("dough" to dough))), calls)
    }

    @Test
    fun ignoresOrdinaryAnswers() = assertEquals(emptyList(), parse("Mąka: 619.31 g {około}. updateIngredientChecked"))

    @Test
    fun refusesUnfinishedCalls() {
        assertFailsWith<IllegalArgumentException> { parse("updateIngredientChecked{ingredientName:<ctrl46>Sól") }
        assertFailsWith<IllegalArgumentException> { parse("updateIngredientChecked{checked:true") }
        assertFailsWith<IllegalArgumentException> { parse("updateIngredientChecked{checked:true,") }
    }

    @Test
    fun removesAmountsFromIngredientNames() {
        for (name in listOf("Mąka", "Mąka 1000.76g", "- Mąka: 1000,76 g, not ticked", " Mąka 1 g")) {
            assertEquals("Mąka", PlanTool.cleanIngredientName(name))
        }
        assertEquals("Mąka typ 00", PlanTool.cleanIngredientName("Mąka typ 00"))
    }
}
