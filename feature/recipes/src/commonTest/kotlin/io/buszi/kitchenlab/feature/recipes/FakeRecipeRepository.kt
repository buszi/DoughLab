package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeRecipeRepository(initial: List<SavedRecipe>) : RecipeRepository {
    val recipes = MutableStateFlow(initial)

    override fun observeRecipes(): Flow<List<SavedRecipe>> = recipes
    override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> = recipes.map { all -> all.find { it.id == recipeId } }
    override suspend fun createRecipe(recipe: Recipe): String = error("Not used")
    override suspend fun updateRecipe(recipeId: String, recipe: Recipe) = error("Not used")
    override suspend fun deleteRecipe(recipeId: String) = error("Not used")
    override suspend fun setIngredientChecked(recipeId: String, ingredientId: String, checked: Boolean) = error("Not used")
    override suspend fun clearChecks(recipeId: String) = error("Not used")
}
