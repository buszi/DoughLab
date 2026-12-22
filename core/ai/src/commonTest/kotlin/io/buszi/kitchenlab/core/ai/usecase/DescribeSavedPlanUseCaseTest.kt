package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.FakePlanRepository
import io.buszi.kitchenlab.core.ai.fakeRegistry
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaInput
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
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
        val friday = repository.startBake(repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday")), bakeAt)!!
        val teglia = repository.createPlan(PizzaConfig(PizzaStyle.TEGLIA).toDraft("Teglia"))
        UpdateIngredientCheckedUseCase(repository, fakeRegistry)(friday, "bazylia", checked = true)

        val lines = describe(friday).lines()
        assertEquals("Title: Friday", lines.first())
        assertContains(lines, "Bake: Friday 2026-12-25 18:00")
        assertContains(lines, "Whole dough: 1040 g, hydration 65%")
        assertTrue(lines.any { it.startsWith("To weigh for the whole dough: flour 619.31 g, water ") })
        assertContains(lines, "- 4, Margherita: ingredient_tomatoes 75 g, Fior di latte 80 g, Świeża bazylia 2 g, Olive oil 7 g")
        assertContains(lines, "- Świeża bazylia: 8 g, ticked")
        assertContains(lines, "- Fior di latte: 320 g, not ticked")
        assertEquals(1, lines.count { it.endsWith(", ticked") })
        assertFalse(lines.any { it.startsWith("Biga") })

        assertContains(describe(teglia), "Title: Teglia")
        assertContains(describe(teglia), "Dough for each pan: ")
        assertContains(lines, "- Step step_bake: Friday 2026-12-25 18:00")
    }

    @Test
    fun givesASavedPlanLengthsInsteadOfDates() = runTest {
        val lines = describe(repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday"))).lines()
        assertContains(lines, "This is a saved plan and not a bake, so it has no dates. The user picks them with the \"Start baking\" button.")
        assertFalse(lines.any { it.startsWith("Bake: ") || "202" in it })
        assertContains(lines, "- Step step_cold_ferment: 18h, 4 °C")
        assertContains(lines, "- Świeża bazylia: 8 g")
        assertFalse(lines.any { it.endsWith("ticked") })
        assertContains(lines, "- Step step_bake")
    }

    @Test
    fun splitsTheDoughWithBiga() = runTest {
        val config = PizzaConfig(PizzaStyle.NAPOLETANA, NapoletanaInput(prefermentMode = PrefermentMode.BIGA))
        val text = describe(repository.createPlan(config.toDraft("Biga")))
        assertContains(text, "Biga, mixed first: flour ")
        assertContains(text, "Added to the ripe biga: ")
    }

    @Test
    fun describesFocaccia() = runTest {
        val text = describe(repository.createPlan(FocacciaConfig().toDraft("Focaccia")))
        assertContains(text, "Whole dough: 960 g, hydration 80%")
        assertContains(text, "Dough for each pan: 960 g")
    }
}
