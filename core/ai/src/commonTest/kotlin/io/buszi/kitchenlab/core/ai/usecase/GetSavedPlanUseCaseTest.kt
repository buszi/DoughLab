package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.FakePlanRepository
import io.buszi.kitchenlab.core.ai.fakeRegistry
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest

class GetSavedPlanUseCaseTest {
    private val repository = FakePlanRepository()
    private val getPlan = GetSavedPlanUseCase(repository, fakeRegistry)
    private val bakeAt = Instant.parse("2026-12-25T18:00:00Z")

    @Test
    fun describesTheDoughAndTimeline() = runTest {
        val config = PizzaConfig(PizzaStyle.NAPOLETANA)
        // The plan and its bake have the same title. The bake is newer, so it is the one found.
        val id = repository.startBake(repository.createPlan(config.toDraft("Friday pizza")), bakeAt)

        val plan = getPlan("friday")
        assertEquals(id, plan.planId)
        assertEquals("About the plan", plan.summary)
        assertEquals(1040.0, plan.dough.totalDoughGrams)
        assertEquals(bakeAt, plan.bakeAt)
        assertEquals(config.timeline(bakeAt).startAt, plan.startAt)
        assertEquals(plan.startAt, plan.steps.first().startAt)
        assertEquals(bakeAt, plan.steps.last().startAt)
        assertTrue(plan.steps.all { it.title.startsWith("Step ") })
    }

    @Test
    fun savedPlanHasStepsWithoutDates() = runTest {
        repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday"))

        val plan = getPlan("friday")
        assertEquals(listOf(null, null), listOf(plan.startAt, plan.bakeAt))
        assertTrue(plan.steps.all { it.startAt == null })
        assertEquals(24 * 60, plan.steps.sumOf { it.durationMinutes ?: 0 })
    }

    @Test
    fun refusesMissingAndDamagedPlans() = runTest {
        assertFailsWith<NoSuchElementException> { getPlan("friday") }
        repository.createPlan(PizzaConfig(PizzaStyle.TEGLIA).toDraft("Friday"))
        repository.plans.update { plans -> plans.map { it.copy(configJson = "{") } }
        assertFailsWith<NoSuchElementException> { getPlan("friday") }
    }
}
