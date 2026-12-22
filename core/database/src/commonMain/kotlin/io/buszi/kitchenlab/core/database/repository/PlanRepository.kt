package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface PlanRepository {
    /** All saved plans and bakes, most recently updated first. */
    fun observePlans(): Flow<List<SavedPlanSummary>>

    /** Emits null when the plan does not exist or has been deleted. */
    fun observePlan(planId: String): Flow<SavedPlan?>

    /** Saves a new plan and returns its id. Ingredient ids are replaced with unique ones. */
    suspend fun createPlan(draft: PlanDraft): String

    /** Overwrites the plan and its whole ingredient list, including checked state. Items without an id get one. */
    suspend fun updatePlan(plan: SavedPlan)

    /**
     * Copies the plan into a new bake with nothing checked yet, and leaves the plan itself unchanged. To end
     * the bake, delete it with [deletePlan].
     *
     * @return the id of the bake, or null if there is no such plan.
     */
    suspend fun startBake(planId: String, bakeAt: Instant): String?

    /** Adds the ingredient to the end of the plan's list under a new id. */
    suspend fun addIngredient(planId: String, ingredient: IngredientItem)

    suspend fun setIngredientChecked(ingredientId: String, checked: Boolean)

    suspend fun deleteIngredient(ingredientId: String)

    suspend fun deletePlan(planId: String)
}
