package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipe ORDER BY updatedAtEpochMillis DESC")
    fun observeRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipe WHERE id = :recipeId")
    fun observeRecipe(recipeId: String): Flow<RecipeEntity?>

    @Insert
    suspend fun insertRecipe(recipe: RecipeEntity)

    /** @return how many recipes have changed: 0 if there is none with this id. */
    @Query("UPDATE recipe SET title = :title, contentJson = :contentJson, updatedAtEpochMillis = :updatedAt WHERE id = :recipeId")
    suspend fun updateRecipe(recipeId: String, title: String, contentJson: String, updatedAt: Long): Int

    @Query("DELETE FROM recipe WHERE id = :recipeId")
    suspend fun deleteRecipe(recipeId: String)
}
