package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

/** Recipes planned for a date. Nothing done to them changes the recipes they were copied from, or the other way round. */
interface PlannedRecipeRepository {
    /** Those that aren't finished, the next one first. */
    fun observePlannedRecipes(): Flow<List<PlannedRecipe>>

    /** Also a finished one. Emits null when it does not exist or has been deleted. */
    fun observePlannedRecipe(id: String): Flow<PlannedRecipe?>

    /**
     * Copies the recipe with nothing ticked off yet.
     *
     * @return the id of the copy, or null if there is no such recipe or it can't be read.
     */
    suspend fun planRecipe(recipeId: String, size: ChosenSize, plannedFor: Instant): String?

    suspend fun setSize(id: String, size: ChosenSize)

    suspend fun setIngredientChecked(id: String, ingredientId: String, checked: Boolean)

    suspend fun clearChecks(id: String)

    /** Archives it as it is now. */
    suspend fun finish(id: String)

    /** Removes it for good, also from the archive. */
    suspend fun delete(id: String)
}
