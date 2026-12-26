package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface PlanRepository {
    /** All saved plans and active bakes, most recently updated first. */
    fun observePlans(): Flow<List<SavedPlanSummary>>

    /** The archive, the latest first: by the planned time, or by the time of finishing if that was earlier. */
    fun observeFinishedBakes(): Flow<List<SavedPlanSummary>>

    /** The latest finished bake of the plan that has a rating or a note. Emits null when there is none. */
    fun observeLastBakeWithResult(planId: String): Flow<SavedPlanSummary?>

    /** Also a finished bake. Emits null when the plan does not exist or has been deleted. */
    fun observePlan(planId: String): Flow<SavedPlan?>

    /** Saves a new plan and returns its id. Ingredient ids are replaced with unique ones. */
    suspend fun createPlan(draft: PlanDraft): String

    /** Overwrites the plan and its whole ingredient list, including checked state. Items without an id get one. */
    suspend fun updatePlan(plan: SavedPlan)

    /**
     * Copies a plan, or a bake as it was made then, into a new bake with nothing checked yet, and leaves the original
     * unchanged. A copy of a bake belongs to the same plan, even if that was changed or deleted since. The bake ends
     * with [finishBake], or with [deletePlan] if it was started by mistake.
     *
     * @return the id of the bake, or null if there is no such plan.
     */
    suspend fun startBake(planId: String, bakeAt: Instant): String?

    /** Archives the bake as it is now. Does nothing to a saved plan. */
    suspend fun finishBake(bakeId: String)

    /** Replaces the whole result of a bake, finished or not. Does nothing to a saved plan. */
    suspend fun setBakeResult(bakeId: String, result: CookingResult)

    /** Adds the ingredient to the end of the plan's list under a new id. */
    suspend fun addIngredient(planId: String, ingredient: IngredientItem)

    suspend fun setIngredientChecked(ingredientId: String, checked: Boolean)

    suspend fun deleteIngredient(ingredientId: String)

    /** Moves a plan or a bake to the trash, also from the archive. Bakes of a deleted plan stay. */
    suspend fun deletePlan(planId: String)
}
