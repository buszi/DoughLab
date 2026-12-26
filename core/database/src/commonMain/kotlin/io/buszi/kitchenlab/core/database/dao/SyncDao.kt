package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import io.buszi.kitchenlab.core.database.entity.RecipeWithTags
import io.buszi.kitchenlab.core.database.entity.SyncPhotoEntity
import io.buszi.kitchenlab.core.database.entity.SyncServerEntity
import io.buszi.kitchenlab.core.database.entity.SyncStateEntity
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import io.buszi.kitchenlab.core.database.sync.DatabaseSnapshot

@Dao
interface SyncDao {
    /** Everything that is synced, as it was at one moment. */
    @Transaction
    suspend fun snapshot() = DatabaseSnapshot(plans(), toppingSets(), recipes(), plannedRecipes(), ownTags(), photos())

    @Transaction
    @Query("SELECT * FROM saved_plan")
    suspend fun plans(): List<PlanWithIngredients>

    @Query("SELECT * FROM topping_set")
    suspend fun toppingSets(): List<ToppingSetEntity>

    @Transaction
    @Query("SELECT * FROM recipe")
    suspend fun recipes(): List<RecipeWithTags>

    @Transaction
    @Query("SELECT * FROM planned_recipe")
    suspend fun plannedRecipes(): List<PlannedRecipeWithChecks>

    @Query("SELECT * FROM tag WHERE builtInKey IS NULL")
    suspend fun ownTags(): List<TagEntity>

    @Query("SELECT * FROM photo")
    suspend fun photos(): List<PhotoEntity>

    @Transaction
    @Query("SELECT * FROM saved_plan WHERE id = :id")
    suspend fun plan(id: String): PlanWithIngredients?

    @Query("SELECT * FROM topping_set WHERE id = :id")
    suspend fun toppingSet(id: String): ToppingSetEntity?

    @Transaction
    @Query("SELECT * FROM recipe WHERE id = :id")
    suspend fun recipe(id: String): RecipeWithTags?

    @Transaction
    @Query("SELECT * FROM planned_recipe WHERE id = :id")
    suspend fun plannedRecipe(id: String): PlannedRecipeWithChecks?

    @Query("SELECT * FROM tag WHERE id = :id AND builtInKey IS NULL")
    suspend fun ownTag(id: String): TagEntity?

    @Query("SELECT * FROM photo WHERE id = :id")
    suspend fun photo(id: String): PhotoEntity?

    /** @param itemId of a bake or a planned recipe. */
    @Query("SELECT * FROM photo WHERE bakeId = :itemId OR plannedRecipeId = :itemId ORDER BY sortOrder")
    suspend fun photosOf(itemId: String): List<PhotoEntity>

    /** Of a plan, bake or planned recipe. */
    @Query("SELECT title FROM saved_plan WHERE id = :id UNION ALL SELECT title FROM planned_recipe WHERE id = :id LIMIT 1")
    suspend fun titleOf(id: String): String?

    @Query("SELECT * FROM sync_state")
    suspend fun states(): List<SyncStateEntity>

    @Query("SELECT * FROM sync_server")
    suspend fun server(): SyncServerEntity?

    @Upsert
    suspend fun saveServer(server: SyncServerEntity)

    @Transaction
    suspend fun saveSynced(synced: List<SyncStateEntity>, deleted: List<SyncStateEntity>, latestRevision: Long) {
        saveStates(synced)
        for (state in deleted) deleteState(state.kind, state.itemId)
        setLatestRevision(latestRevision)
    }

    @Transaction
    suspend fun startOver(server: SyncServerEntity) {
        deleteStates()
        deletePhotosOnServer()
        saveServer(server)
    }

    @Upsert
    suspend fun saveStates(states: List<SyncStateEntity>)

    @Query("DELETE FROM sync_state WHERE kind = :kind AND itemId = :itemId")
    suspend fun deleteState(kind: String, itemId: String)

    @Query("DELETE FROM sync_state")
    suspend fun deleteStates()

    @Query("UPDATE sync_server SET pulledRevision = :revision")
    suspend fun setPulledRevision(revision: Long)

    @Query("UPDATE sync_server SET latestRevision = :revision")
    suspend fun setLatestRevision(revision: Long)

    @Query("SELECT photoId FROM sync_photo")
    suspend fun photoIdsOnServer(): List<String>

    @Transaction
    suspend fun setPhotosOnServer(photos: List<SyncPhotoEntity>) {
        deletePhotosOnServer()
        savePhotosOnServer(photos)
    }

    @Upsert
    suspend fun savePhotosOnServer(photos: List<SyncPhotoEntity>)

    @Query("DELETE FROM sync_photo")
    suspend fun deletePhotosOnServer()
}
