package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query(
        """
        SELECT photo.*, saved_plan.id AS itemId, saved_plan.sourcePlanId AS sourceId,
            saved_plan.targetBakeEpochMillis AS plannedForEpochMillis, saved_plan.finishedAtEpochMillis AS finishedAtEpochMillis
        FROM photo JOIN saved_plan ON saved_plan.id = photo.bakeId
        ORDER BY photo.sortOrder
        """,
    )
    fun observeOfBakes(): Flow<List<PhotoOfDish>>

    @Query(
        """
        SELECT photo.*, planned_recipe.id AS itemId, planned_recipe.recipeId AS sourceId,
            planned_recipe.plannedForEpochMillis AS plannedForEpochMillis, planned_recipe.finishedAtEpochMillis AS finishedAtEpochMillis
        FROM photo JOIN planned_recipe ON planned_recipe.id = photo.plannedRecipeId
        ORDER BY photo.sortOrder
        """,
    )
    fun observeOfPlannedRecipes(): Flow<List<PhotoOfDish>>

    @Transaction
    suspend fun addToBake(bakeId: String, photoIds: List<String>) = photoIds.forEach { addToBake(bakeId, it) }

    @Transaction
    suspend fun addToPlannedRecipe(plannedRecipeId: String, photoIds: List<String>) = photoIds.forEach { addToPlannedRecipe(plannedRecipeId, it) }

    /** After the others. Does nothing if there is no such bake, or if it has been added before, as after a double tap. */
    @Query(
        """
        INSERT OR IGNORE INTO photo (id, bakeId, plannedRecipeId, sortOrder, isMain, isPicture)
        SELECT :photoId, id, NULL, (SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM photo WHERE bakeId = :bakeId), 0, 0
        FROM saved_plan WHERE id = :bakeId AND targetBakeEpochMillis IS NOT NULL
        """,
    )
    suspend fun addToBake(bakeId: String, photoId: String)

    /** Like [addToBake]. */
    @Query(
        """
        INSERT OR IGNORE INTO photo (id, bakeId, plannedRecipeId, sortOrder, isMain, isPicture)
        SELECT :photoId, NULL, id, (SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM photo WHERE plannedRecipeId = :plannedRecipeId), 0, 0
        FROM planned_recipe WHERE id = :plannedRecipeId
        """,
    )
    suspend fun addToPlannedRecipe(plannedRecipeId: String, photoId: String)

    /** Instead of any other photo of the same item. */
    @Query(
        """
        UPDATE photo SET isMain = (id = :photoId)
        WHERE bakeId = (SELECT bakeId FROM photo WHERE id = :photoId)
            OR plannedRecipeId = (SELECT plannedRecipeId FROM photo WHERE id = :photoId)
        """,
    )
    suspend fun setMain(photoId: String)

    /** Instead of any other photo of what was made from the same plan or recipe. Does nothing if a bake doesn't know its plan. */
    @Query(
        """
        UPDATE photo SET isPicture = (id = :photoId)
        WHERE bakeId IN (
            SELECT id FROM saved_plan WHERE sourcePlanId =
                (SELECT sourcePlanId FROM saved_plan WHERE id = (SELECT bakeId FROM photo WHERE id = :photoId))
        ) OR plannedRecipeId IN (
            SELECT id FROM planned_recipe WHERE recipeId =
                (SELECT recipeId FROM planned_recipe WHERE id = (SELECT plannedRecipeId FROM photo WHERE id = :photoId))
        )
        """,
    )
    suspend fun setPicture(photoId: String)

    @Query("SELECT id FROM photo")
    suspend fun ids(): List<String>

    /** @param itemId of a bake or a planned recipe. */
    @Query("SELECT id FROM photo WHERE bakeId = :itemId OR plannedRecipeId = :itemId")
    suspend fun idsOf(itemId: String): List<String>

    @Query("DELETE FROM photo WHERE id = :photoId")
    suspend fun delete(photoId: String)

    /** Unless the server knows it: the deletion would be sent there, though only the file is missing. */
    @Query("DELETE FROM photo WHERE id = :photoId AND id NOT IN (SELECT itemId FROM sync_state WHERE kind = 'photo')")
    suspend fun deleteIfNotSynced(photoId: String)

    /** Does nothing if the bake or planned recipe isn't there. */
    @Transaction
    suspend fun saveIfOwned(photo: PhotoEntity) {
        if (hasOwner(photo.bakeId, photo.plannedRecipeId)) upsert(photo)
    }

    @Query("SELECT EXISTS (SELECT 1 FROM saved_plan WHERE id = :bakeId) OR EXISTS (SELECT 1 FROM planned_recipe WHERE id = :plannedRecipeId)")
    suspend fun hasOwner(bakeId: String?, plannedRecipeId: String?): Boolean

    @Upsert
    suspend fun upsert(photo: PhotoEntity)
}
