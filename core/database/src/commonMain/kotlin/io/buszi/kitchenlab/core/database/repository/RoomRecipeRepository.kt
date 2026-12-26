package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.RecipeDao
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.RecipeWithTags
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.TrashBin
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
    private val trash: TrashBin,
    private val clock: Clock,
) : RecipeRepository {

    override fun observeRecipes(): Flow<List<SavedRecipe>> =
        dao.observeRecipes().map { recipes -> recipes.map { it.toSavedRecipe() } }

    override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> =
        dao.observeRecipe(recipeId).map { it?.toSavedRecipe() }

    override suspend fun createRecipe(recipe: Recipe, tagIds: Set<String>): String {
        val id = Uuid.random().toString()
        val now = clock.now().toEpochMilliseconds()
        dao.createRecipe(RecipeEntity(id, recipe.title, RecipeJson.encode(recipe), createdAtEpochMillis = now, updatedAtEpochMillis = now), tagIds)
        return id
    }

    override suspend fun updateRecipe(recipeId: String, recipe: Recipe, tagIds: Set<String>?) {
        val changed = dao.updateRecipe(recipeId, recipe.title, RecipeJson.encode(recipe), clock.now().toEpochMilliseconds(), tagIds)
        if (changed == 0) throw NoSuchElementException("No recipe has the id $recipeId")
    }

    override suspend fun deleteRecipe(recipeId: String) = trash.move(SyncKind.RECIPE, recipeId)

    private fun RecipeWithTags.toSavedRecipe() = SavedRecipe(
        id = recipe.id,
        title = recipe.title,
        recipe = RecipeJson.decode(recipe.contentJson),
        createdAt = Instant.fromEpochMilliseconds(recipe.createdAtEpochMillis),
        updatedAt = Instant.fromEpochMilliseconds(recipe.updatedAtEpochMillis),
        tags = tags.toRecipeTags(),
    )
}
