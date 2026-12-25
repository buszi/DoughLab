package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.PhotoDao
import io.buszi.kitchenlab.core.database.dao.PlannedRecipeDao
import io.buszi.kitchenlab.core.database.dao.RecipeDao
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [PlannedRecipeRepository::class])
internal class RoomPlannedRecipeRepository(
    private val dao: PlannedRecipeDao,
    private val recipeDao: RecipeDao,
    private val photoDao: PhotoDao,
    private val photoFiles: PhotoFiles,
    private val clock: Clock,
) : PlannedRecipeRepository {

    override fun observePlannedRecipes(): Flow<List<PlannedRecipe>> =
        dao.observePlanned().map { planned -> planned.map { it.toPlannedRecipe() } }

    override fun observeFinishedRecipes(): Flow<List<PlannedRecipe>> =
        dao.observeFinished().map { finished -> finished.map { it.toPlannedRecipe() } }

    override fun observeLastWithResult(recipeId: String): Flow<PlannedRecipe?> =
        dao.observeLastWithResult(recipeId).map { it?.toPlannedRecipe() }

    override fun observePlannedRecipe(id: String): Flow<PlannedRecipe?> = dao.observe(id).map { it?.toPlannedRecipe() }

    override suspend fun planRecipe(recipeId: String, size: ChosenSize, plannedFor: Instant): String? {
        val recipe = recipeDao.observeRecipe(recipeId).first()?.recipe ?: return null
        return insert(recipeId, recipe.title, recipe.contentJson, size, plannedFor)
    }

    override suspend fun planAgain(id: String, size: ChosenSize, plannedFor: Instant): String? {
        val planned = dao.observe(id).first()?.planned ?: return null
        return insert(planned.recipeId, planned.title, planned.contentJson, size, plannedFor)
    }

    private suspend fun insert(recipeId: String, title: String, contentJson: String, size: ChosenSize, plannedFor: Instant): String? {
        if (RecipeJson.decode(contentJson) == null) return null
        val id = Uuid.random().toString()
        dao.insert(
            PlannedRecipeEntity(
                id = id,
                recipeId = recipeId,
                title = title,
                contentJson = contentJson,
                sizeJson = ChosenSizeJson.encode(size),
                plannedForEpochMillis = plannedFor.toEpochMilliseconds(),
                createdAtEpochMillis = clock.now().toEpochMilliseconds(),
            ),
        )
        return id
    }

    override suspend fun setSize(id: String, size: ChosenSize) = dao.setSize(id, ChosenSizeJson.encode(size))

    override suspend fun setIngredientChecked(id: String, ingredientId: String, checked: Boolean) =
        if (checked) dao.addCheck(PlannedRecipeCheckEntity(id, ingredientId)) else dao.deleteCheck(id, ingredientId)

    override suspend fun clearChecks(id: String) = dao.deleteChecks(id)

    override suspend fun setCookingStep(id: String, step: Int) = dao.setCookingStep(id, step)

    override suspend fun finish(id: String) = dao.finish(id, clock.now().toEpochMilliseconds())

    override suspend fun setResult(id: String, result: CookingResult) = dao.setResult(id, result.rating, result.note.trim())

    override suspend fun delete(id: String) {
        val photoIds = photoDao.idsOf(id)
        dao.delete(id)
        photoFiles.delete(photoIds)
    }

    private fun PlannedRecipeWithChecks.toPlannedRecipe(): PlannedRecipe {
        val size = ChosenSizeJson.decode(planned.sizeJson)
        val recipe = RecipeJson.decode(planned.contentJson)
        return PlannedRecipe(
            id = planned.id,
            recipeId = planned.recipeId,
            title = planned.title,
            // In the original size, the amounts would look right and be wrong.
            recipe = recipe.takeIf { size != null },
            size = size ?: ChosenSize(),
            plannedFor = Instant.fromEpochMilliseconds(planned.plannedForEpochMillis),
            checkedIngredientIds = checks.map { it.ingredientId }.toSet() intersect recipe?.ingredients.orEmpty().map { it.id }.toSet(),
            createdAt = Instant.fromEpochMilliseconds(planned.createdAtEpochMillis),
            finishedAt = planned.finishedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
            result = CookingResult(planned.rating, planned.note),
            cookingStep = planned.cookingStep,
        )
    }
}
