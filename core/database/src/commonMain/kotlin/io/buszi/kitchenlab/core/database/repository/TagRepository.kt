package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import kotlinx.coroutines.flow.Flow

/**
 * The tags recipes can have. Which ones a recipe has is in [SavedRecipe.tags].
 *
 * Names are the same if they differ only in case, diacritics or spaces. Those of built-in tags depend on the language, so
 * callers pass them in as the user sees them.
 */
interface TagRepository {
    /** Built-in tags in their own order, then the user's by name. */
    fun observeTags(): Flow<List<RecipeTag>>

    /** Adds a tag of the user's own, or returns the one that already has this name. */
    suspend fun addTag(name: String, builtInNames: Map<BuiltInTag, String>): RecipeTag

    /** Renames a tag of the user's own on all recipes. Returns false and changes nothing if another tag has this name. */
    suspend fun renameTag(tagId: String, name: String, builtInNames: Map<BuiltInTag, String>): Boolean

    /** Deletes a tag of the user's own. The recipes stay. Built-in tags can't be deleted. */
    suspend fun deleteTag(tagId: String)

    /** Gives the tag to exactly these recipes and takes it from all others. Doesn't count as a change of the recipes. */
    suspend fun setRecipes(tagId: String, recipeIds: Set<String>)
}
