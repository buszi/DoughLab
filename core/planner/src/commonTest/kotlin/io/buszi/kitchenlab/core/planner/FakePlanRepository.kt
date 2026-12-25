package io.buszi.kitchenlab.core.planner

import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Keeps plans in memory under the ids "1", "2" and so on. */
class FakePlanRepository : PlanRepository {
    val plans = MutableStateFlow(emptyList<SavedPlan>())

    override fun observePlans(): Flow<List<SavedPlanSummary>> = error("Not used")

    override fun observeFinishedBakes(): Flow<List<SavedPlanSummary>> = error("Not used")

    override fun observeLastBakeWithResult(planId: String): Flow<SavedPlanSummary?> = plans.map { plans ->
        plans.filter { it.sourcePlanId == planId && it.finishedAt != null && it.result != CookingResult() }.maxByOrNull { it.bakedAt!! }
            ?.run { SavedPlanSummary(id, plannerId, title, targetBakeAt, configJson, 0, 0, finishedAt, result) }
    }

    override fun observePlan(planId: String): Flow<SavedPlan?> = plans.map { plans -> plans.find { it.id == planId } }

    override suspend fun createPlan(draft: PlanDraft): String {
        val id = "${plans.value.size + 1}"
        val time = Instant.fromEpochSeconds(0)
        plans.value += with(draft) { SavedPlan(id, plannerId, title, null, configJson, toppings, ingredients.map { it.copy(id = it.nameKey) }, time, time) }
        return id
    }

    override suspend fun updatePlan(plan: SavedPlan) {
        val withIds = plan.copy(ingredients = plan.ingredients.map { it.copy(id = it.id.ifEmpty { it.nameKey }) })
        plans.update { plans -> plans.map { if (it.id == plan.id) withIds else it } }
    }

    override suspend fun startBake(planId: String, bakeAt: Instant): String? {
        val plan = plans.value.find { it.id == planId } ?: return null
        val id = "${plans.value.size + 1}"
        val ingredients = plan.ingredients.map { it.copy(id = "$id-${it.id}", isChecked = false) }
        plans.value += plan.copy(
            id = id,
            targetBakeAt = bakeAt,
            ingredients = ingredients,
            sourcePlanId = if (plan.targetBakeAt == null) planId else plan.sourcePlanId,
            finishedAt = null,
            result = CookingResult(),
        )
        return id
    }

    override suspend fun finishBake(bakeId: String) =
        plans.update { plans -> plans.map { if (it.id == bakeId) it.copy(finishedAt = Instant.DISTANT_FUTURE) else it } }

    override suspend fun setBakeResult(bakeId: String, result: CookingResult) =
        plans.update { plans -> plans.map { if (it.id == bakeId) it.copy(result = result) else it } }

    override suspend fun addIngredient(planId: String, ingredient: IngredientItem) = plans.update { plans ->
        plans.map { if (it.id == planId) it.copy(ingredients = it.ingredients + ingredient.copy(id = ingredient.nameKey)) else it }
    }

    override suspend fun setIngredientChecked(ingredientId: String, checked: Boolean) =
        updateIngredients { items -> items.map { if (it.id == ingredientId) it.copy(isChecked = checked) else it } }

    override suspend fun deleteIngredient(ingredientId: String) =
        updateIngredients { items -> items.filter { it.id != ingredientId } }

    override suspend fun deletePlan(planId: String) = plans.update { plans -> plans.filter { it.id != planId } }

    private fun updateIngredients(change: (List<IngredientItem>) -> List<IngredientItem>) =
        plans.update { plans -> plans.map { it.copy(ingredients = change(it.ingredients)) } }
}
