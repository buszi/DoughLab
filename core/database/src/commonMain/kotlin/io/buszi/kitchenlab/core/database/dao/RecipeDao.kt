package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.RecipeWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Transaction
    @Query("SELECT * FROM recipe ORDER BY updatedAtEpochMillis DESC")
    fun observeRecipes(): Flow<List<RecipeWithTags>>

    @Transaction
    @Query("SELECT * FROM recipe WHERE id = :recipeId")
    fun observeRecipe(recipeId: String): Flow<RecipeWithTags?>

    @Transaction
    suspend fun createRecipe(recipe: RecipeEntity, tagIds: Set<String>) {
        insertRecipe(recipe)
        addTags(recipe.id, tagIds)
    }

    /**
     * @param tagIds null to leave the tags as they are.
     * @return how many recipes have changed: 0 if there is none with this id.
     */
    @Transaction
    suspend fun updateRecipe(recipeId: String, title: String, contentJson: String, updatedAt: Long, tagIds: Set<String>?): Int {
        val changed = updateContent(recipeId, title, contentJson, updatedAt)
        if (changed > 0 && tagIds != null) {
            deleteTags(recipeId)
            addTags(recipeId, tagIds)
        }
        return changed
    }

    /** Inserts or updates the recipe and replaces its tags. */
    @Transaction
    suspend fun saveRecipe(recipe: RecipeEntity, tagIds: Set<String>) {
        upsertRecipe(recipe)
        deleteTags(recipe.id)
        addTags(recipe.id, tagIds)
    }

    @Upsert
    suspend fun upsertRecipe(recipe: RecipeEntity)

    @Insert
    suspend fun insertRecipe(recipe: RecipeEntity)

    @Query("UPDATE recipe SET title = :title, contentJson = :contentJson, updatedAtEpochMillis = :updatedAt WHERE id = :recipeId")
    suspend fun updateContent(recipeId: String, title: String, contentJson: String, updatedAt: Long): Int

    @Query("DELETE FROM recipe WHERE id = :recipeId")
    suspend fun deleteRecipe(recipeId: String)

    @Query("DELETE FROM recipe_tag WHERE recipeId = :recipeId")
    suspend fun deleteTags(recipeId: String)

    /** Leaves out tags that have been deleted in the meantime. */
    @Query("INSERT INTO recipe_tag (recipeId, tagId) SELECT :recipeId, id FROM tag WHERE id IN (:tagIds)")
    suspend fun addTags(recipeId: String, tagIds: Set<String>)
}
