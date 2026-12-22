package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.FakePlanRepository
import io.buszi.doughlab.core.ai.model.PizzaDoughRequest
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class CreateAndSavePizzaPlanUseCaseTest {

    private val now = Instant.parse("2026-12-22T12:00:00Z")
    private val repository = FakePlanRepository()
    private val createPlan = CreateAndSavePizzaPlanUseCase(
        planRepository = repository,
        timeCalculator = TimeCalculator(
            clock = object : Clock { override fun now() = this@CreateAndSavePizzaPlanUseCaseTest.now },
            timeZoneProvider = { TimeZone.UTC },
        ),
    )
    private val request = PizzaDoughRequest("napoletana", ballCount = 6)

    @Test
    fun savesAPlanTheAppCanOpen() = runTest {
        val bakeAt = now + 48.hours
        val result = createPlan(" Friday ", request, bakeAt)

        val saved = repository.plans.value.single()
        assertEquals(listOf(saved.id, "Friday"), listOf(result.planId, result.title))
        assertEquals(listOf("pizza_napoletana", "Friday"), listOf(saved.plannerId, saved.title))
        assertEquals(bakeAt, saved.targetBakeAt)
        assertEquals(6, PizzaConfig.fromJson(saved.configJson)?.napoletana?.ballCount)
        assertEquals(8, saved.ingredients.size)
        assertEquals(bakeAt - 24.hours, result.startAt)
        assertEquals(1560.0, result.dough.totalDoughGrams)
    }

    @Test
    fun suggestsABakeTime() = runTest {
        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), createPlan("Friday", request).bakeAt)
    }

    @Test
    fun savesNothingWhenTheRequestIsInvalid() = runTest {
        assertFailsWith<IllegalArgumentException> { createPlan(" ", request) }
        assertFailsWith<IllegalArgumentException> { createPlan("Friday", request.copy(ballCount = 21)) }
        assertFailsWith<IllegalArgumentException> { createPlan("Friday", request, bakeAt = now - 1.hours) }
        assertEquals(emptyList(), repository.plans.value)
    }
}
