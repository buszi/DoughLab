package io.buszi.kitchenlab.core.database

import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.ToppingSetRepository
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.topping.Topping
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class PlanRepositoryTest : DatabaseTest() {

    private val repository get() = app.koin.get<PlanRepository>()

    private val draft = PlanDraft(
        plannerId = "pizza_napoletana",
        title = "Friday Napoletana",
        configJson = """{"ballCount":4}""",
        toppings = listOf(ToppingSet("own", "Mine", listOf(Topping("Nduja", 40.0), Topping("Pepper", 0.0, isStaple = true)))),
        ingredients = listOf(
            IngredientItem("flour", "ingredient_flour", null, 619.05, 100.0, IngredientRole.FLOUR),
            IngredientItem("water", "ingredient_water", null, 402.38, 65.0, IngredientRole.WATER),
            IngredientItem("custom", "Nduja", "Spicy", 80.0, null, IngredientRole.TOPPING),
        ),
    )

    private suspend fun plan(id: String): SavedPlan = assertNotNull(repository.observePlan(id).first())

    @Test
    fun createdPlanIsReadBackUnchanged() = runBlocking {
        val saved = plan(repository.createPlan(draft))

        assertEquals(draft, PlanDraft(saved.plannerId, saved.title, saved.configJson, saved.toppings, draft.ingredients))
        assertEquals(draft.ingredients, saved.ingredients.zip(draft.ingredients) { item, original -> item.copy(id = original.id) })
        assertEquals(clock.now, saved.createdAt)
        assertEquals(clock.now, saved.updatedAt)
    }

    @Test
    fun aBakeIsACopyThatLeavesThePlanAlone() = runBlocking {
        val planId = repository.createPlan(draft)
        repository.setIngredientChecked(plan(planId).ingredients.first().id, true)
        val original = plan(planId)

        val bakeAt = Instant.parse("2026-12-26T19:00:00Z")
        val bakeId = assertNotNull(repository.startBake(planId, bakeAt))
        val bake = plan(bakeId)
        assertEquals(bakeAt, bake.targetBakeAt)
        assertEquals(listOf(original.plannerId, original.title, original.configJson, original.toppings), listOf(bake.plannerId, bake.title, bake.configJson, bake.toppings))
        assertEquals(draft.ingredients, bake.ingredients.zip(draft.ingredients) { item, drafted -> item.copy(id = drafted.id) })

        repository.setIngredientChecked(bake.ingredients[1].id, true)
        repository.deleteIngredient(bake.ingredients[2].id)
        assertEquals(original, plan(planId))
        repository.deletePlan(bakeId)
        assertEquals(original, plan(planId))
        assertEquals(planId, repository.observePlans().first().single().id)
    }

    @Test
    fun aMissingPlanCannotBeBaked() = runBlocking {
        assertNull(repository.startBake("missing", clock.now))
    }

    @Test
    fun toppingSetsAreKeptByCategory() = runBlocking {
        val sets = app.koin.get<ToppingSetRepository>()
        val mine = draft.toppings.single().copy(id = "")
        val id = sets.saveToppingSet(PlannerCategory.PIZZA, mine)
        sets.saveToppingSet(PlannerCategory.FOCACCIA, mine.copy(id = "classic", nameKey = "Onion"))
        assertEquals(listOf(mine.copy(id = id)), sets.observeToppingSets(PlannerCategory.PIZZA).first())

        sets.saveToppingSet(PlannerCategory.PIZZA, mine.copy(id = id, nameKey = "Renamed"))
        assertEquals(listOf("Renamed"), sets.observeToppingSets(PlannerCategory.PIZZA).first().map { it.nameKey })
        sets.deleteToppingSet(id)
        assertEquals(emptyList(), sets.observeToppingSets(PlannerCategory.PIZZA).first())
        assertEquals(listOf("Onion"), sets.observeToppingSets(PlannerCategory.FOCACCIA).first().map { it.nameKey })
    }

    @Test
    fun plansFromTheSameDraftDoNotShareIngredients() = runBlocking {
        val first = repository.createPlan(draft)
        val second = repository.createPlan(draft)
        repository.setIngredientChecked(plan(first).ingredients.first().id, true)

        assertEquals(listOf(true, false, false), plan(first).ingredients.map { it.isChecked })
        assertEquals(listOf(false, false, false), plan(second).ingredients.map { it.isChecked })
    }

    @Test
    fun updateReplacesIngredientsAndKeepsCreationTime() = runBlocking {
        val original = plan(repository.createPlan(draft))
        clock.now += 1.hours
        repository.updatePlan(original.copy(title = "Saturday", ingredients = original.ingredients.drop(1).reversed()))

        val updated = plan(original.id)
        assertEquals("Saturday", updated.title)
        assertEquals(listOf("Nduja", "ingredient_water"), updated.ingredients.map { it.nameKey })
        assertEquals(original.createdAt, updated.createdAt)
        assertEquals(clock.now, updated.updatedAt)
    }

    @Test
    fun checkedStateSurvivesReopeningTheDatabase() = runBlocking {
        val id = repository.createPlan(draft)
        val water = plan(id).ingredients[1].id
        repository.setIngredientChecked(water, true)

        stop()
        start()
        assertEquals(listOf(false, true, false), plan(id).ingredients.map { it.isChecked })

        repository.setIngredientChecked(water, false)
        assertEquals(listOf(false, false, false), plan(id).ingredients.map { it.isChecked })
    }

    @Test
    fun addedIngredientGoesLast() = runBlocking {
        val id = repository.createPlan(draft)
        repository.addIngredient(id, IngredientItem("x", "Basil", null, 8.0, null, IngredientRole.TOPPING))

        assertEquals(listOf("ingredient_flour", "ingredient_water", "Nduja", "Basil"), plan(id).ingredients.map { it.nameKey })
    }

    @Test
    fun deletingAnIngredientKeepsTheOthers() = runBlocking {
        val id = repository.createPlan(draft)
        repository.deleteIngredient(plan(id).ingredients[1].id)

        assertEquals(listOf("ingredient_flour", "Nduja"), plan(id).ingredients.map { it.nameKey })
    }

    @Test
    fun listShowsNewestFirstWithProgress() = runBlocking {
        val older = repository.createPlan(draft)
        clock.now += 1.hours
        repository.createPlan(draft.copy(title = "Empty", ingredients = emptyList()))
        repository.setIngredientChecked(plan(older).ingredients.first().id, true)

        val plans = repository.observePlans().first()
        assertEquals(listOf("Empty", "Friday Napoletana"), plans.map { it.title })
        assertEquals(listOf(0 to 0, 1 to 3), plans.map { it.checkedCount to it.ingredientCount })
        assertNull(plans.first().targetBakeAt)
    }

    @Test
    fun deletingAPlanRemovesItsIngredients() = runBlocking {
        val deleted = repository.createPlan(draft)
        val kept = repository.createPlan(draft)

        repository.deletePlan(deleted)

        assertNull(repository.observePlan(deleted).first())
        assertEquals(3L, rowCount("plan_ingredient"))
        assertEquals(3, plan(kept).ingredients.size)
    }

    private suspend fun bake(planId: String, bakeAt: Instant = clock.now + 1.days) = assertNotNull(repository.startBake(planId, bakeAt))
    private suspend fun archived() = repository.observeFinishedBakes().first().map { it.id }

    @Test
    fun aFinishedBakeIsKeptWithItsTicksEvenWithoutItsPlan() = runBlocking {
        val planId = repository.createPlan(draft)
        val bakeId = bake(planId)
        val active = bake(planId)
        repository.setIngredientChecked(plan(bakeId).ingredients.first().id, true)
        val before = plan(bakeId)
        assertEquals(planId, before.sourcePlanId)
        assertNull(plan(planId).sourcePlanId)

        clock.now += 2.days
        val finishedAt = clock.now
        repository.finishBake(bakeId)
        clock.now += 1.hours
        // Twice, as after a double tap.
        repository.finishBake(bakeId)

        assertEquals(before.copy(finishedAt = finishedAt), plan(bakeId))
        assertEquals(setOf(planId, active), repository.observePlans().first().map { it.id }.toSet())
        val summary = repository.observeFinishedBakes().first().single()
        assertEquals(listOf(bakeId, finishedAt, 1, 3), listOf(summary.id, summary.finishedAt, summary.checkedCount, summary.ingredientCount))

        repository.deletePlan(planId)
        stop()
        start()
        assertEquals(before.copy(finishedAt = finishedAt), plan(bakeId))
        repository.deletePlan(bakeId)
        assertEquals(emptyList(), archived())
        assertEquals(3L, rowCount("plan_ingredient"))
    }

    @Test
    fun aFinishedBakeIsBakedAgainAsItWasThen() = runBlocking {
        val planId = repository.createPlan(draft)
        val bakeId = bake(planId)
        repository.setIngredientChecked(plan(bakeId).ingredients.first().id, true)
        repository.setBakeResult(bakeId, CookingResult(4, "Less yeast"))
        repository.finishBake(bakeId)
        val finished = plan(bakeId)
        repository.updatePlan(plan(planId).copy(title = "Renamed", toppings = emptyList()))
        clock.now += 1.days
        suspend fun expectCopy() {
            val again = plan(bake(bakeId))
            assertEquals(finished.ingredients.map { it.copy(id = "", isChecked = false) }, again.ingredients.map { it.copy(id = "") })
            val expected = finished.copy(
                id = again.id,
                targetBakeAt = clock.now + 1.days,
                ingredients = again.ingredients,
                createdAt = clock.now,
                updatedAt = clock.now,
                finishedAt = null,
                result = CookingResult(),
            )
            assertEquals(expected, again)
            assertEquals(planId, again.sourcePlanId)
            assertEquals(finished, plan(bakeId))
        }
        expectCopy()
        repository.deletePlan(planId)
        expectCopy()
    }

    @Test
    fun aSavedPlanCannotBeFinishedOrGetAResult() = runBlocking {
        val planId = repository.createPlan(draft)
        val before = plan(planId)
        repository.finishBake(planId)
        repository.setBakeResult(planId, CookingResult(5, "Good"))
        assertEquals(before, plan(planId))
        assertEquals(emptyList(), archived())
    }

    @Test
    fun theArchiveStartsWithTheLatest() = runBlocking {
        val planId = repository.createPlan(draft)
        val now = clock.now
        val finishedLate = bake(planId, now + 1.days)
        val finishedEarly = bake(planId, now + 9.days)
        val onTime = bake(planId, now + 2.days)
        clock.now = now + 3.days
        repository.finishBake(finishedEarly)
        repository.finishBake(onTime)
        clock.now = now + 5.days
        repository.finishBake(finishedLate)
        // Finished last, but baked first.
        assertEquals(listOf(finishedEarly, onTime, finishedLate), archived())
    }

    @Test
    fun theLastResultComesFromTheLatestFinishedBakeThatHasOne() = runBlocking {
        val planId = repository.createPlan(draft)
        val other = bake(repository.createPlan(draft))
        val now = clock.now
        val (first, second, third, active) = List(4) { bake(planId, now + (it + 1).days) }
        clock.now = now + 9.days
        for (id in listOf(first, second, third, other)) repository.finishBake(id)
        suspend fun last() = repository.observeLastBakeWithResult(planId).first()
        assertNull(last())

        repository.setBakeResult(other, CookingResult(1))
        repository.setBakeResult(active, CookingResult(1))
        assertNull(last())
        repository.setBakeResult(first, CookingResult(note = "  Less yeast\n"))
        assertEquals(first to CookingResult(note = "Less yeast"), last()?.let { it.id to it.result })
        repository.setBakeResult(second, CookingResult(rating = 4))
        assertEquals(second to CookingResult(rating = 4), last()?.let { it.id to it.result })
        assertEquals(CookingResult(rating = 4), plan(second).result)

        // Cleared, and one with only spaces doesn't count.
        repository.setBakeResult(second, CookingResult(note = " "))
        assertEquals(first, last()?.id)
        repository.deletePlan(first)
        assertNull(last())
    }

    @Test
    fun ingredientNeedsAnExistingPlan() {
        assertFailsWith<Exception> { runBlocking { repository.addIngredient("missing", draft.ingredients.first()) } }
        assertEquals(0L, rowCount("plan_ingredient"))
    }
}
