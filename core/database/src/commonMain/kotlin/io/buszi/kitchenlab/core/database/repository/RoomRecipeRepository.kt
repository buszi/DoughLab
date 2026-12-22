package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.RecipeDao
import io.buszi.kitchenlab.core.database.entity.RecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.RecipeWithChecks
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [RecipeRepository::class])
internal class RoomRecipeRepository(
    private val dao: RecipeDao,
    private val clock: Clock,
) : RecipeRepository {

    override fun observeRecipes(): Flow<List<SavedRecipe>> =
        dao.observeRecipes().map { recipes -> recipes.map { it.toSavedRecipe() } }

    override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> =
        dao.observeRecipe(recipeId).map { it?.toSavedRecipe() }

    override suspend fun createRecipe(recipe: Recipe): String {
        val id = Uuid.random().toString()
        val now = clock.now().toEpochMilliseconds()
        dao.insertRecipe(RecipeEntity(id, recipe.title, RecipeJson.encode(recipe), createdAtEpochMillis = now, updatedAtEpochMillis = now))
        return id
    }

    override suspend fun updateRecipe(recipeId: String, recipe: Recipe) {
        val changed = dao.updateRecipe(recipeId, recipe.title, RecipeJson.encode(recipe), clock.now().toEpochMilliseconds())
        if (changed == 0) throw NoSuchElementException("No recipe has the id $recipeId")
    }

    override suspend fun deleteRecipe(recipeId: String) = dao.deleteRecipe(recipeId)

    override suspend fun setIngredientChecked(recipeId: String, ingredientId: String, checked: Boolean) =
        if (checked) dao.addCheck(RecipeCheckEntity(recipeId, ingredientId)) else dao.deleteCheck(recipeId, ingredientId)

    override suspend fun clearChecks(recipeId: String) = dao.deleteChecks(recipeId)

    private fun RecipeWithChecks.toSavedRecipe(): SavedRecipe {
        val content = RecipeJson.decode(recipe.contentJson)
        val ingredientIds = content?.ingredients.orEmpty().map { it.id }.toSet()
        return SavedRecipe(
            id = recipe.id,
            title = recipe.title,
            recipe = content,
            // Ticks of ingredients removed from the recipe are left in the table.
            checkedIngredientIds = checks.map { it.ingredientId }.toSet() intersect ingredientIds,
            createdAt = Instant.fromEpochMilliseconds(recipe.createdAtEpochMillis),
            updatedAt = Instant.fromEpochMilliseconds(recipe.updatedAtEpochMillis),
        )
    }
}
