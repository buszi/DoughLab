package io.buszi.doughlab.core.database.repository

import io.buszi.doughlab.core.model.ingredient.IngredientItem
import io.buszi.doughlab.core.model.plan.PlanDraft
import io.buszi.doughlab.core.model.plan.SavedPlan
import io.buszi.doughlab.core.model.plan.SavedPlanSummary
import kotlinx.coroutines.flow.Flow

interface PlanRepository {
    /** All plans, most recently updated first. */
    fun observePlans(): Flow<List<SavedPlanSummary>>

    /** Emits null when the plan does not exist or has been deleted. */
    fun observePlan(planId: String): Flow<SavedPlan?>

    /** Saves a new plan and returns its id. Ingredient ids are replaced with unique ones. */
    suspend fun createPlan(draft: PlanDraft): String

    /** Overwrites the plan and its whole ingredient list, including checked state. */
    suspend fun updatePlan(plan: SavedPlan)

    /** Adds the ingredient to the end of the plan's list under a new id. */
    suspend fun addIngredient(planId: String, ingredient: IngredientItem)

    suspend fun setIngredientChecked(ingredientId: String, checked: Boolean)

    suspend fun deleteIngredient(ingredientId: String)

    suspend fun deletePlan(planId: String)
}
