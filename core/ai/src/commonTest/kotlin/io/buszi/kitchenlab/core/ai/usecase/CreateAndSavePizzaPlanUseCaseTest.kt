package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.FakePlanRepository
import io.buszi.kitchenlab.core.ai.model.PizzaDoughRequest
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class CreateAndSavePizzaPlanUseCaseTest {

    private val repository = FakePlanRepository()
    private val createPlan = CreateAndSavePizzaPlanUseCase(repository)
    private val request = PizzaDoughRequest("napoletana", ballCount = 6)

    @Test
    fun savesAPlanTheAppCanOpen() = runTest {
        val result = createPlan(" Friday ", request)

        val saved = repository.plans.value.single()
        assertEquals(listOf(saved.id, "Friday"), listOf(result.planId, result.title))
        assertEquals(listOf("pizza_napoletana", "Friday"), listOf(saved.plannerId, saved.title))
        assertNull(saved.targetBakeAt)
        assertEquals(6, PizzaConfig.fromJson(saved.configJson)?.napoletana?.ballCount)
        assertEquals(3, saved.ingredients.size)
        assertEquals(6, saved.toppings.size)
        assertEquals(1560.0, result.dough.totalDoughGrams)
    }

    @Test
    fun savesNothingWhenTheRequestIsInvalid() = runTest {
        assertFailsWith<IllegalArgumentException> { createPlan(" ", request) }
        assertFailsWith<IllegalArgumentException> { createPlan("Friday", request.copy(ballCount = 21)) }
        assertEquals(emptyList(), repository.plans.value)
    }
}
