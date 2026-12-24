package io.buszi.kitchenlab.feature.dough

import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal class FakePlanRepository(
    private val plans: Flow<List<SavedPlanSummary>> = emptyFlow(),
    private val finishedBakes: Flow<List<SavedPlanSummary>> = emptyFlow(),
    private val savedPlans: Map<String, Flow<SavedPlan?>> = emptyMap(),
) : PlanRepository {
    override fun observePlans() = plans
    override fun observeFinishedBakes() = finishedBakes
    override fun observeLastBakeWithResult(planId: String): Flow<SavedPlanSummary?> = error("Not used")
    override fun observePlan(planId: String): Flow<SavedPlan?> = savedPlans.getValue(planId)
    override suspend fun createPlan(draft: PlanDraft): String = error("Not used")
    override suspend fun updatePlan(plan: SavedPlan) = error("Not used")
    override suspend fun startBake(planId: String, bakeAt: Instant) = error("Not used")
    override suspend fun finishBake(bakeId: String) = error("Not used")
    override suspend fun setBakeResult(bakeId: String, result: CookingResult) = error("Not used")
    override suspend fun addIngredient(planId: String, ingredient: IngredientItem) = error("Not used")

    val ticks = mutableListOf<Pair<String, Boolean>>()
    override suspend fun setIngredientChecked(ingredientId: String, checked: Boolean) {
        ticks += ingredientId to checked
    }

    override suspend fun deleteIngredient(ingredientId: String) = error("Not used")
    override suspend fun deletePlan(planId: String) = error("Not used")
}
