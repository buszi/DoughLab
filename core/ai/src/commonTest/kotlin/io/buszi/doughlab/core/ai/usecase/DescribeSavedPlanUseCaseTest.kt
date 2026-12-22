package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.FakePlanRepository
import io.buszi.doughlab.core.ai.fakeRegistry
import io.buszi.doughlab.core.focaccia.FocacciaConfig
import io.buszi.doughlab.core.math.dough.Biga
import io.buszi.doughlab.core.math.dough.PrefermentMode
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

class DescribeSavedPlanUseCaseTest {
    private val repository = FakePlanRepository()
    private val bakeAt = Instant.parse("2026-12-25T18:00:00Z")
    private val describe = DescribeSavedPlanUseCase(
        getPlan = GetSavedPlanUseCase(repository, fakeRegistry),
        getChecklist = GetSavedPlanChecklistUseCase(repository, fakeRegistry),
        timeCalculator = TimeCalculator(clock = Clock.System, timeZoneProvider = { TimeZone.UTC }),
    )

    @Test
    fun describesTheRightPlanWithItsCurrentTicks() = runTest {
        val friday = repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday", bakeAt))
        val teglia = repository.createPlan(PizzaConfig(PizzaStyle.TEGLIA).toDraft("Teglia", bakeAt))
        UpdateIngredientCheckedUseCase(repository, fakeRegistry)(friday, "maka", checked = true)

        val lines = describe(friday).lines()
        assertEquals("Title: Friday", lines.first())
        assertContains(lines, "Bake: Friday 2026-12-25 18:00")
        assertContains(lines, "Whole dough: 1040 g, hydration 65%")
        assertContains(lines, "- Mąka: 619.31 g, ticked")
        assertContains(lines, "- Fior di latte: 320 g, not ticked")
        assertEquals(1, lines.count { it.endsWith(", ticked") })
        assertFalse(lines.any { it.startsWith("Biga") })

        assertContains(describe(teglia), "Title: Teglia")
        assertContains(describe(teglia), "Dough for each pan: ")
    }

    @Test
    fun splitsTheDoughWithBiga() = runTest {
        val config = PizzaConfig(PizzaStyle.NAPOLETANA, NapoletanaInput(prefermentMode = PrefermentMode.BIGA))
        val text = describe(repository.createPlan(config.toDraft("Biga", bakeAt)))
        assertContains(text, "Biga, mixed first: flour ")
        assertContains(text, "Added to the ripe biga: ")
    }

    @Test
    fun describesFocaccia() = runTest {
        val text = describe(repository.createPlan(FocacciaConfig().toDraft("Focaccia", bakeAt)))
        assertContains(text, "Whole dough: 960 g, hydration 80%")
        assertContains(text, "Dough for each pan: 960 g")
    }
}
