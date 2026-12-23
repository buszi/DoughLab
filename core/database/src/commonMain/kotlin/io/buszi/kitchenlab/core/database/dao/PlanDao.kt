package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlanWithProgress
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanDao {
    /** Without the finished bakes. */
    @Query(
        """
        SELECT saved_plan.*,
            COUNT(plan_ingredient.id) AS ingredientCount,
            COALESCE(SUM(plan_ingredient.isChecked), 0) AS checkedCount
        FROM saved_plan LEFT JOIN plan_ingredient ON plan_ingredient.planId = saved_plan.id
        WHERE saved_plan.finishedAtEpochMillis IS NULL
        GROUP BY saved_plan.id
        ORDER BY saved_plan.updatedAtEpochMillis DESC
        """,
    )
    fun observePlans(): Flow<List<PlanWithProgress>>

    /** The latest first, by the planned time or by the time of finishing if that was earlier. */
    @Query(
        """
        SELECT saved_plan.*,
            COUNT(plan_ingredient.id) AS ingredientCount,
            COALESCE(SUM(plan_ingredient.isChecked), 0) AS checkedCount
        FROM saved_plan LEFT JOIN plan_ingredient ON plan_ingredient.planId = saved_plan.id
        WHERE saved_plan.finishedAtEpochMillis IS NOT NULL
        GROUP BY saved_plan.id
        ORDER BY MIN(saved_plan.targetBakeEpochMillis, saved_plan.finishedAtEpochMillis) DESC, saved_plan.finishedAtEpochMillis DESC
        """,
    )
    fun observeFinished(): Flow<List<PlanWithProgress>>

    /** In the same order as [observeFinished]. */
    @Query(
        """
        SELECT saved_plan.*,
            COUNT(plan_ingredient.id) AS ingredientCount,
            COALESCE(SUM(plan_ingredient.isChecked), 0) AS checkedCount
        FROM saved_plan LEFT JOIN plan_ingredient ON plan_ingredient.planId = saved_plan.id
        WHERE saved_plan.sourcePlanId = :planId AND saved_plan.finishedAtEpochMillis IS NOT NULL
            AND (saved_plan.rating IS NOT NULL OR saved_plan.note != '')
        GROUP BY saved_plan.id
        ORDER BY MIN(saved_plan.targetBakeEpochMillis, saved_plan.finishedAtEpochMillis) DESC, saved_plan.finishedAtEpochMillis DESC
        LIMIT 1
        """,
    )
    fun observeLastWithResult(planId: String): Flow<PlanWithProgress?>

    @Transaction
    @Query("SELECT * FROM saved_plan WHERE id = :planId")
    fun observePlan(planId: String): Flow<PlanWithIngredients?>

    /** Inserts or updates the plan and replaces its whole ingredient list. */
    @Transaction
    suspend fun savePlan(plan: SavedPlanEntity, ingredients: List<PlanIngredientEntity>) {
        upsertPlan(plan)
        deleteIngredients(plan.id)
        insertIngredients(ingredients)
    }

    /** Adds the ingredient at the end of the list, ignoring its own `sortOrder`. */
    @Transaction
    suspend fun appendIngredient(ingredient: PlanIngredientEntity) {
        insertIngredients(listOf(ingredient.copy(sortOrder = nextSortOrder(ingredient.planId))))
    }

    @Query("UPDATE plan_ingredient SET isChecked = :checked WHERE id = :ingredientId")
    suspend fun setIngredientChecked(ingredientId: String, checked: Boolean)

    @Query("DELETE FROM plan_ingredient WHERE id = :ingredientId")
    suspend fun deleteIngredient(ingredientId: String)

    /** Only a bake can be finished. The first time counts, in case of a double tap. */
    @Query(
        """
        UPDATE saved_plan SET finishedAtEpochMillis = :finishedAt
        WHERE id = :bakeId AND targetBakeEpochMillis IS NOT NULL AND finishedAtEpochMillis IS NULL
        """,
    )
    suspend fun finish(bakeId: String, finishedAt: Long)

    @Query("UPDATE saved_plan SET rating = :rating, note = :note WHERE id = :bakeId AND targetBakeEpochMillis IS NOT NULL")
    suspend fun setResult(bakeId: String, rating: Int?, note: String)

    @Query("DELETE FROM saved_plan WHERE id = :planId")
    suspend fun deletePlan(planId: String)

    @Upsert
    suspend fun upsertPlan(plan: SavedPlanEntity)

    @Insert
    suspend fun insertIngredients(ingredients: List<PlanIngredientEntity>)

    @Query("DELETE FROM plan_ingredient WHERE planId = :planId")
    suspend fun deleteIngredients(planId: String)

    @Query("SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM plan_ingredient WHERE planId = :planId")
    suspend fun nextSortOrder(planId: String): Int
}
