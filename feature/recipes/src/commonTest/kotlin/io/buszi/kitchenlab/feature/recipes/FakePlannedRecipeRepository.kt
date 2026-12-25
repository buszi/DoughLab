package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakePlannedRecipeRepository(
    private val recipes: FakeRecipeRepository,
    initial: List<PlannedRecipe> = emptyList(),
) : PlannedRecipeRepository {
    val planned = MutableStateFlow(initial)

    override fun observePlannedRecipes(): Flow<List<PlannedRecipe>> =
        planned.map { all -> all.filter { it.finishedAt == null }.sortedBy { it.plannedFor } }

    override fun observeFinishedRecipes(): Flow<List<PlannedRecipe>> =
        planned.map { all -> all.filter { it.finishedAt != null }.sortedByDescending { it.cookedAt } }

    override fun observeLastWithResult(recipeId: String): Flow<PlannedRecipe?> = observeFinishedRecipes().map { finished ->
        finished.firstOrNull { it.recipeId == recipeId && it.result != CookingResult() }
    }

    override fun observePlannedRecipe(id: String): Flow<PlannedRecipe?> = planned.map { all -> all.find { it.id == id } }

    override suspend fun planRecipe(recipeId: String, size: ChosenSize, plannedFor: Instant): String? {
        val recipe = recipes.recipes.value.find { it.id == recipeId }?.recipe ?: return null
        return add(recipeId, recipe, size, plannedFor)
    }

    override suspend fun planAgain(id: String, size: ChosenSize, plannedFor: Instant): String? {
        val copied = planned.value.find { it.id == id } ?: return null
        return add(copied.recipeId, copied.recipe ?: return null, size, plannedFor)
    }

    private fun add(recipeId: String, recipe: Recipe, size: ChosenSize, plannedFor: Instant): String {
        val id = "planned ${planned.value.size}"
        planned.value += PlannedRecipe(id, recipeId, recipe.title, recipe, size, plannedFor, emptySet(), Instant.DISTANT_PAST, finishedAt = null)
        return id
    }

    override suspend fun setSize(id: String, size: ChosenSize) = change(id) { it.copy(size = size) }

    override suspend fun setIngredientChecked(id: String, ingredientId: String, checked: Boolean) = change(id) {
        it.copy(checkedIngredientIds = if (checked) it.checkedIngredientIds + ingredientId else it.checkedIngredientIds - ingredientId)
    }

    override suspend fun clearChecks(id: String) = change(id) { it.copy(checkedIngredientIds = emptySet()) }

    override suspend fun setCookingStep(id: String, step: Int) = change(id) { it.copy(cookingStep = step) }

    override suspend fun finish(id: String) = change(id) { it.copy(finishedAt = Instant.DISTANT_FUTURE) }

    override suspend fun setResult(id: String, result: CookingResult) = change(id) { it.copy(result = result) }

    override suspend fun delete(id: String) {
        planned.value = planned.value.filterNot { it.id == id }
    }

    private fun change(id: String, change: (PlannedRecipe) -> PlannedRecipe) {
        planned.value = planned.value.map { if (it.id == id) change(it) else it }
    }
}
