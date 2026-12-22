package io.buszi.doughlab.core.ai.usecase

import io.buszi.doughlab.core.ai.FakePlanRepository
import io.buszi.doughlab.core.ai.fakeRegistry
import io.buszi.doughlab.core.ai.model.ChecklistItem
import io.buszi.doughlab.core.ai.model.PlanChecklist
import io.buszi.doughlab.core.pizza.config.PizzaConfig
import io.buszi.doughlab.core.pizza.config.PizzaStyle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

/** Covers both [GetSavedPlanChecklistUseCase] and [UpdateIngredientCheckedUseCase]. */
class SavedPlanChecklistTest {

    private val repository = FakePlanRepository()
    private val getChecklist = GetSavedPlanChecklistUseCase(repository, fakeRegistry)
    private val updateChecked = UpdateIngredientCheckedUseCase(repository, fakeRegistry)

    private suspend fun save(title: String, style: PizzaStyle = PizzaStyle.TEGLIA): String =
        repository.createPlan(PizzaConfig(style).toDraft(title, Instant.parse("2026-12-25T18:00:00Z")))

    private fun PlanChecklist.checked() = items.filter { it.isChecked }.map { it.name }

    @Test
    fun findsAPlanByIdTitleOrPartOfIt() = runTest {
        val friday = save("Piątkowa pizza")
        save("Sunday")
        for (name in listOf(friday, "piątkowa PIZZA", "piatkowa")) assertEquals(friday, getChecklist(name).planId)

        val checklist = getChecklist(friday)
        assertEquals("Piątkowa pizza", checklist.planTitle)
        assertEquals(ChecklistItem("Fior di latte", 162.0, isChecked = false), checklist.items.single { it.name == "Fior di latte" })
    }

    @Test
    fun picksTheLatestOfPlansWithTheSameTitle() = runTest {
        save("Friday")
        assertEquals(save("Friday"), getChecklist("friday").planId)
    }

    @Test
    fun refusesAmbiguousOrMissingPlans() = runTest {
        save("Friday lunch")
        save("Friday dinner")
        assertFailsWith<IllegalArgumentException> { getChecklist("friday") }
        assertFailsWith<IllegalArgumentException> { getChecklist(" ") }
        assertFailsWith<NoSuchElementException> { getChecklist("Monday") }
    }

    @Test
    fun checksAndUnchecksByName() = runTest {
        val id = save("Friday")
        assertEquals(listOf("Mąka"), updateChecked(id, "maka", checked = true).checked())
        assertEquals(listOf("Mąka", "Fior di latte"), updateChecked(id, "fior", checked = true).checked())
        assertEquals(listOf("Fior di latte"), updateChecked(id, "mąka", checked = false).checked())
        assertEquals(listOf("Fior di latte"), getChecklist(id).checked())
    }

    @Test
    fun checksAnIngredientListedTwice() = runTest {
        assertEquals(listOf("Olive oil", "Olive oil"), updateChecked(save("Friday"), "olive oil", checked = true).checked())
    }

    @Test
    fun refusesUnknownIngredientsAndPlans() = runTest {
        val id = save("Friday")
        assertFailsWith<NoSuchElementException> { updateChecked(id, "pineapple", checked = true) }
        assertFailsWith<NoSuchElementException> { updateChecked("missing", "maka", checked = true) }
        assertFailsWith<IllegalArgumentException> { updateChecked(id, "", checked = true) }
        assertFailsWith<IllegalArgumentException> { updateChecked(id, "i", checked = true) }
        assertEquals(emptyList(), getChecklist(id).checked())
    }
}
