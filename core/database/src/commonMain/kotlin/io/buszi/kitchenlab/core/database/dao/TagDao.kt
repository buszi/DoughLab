package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tag")
    fun observeTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tag WHERE builtInKey IS NULL")
    suspend fun ownTags(): List<TagEntity>

    @Upsert
    suspend fun upsertTag(tag: TagEntity)

    @Insert
    suspend fun insertTag(tag: TagEntity)

    @Query("UPDATE tag SET name = :name WHERE id = :tagId AND builtInKey IS NULL")
    suspend fun renameOwnTag(tagId: String, name: String)

    @Query("DELETE FROM tag WHERE id = :tagId AND builtInKey IS NULL")
    suspend fun deleteOwnTag(tagId: String)

    @Transaction
    suspend fun setRecipes(tagId: String, recipeIds: Set<String>) {
        deleteFromRecipes(tagId)
        addToRecipes(tagId, recipeIds)
    }

    @Query("DELETE FROM recipe_tag WHERE tagId = :tagId")
    suspend fun deleteFromRecipes(tagId: String)

    /** Leaves out recipes that have been deleted in the meantime. */
    @Query("INSERT INTO recipe_tag (recipeId, tagId) SELECT recipe.id, tag.id FROM recipe, tag WHERE tag.id = :tagId AND recipe.id IN (:recipeIds)")
    suspend fun addToRecipes(tagId: String, recipeIds: Set<String>)
}
