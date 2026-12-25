package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannedRecipeDao {
    /** Without the finished ones. */
    @Transaction
    @Query("SELECT * FROM planned_recipe WHERE finishedAtEpochMillis IS NULL ORDER BY plannedForEpochMillis, createdAtEpochMillis")
    fun observePlanned(): Flow<List<PlannedRecipeWithChecks>>

    /** The latest first, by the planned time or by the time of finishing if that was earlier. */
    @Transaction
    @Query(
        """
        SELECT * FROM planned_recipe WHERE finishedAtEpochMillis IS NOT NULL
        ORDER BY MIN(plannedForEpochMillis, finishedAtEpochMillis) DESC, finishedAtEpochMillis DESC
        """,
    )
    fun observeFinished(): Flow<List<PlannedRecipeWithChecks>>

    /** In the same order as [observeFinished]. */
    @Transaction
    @Query(
        """
        SELECT * FROM planned_recipe
        WHERE recipeId = :recipeId AND finishedAtEpochMillis IS NOT NULL AND (rating IS NOT NULL OR note != '')
        ORDER BY MIN(plannedForEpochMillis, finishedAtEpochMillis) DESC, finishedAtEpochMillis DESC
        LIMIT 1
        """,
    )
    fun observeLastWithResult(recipeId: String): Flow<PlannedRecipeWithChecks?>

    @Transaction
    @Query("SELECT * FROM planned_recipe WHERE id = :id")
    fun observe(id: String): Flow<PlannedRecipeWithChecks?>

    /** Inserts or updates the planned recipe and replaces its ticks. */
    @Transaction
    suspend fun save(planned: PlannedRecipeEntity, checks: List<PlannedRecipeCheckEntity>) {
        upsert(planned)
        deleteChecks(planned.id)
        for (check in checks) addCheck(check)
    }

    @Upsert
    suspend fun upsert(planned: PlannedRecipeEntity)

    @Insert
    suspend fun insert(planned: PlannedRecipeEntity)

    @Query("UPDATE planned_recipe SET sizeJson = :sizeJson WHERE id = :id")
    suspend fun setSize(id: String, sizeJson: String)

    @Query("UPDATE planned_recipe SET cookingStep = :step WHERE id = :id")
    suspend fun setCookingStep(id: String, step: Int)

    /** The first time counts, in case of a double tap. */
    @Query("UPDATE planned_recipe SET finishedAtEpochMillis = :finishedAt WHERE id = :id AND finishedAtEpochMillis IS NULL")
    suspend fun finish(id: String, finishedAt: Long)

    @Query("UPDATE planned_recipe SET rating = :rating, note = :note WHERE id = :id")
    suspend fun setResult(id: String, rating: Int?, note: String)

    @Query("DELETE FROM planned_recipe WHERE id = :id")
    suspend fun delete(id: String)

    @Upsert
    suspend fun addCheck(check: PlannedRecipeCheckEntity)

    @Query("DELETE FROM planned_recipe_check WHERE plannedRecipeId = :id AND ingredientId = :ingredientId")
    suspend fun deleteCheck(id: String, ingredientId: String)

    @Query("DELETE FROM planned_recipe_check WHERE plannedRecipeId = :id")
    suspend fun deleteChecks(id: String)
}
