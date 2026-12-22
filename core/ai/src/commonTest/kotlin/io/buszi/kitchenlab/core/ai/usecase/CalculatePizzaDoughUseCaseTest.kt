package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.PanRequest
import io.buszi.kitchenlab.core.ai.model.PizzaDoughRequest
import io.buszi.kitchenlab.core.math.dough.Biga
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalculatePizzaDoughUseCaseTest {

    private val calculate = CalculatePizzaDoughUseCase()

    private fun assertInvalid(messagePart: String, request: PizzaDoughRequest) {
        val message = assertFailsWith<IllegalArgumentException> { calculate(request) }.message.orEmpty()
        assertTrue(messagePart in message, "\"$message\" should mention \"$messagePart\"")
    }

    @Test
    fun calculatesDoughBalls() {
        val dough = calculate(PizzaDoughRequest("Napoletana", ballCount = 6, ballWeightGrams = 280, fermentationHours = 72.0))
        assertEquals("pizza_napoletana", dough.plannerId)
        assertEquals(1680.0, dough.totalDoughGrams)
        assertEquals(1001.0, dough.total.flourGrams, absoluteTolerance = 0.5)
        assertEquals(0.72, dough.total.freshYeastGrams, absoluteTolerance = 0.01)
        assertNull(dough.biga)
        assertEquals(dough.total, dough.finalDough)
        assertEquals(emptyList(), dough.doughPerPanGrams)
    }

    @Test
    fun splitsABigaFromTheFreshFlour() {
        val dough = calculate(PizzaDoughRequest("napoletana", prefermentMode = "biga", bigaFlourPercent = 80.0, hydrationPercent = 68.0))
        val biga = assertNotNull(dough.biga)
        assertEquals(68.0, dough.hydrationPercent)
        assertEquals(0.8, biga.flourGrams / dough.total.flourGrams, absoluteTolerance = 0.001)
        assertEquals(dough.total.flourGrams, biga.flourGrams + dough.finalDough.flourGrams, absoluteTolerance = 0.02)
        assertEquals(0.0, dough.finalDough.freshYeastGrams)
    }

    @Test
    fun dividesOneDoughIntoDifferentPans() {
        val pans = listOf(PanRequest(lengthCm = 40.0, widthCm = 30.0), PanRequest(diameterCm = 32.0))
        val dough = calculate(PizzaDoughRequest("pizza_teglia", pans = pans))
        assertEquals(listOf(720.0, 482.55), dough.doughPerPanGrams)
        assertEquals(1202.55, dough.totalDoughGrams)
    }

    @Test
    fun calculatesFocaccia() {
        val dough = calculate(PizzaDoughRequest("focaccia", hydrationPercent = 100.0))
        assertEquals("focaccia", dough.plannerId)
        assertEquals(960.0, dough.totalDoughGrams)
        assertEquals(dough.total.flourGrams, dough.total.waterGrams)
        assertInvalid("Hydration", PizzaDoughRequest("focaccia", hydrationPercent = 60.0))
        assertInvalid("Dough balls", PizzaDoughRequest("focaccia", ballCount = 4))
        assertInvalid("don't fit", PizzaDoughRequest("focaccia", fermentationHours = 5.0))
    }

    @Test
    fun refusesValuesOutOfRange() {
        assertInvalid("Ball count", PizzaDoughRequest("napoletana", ballCount = 0))
        assertInvalid("Ball weight", PizzaDoughRequest("napoletana", ballWeightGrams = 1000))
        assertInvalid("Hydration", PizzaDoughRequest("napoletana", hydrationPercent = 80.0))
        assertInvalid("Hydration", PizzaDoughRequest("teglia", hydrationPercent = Double.NaN))
        assertInvalid("Total time", PizzaDoughRequest("napoletana", fermentationHours = 200.0))
        assertInvalid("don't fit", PizzaDoughRequest("napoletana", fermentationHours = 3.0))
        assertInvalid("Biga flour", PizzaDoughRequest("napoletana", prefermentMode = "biga", bigaFlourPercent = 5.0))
        assertInvalid("Pan length", PizzaDoughRequest("teglia", pans = listOf(PanRequest(lengthCm = 400.0, widthCm = 30.0))))
        assertInvalid("Pan count", PizzaDoughRequest("teglia", pans = List(11) { PanRequest(diameterCm = 30.0) }))
    }

    @Test
    fun refusesUnknownOrContradictoryChoices() {
        assertInvalid("Style", PizzaDoughRequest("deep dish"))
        assertInvalid("Preferment mode", PizzaDoughRequest("napoletana", prefermentMode = "poolish"))
        assertInvalid("Pans are only", PizzaDoughRequest("napoletana", pans = listOf(PanRequest(diameterCm = 30.0))))
        assertInvalid("Biga flour needs", PizzaDoughRequest("napoletana", bigaFlourPercent = 80.0))
        assertInvalid("Dough balls", PizzaDoughRequest("teglia", ballCount = 4))
        assertInvalid("Preferments", PizzaDoughRequest("teglia", prefermentMode = "biga"))
        assertInvalid("A pan needs", PizzaDoughRequest("teglia", pans = listOf(PanRequest(lengthCm = 40.0))))
        assertInvalid("A pan needs", PizzaDoughRequest("teglia", pans = listOf(PanRequest(40.0, 30.0, 32.0))))
    }
}
