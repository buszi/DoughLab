package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.FakePlanRepository
import io.buszi.doughlab.core.ai.fakeRegistry
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant

class GetSavedPlanUseCaseTest {
    private val repository = FakePlanRepository()
    private val getPlan = GetSavedPlanUseCase(repository, fakeRegistry)
    private val bakeAt = Instant.parse("2026-12-25T18:00:00Z")

    @Test
    fun describesTheDoughAndTimeline() = runTest {
        val config = PizzaConfig(PizzaStyle.NAPOLETANA)
        val id = repository.createPlan(config.toDraft("Friday pizza", bakeAt))

        val plan = getPlan("friday")
        assertEquals(id, plan.planId)
        assertEquals("About the plan", plan.summary)
        assertEquals(1040.0, plan.dough.totalDoughGrams)
        assertEquals(bakeAt, plan.bakeAt)
        assertEquals(config.timeline(bakeAt).startAt, plan.startAt)
        assertEquals(plan.startAt, plan.steps.first().startAt)
        assertEquals(plan.steps.sortedBy { it.startAt }, plan.steps)
        assertTrue(plan.steps.all { it.title.startsWith("Step ") })
    }

    @Test
    fun refusesMissingAndDamagedPlans() = runTest {
        assertFailsWith<NoSuchElementException> { getPlan("friday") }
        repository.createPlan(PizzaConfig(PizzaStyle.TEGLIA).toDraft("Friday", bakeAt))
        repository.plans.update { plans -> plans.map { it.copy(configJson = "{") } }
        assertFailsWith<NoSuchElementException> { getPlan("friday") }
    }
}
