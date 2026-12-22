package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeRecipeRepository(initial: List<SavedRecipe> = emptyList()) : RecipeRepository {
    val recipes = MutableStateFlow(initial)

    override fun observeRecipes(): Flow<List<SavedRecipe>> = recipes
    override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> = recipes.map { all -> all.find { it.id == recipeId } }
    override suspend fun createRecipe(recipe: Recipe): String {
        val id = "new ${recipes.value.size}"
        recipes.value = listOf(saved(id, recipe)) + recipes.value
        return id
    }

    override suspend fun updateRecipe(recipeId: String, recipe: Recipe) {
        if (recipes.value.none { it.id == recipeId }) throw NoSuchElementException()
        recipes.value = recipes.value.map { if (it.id == recipeId) saved(recipeId, recipe) else it }
    }

    override suspend fun deleteRecipe(recipeId: String) {
        recipes.value = recipes.value.filterNot { it.id == recipeId }
    }

    override suspend fun setIngredientChecked(recipeId: String, ingredientId: String, checked: Boolean) = editTicks(recipeId) { if (checked) it + ingredientId else it - ingredientId }
    override suspend fun clearChecks(recipeId: String) = editTicks(recipeId) { emptySet() }

    private fun editTicks(recipeId: String, edit: (Set<String>) -> Set<String>) {
        recipes.value = recipes.value.map { if (it.id == recipeId) it.copy(checkedIngredientIds = edit(it.checkedIngredientIds)) else it }
    }

    companion object {
        fun saved(id: String, recipe: Recipe) = SavedRecipe(id, recipe.title, recipe, emptySet(), Instant.DISTANT_PAST, Instant.DISTANT_PAST)
    }
}
