package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeRecipeRepository(initial: List<SavedRecipe> = emptyList()) : RecipeRepository {
    val recipes = MutableStateFlow(initial)

    override fun observeRecipes(): Flow<List<SavedRecipe>> = recipes
    override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> = recipes.map { all -> all.find { it.id == recipeId } }
    override suspend fun createRecipe(recipe: Recipe, tagIds: Set<String>): String {
        val id = "new ${recipes.value.size}"
        recipes.value = listOf(saved(id, recipe, tagIds)) + recipes.value
        return id
    }

    override suspend fun updateRecipe(recipeId: String, recipe: Recipe, tagIds: Set<String>?) {
        if (recipes.value.none { it.id == recipeId }) throw NoSuchElementException()
        recipes.value = recipes.value.map { if (it.id == recipeId) saved(recipeId, recipe).copy(tags = tagIds?.let(::tags) ?: it.tags) else it }
    }

    override suspend fun deleteRecipe(recipeId: String) {
        recipes.value = recipes.value.filterNot { it.id == recipeId }
    }

    fun setTag(tagId: String, recipeIds: Set<String>) {
        recipes.value = recipes.value.map { saved ->
            val others = saved.tags.filterNot { it.id == tagId }
            saved.copy(tags = if (saved.id in recipeIds) others + tags(setOf(tagId)) else others)
        }
    }

    companion object {
        fun saved(id: String, recipe: Recipe, tagIds: Set<String> = emptySet()) =
            SavedRecipe(id, recipe.title, recipe, Instant.DISTANT_PAST, Instant.DISTANT_PAST, tags(tagIds))

        /** Ids that aren't of built-in tags are used as names too. */
        private fun tags(ids: Set<String>): List<RecipeTag> =
            ids.map { id -> BuiltInTag.fromKey(id)?.let { RecipeTag.BuiltIn(it) } ?: RecipeTag.Own(id, id) }
    }
}
