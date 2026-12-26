package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

/** Recipes planned for a date. Nothing done to them changes the recipes they were copied from, or the other way round. */
interface PlannedRecipeRepository {
    /** Those that aren't finished, the next one first. */
    fun observePlannedRecipes(): Flow<List<PlannedRecipe>>

    /** The archive, the latest first: by the planned time, or by the time of finishing if that was earlier. */
    fun observeFinishedRecipes(): Flow<List<PlannedRecipe>>

    /** The latest finished copy of the recipe that has a rating or a note. Emits null when there is none. */
    fun observeLastWithResult(recipeId: String): Flow<PlannedRecipe?>

    /** Also a finished one. Emits null when it does not exist or has been deleted. */
    fun observePlannedRecipe(id: String): Flow<PlannedRecipe?>

    /**
     * Copies the recipe with nothing ticked off yet.
     *
     * @return the id of the copy, or null if there is no such recipe or it can't be read.
     */
    suspend fun planRecipe(recipeId: String, size: ChosenSize, plannedFor: Instant): String?

    /**
     * Copies a planned recipe as it was made then, also if its recipe was changed or deleted since. The copy belongs to
     * the same recipe and has nothing ticked off, no result and no photos.
     *
     * @return the id of the copy, or null if there is no such planned recipe or it can't be read.
     */
    suspend fun planAgain(id: String, size: ChosenSize, plannedFor: Instant): String?

    suspend fun setSize(id: String, size: ChosenSize)

    suspend fun setIngredientChecked(id: String, ingredientId: String, checked: Boolean)

    suspend fun clearChecks(id: String)

    /** @param step index of the step shown while cooking, counted through all sections. */
    suspend fun setCookingStep(id: String, step: Int)

    /** Archives it as it is now. */
    suspend fun finish(id: String)

    /** Replaces the whole result, of a finished one or not. */
    suspend fun setResult(id: String, result: CookingResult)

    /** Moves it to the trash, also from the archive. */
    suspend fun delete(id: String)
}
