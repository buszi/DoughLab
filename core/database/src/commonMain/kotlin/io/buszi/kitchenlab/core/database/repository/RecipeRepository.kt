package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlinx.coroutines.flow.Flow

/** The user's recipes. Save them unscaled, never the result of [Recipe.scaled]. */
interface RecipeRepository {
    /** Most recently updated first. */
    fun observeRecipes(): Flow<List<SavedRecipe>>

    /** Emits null when the recipe does not exist or has been deleted. */
    fun observeRecipe(recipeId: String): Flow<SavedRecipe?>

    /** Saves a new recipe and returns its id. */
    suspend fun createRecipe(recipe: Recipe): String

    /**
     * Replaces the recipe. Ingredients that keep their id stay ticked.
     *
     * @throws NoSuchElementException if it does not exist, so that what the user typed isn't lost unnoticed.
     */
    suspend fun updateRecipe(recipeId: String, recipe: Recipe)

    suspend fun deleteRecipe(recipeId: String)

    suspend fun setIngredientChecked(recipeId: String, ingredientId: String, checked: Boolean)

    suspend fun clearChecks(recipeId: String)
}
