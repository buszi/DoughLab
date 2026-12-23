package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlinx.coroutines.flow.Flow

/** The user's recipes. Save them unscaled, never the result of [Recipe.scaled]. */
interface RecipeRepository {
    /** Most recently updated first. */
    fun observeRecipes(): Flow<List<SavedRecipe>>

    /** Emits null when the recipe does not exist or has been deleted. */
    fun observeRecipe(recipeId: String): Flow<SavedRecipe?>

    /** Saves a new recipe with its tags and returns its id. Tags that no longer exist are left out. */
    suspend fun createRecipe(recipe: Recipe, tagIds: Set<String> = emptySet()): String

    /**
     * Replaces the recipe. Copies planned from it earlier stay as they are.
     *
     * @param tagIds all tags it should have, or null to leave them as they are.
     * @throws NoSuchElementException if it does not exist, so that what the user typed isn't lost unnoticed.
     */
    suspend fun updateRecipe(recipeId: String, recipe: Recipe, tagIds: Set<String>? = null)

    /** Copies planned from it stay. */
    suspend fun deleteRecipe(recipeId: String)
}
