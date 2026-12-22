package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.FakePlanRepository
import io.buszi.kitchenlab.core.ai.fakeRegistry
import io.buszi.kitchenlab.core.ai.model.ChecklistItem
import io.buszi.kitchenlab.core.ai.model.PlanChecklist
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest

/** Covers both [GetSavedPlanChecklistUseCase] and [UpdateIngredientCheckedUseCase]. */
class SavedPlanChecklistTest {

    private val repository = FakePlanRepository()
    private val getChecklist = GetSavedPlanChecklistUseCase(repository, fakeRegistry)
    private val updateChecked = UpdateIngredientCheckedUseCase(repository, fakeRegistry)

    private suspend fun save(title: String, style: PizzaStyle = PizzaStyle.TEGLIA): String =
        repository.createPlan(PizzaConfig(style).toDraft(title))

    private suspend fun bake(title: String): String = repository.startBake(save(title), Instant.parse("2026-12-25T18:00:00Z"))!!

    private fun PlanChecklist.checked() = items.filter { it.isChecked }.map { it.name }

    @Test
    fun findsAPlanByIdTitleOrPartOfIt() = runTest {
        val friday = save("Piątkowa pizza")
        save("Sunday")
        for (name in listOf(friday, "piątkowa PIZZA", "piatkowa")) assertEquals(friday, getChecklist(name).planId)

        val checklist = getChecklist(friday)
        assertEquals("Piątkowa pizza", checklist.planTitle)
        assertEquals(ChecklistItem("Fior di latte", 160.0, isChecked = false), checklist.items.single { it.name == "Fior di latte" })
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
        val id = bake("Friday")
        assertEquals(listOf("Świeża bazylia"), updateChecked(id, "swieza", checked = true).checked())
        assertEquals(listOf("Fior di latte", "Świeża bazylia"), updateChecked(id, "fior", checked = true).checked())
        assertEquals(listOf("Fior di latte"), updateChecked(id, "świeża", checked = false).checked())
        assertEquals(listOf("Fior di latte"), getChecklist(id).checked())
    }

    @Test
    fun ticksOnlyBakes() = runTest {
        val id = save("Friday")
        assertFailsWith<IllegalArgumentException> { updateChecked(id, "bazylia", checked = true) }
        assertEquals(emptyList(), getChecklist(id).checked())
    }

    @Test
    fun checksAnIngredientListedTwice() = runTest {
        val id = bake("Friday")
        repository.plans.update { plans -> plans.map { it.copy(ingredients = it.ingredients + it.ingredients.last().copy(id = "extra")) } }
        assertEquals(listOf("Świeża bazylia", "Świeża bazylia"), updateChecked(id, "bazylia", checked = true).checked())
    }

    @Test
    fun leavesOutTheDoughAndStaples() = runTest {
        val id = bake("Friday")
        assertEquals(3, getChecklist(id).items.size)
        assertFailsWith<NoSuchElementException> { updateChecked(id, "maka", checked = true) }
        assertFailsWith<NoSuchElementException> { updateChecked(id, "olive oil", checked = true) }
    }

    @Test
    fun refusesUnknownIngredientsAndPlans() = runTest {
        val id = bake("Friday")
        assertFailsWith<NoSuchElementException> { updateChecked(id, "pineapple", checked = true) }
        assertFailsWith<NoSuchElementException> { updateChecked("missing", "swieza", checked = true) }
        assertFailsWith<IllegalArgumentException> { updateChecked(id, "", checked = true) }
        assertFailsWith<IllegalArgumentException> { updateChecked(id, "i", checked = true) }
        assertEquals(emptyList(), getChecklist(id).checked())
    }
}
