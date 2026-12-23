package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class DescribeRecipesUseCaseTest {

    @Test
    fun writesEverythingDownAndLeavesOutUnreadableRecipes() = runTest {
        val recipe = Recipe(
            title = "Kasza z dynią",
            servings = 4.0,
            ingredientSections = listOf(
                IngredientSection(
                    ingredients = listOf(
                        RecipeIngredient("a", "Kasza", Quantity.Amount(500.0, unit = RecipeUnit.GRAM), recognize("przepłukana")),
                        RecipeIngredient("b", "Czosnek", Quantity.Amount(4.0, 5.0, RecipeUnit.CLOVE)),
                        RecipeIngredient("c", "Szalotki", Quantity.Amount(1.5, unit = RecipeUnit.NONE)),
                    ),
                ),
                IngredientSection("Do podania", listOf(RecipeIngredient("d", "Tymianek", Quantity.TextOnly("kilka gałązek")))),
            ),
            description = "Danie jednogarnkowe z kaszy.",
            stepSections = listOf(StepSection(steps = listOf(RecipeStep("Upiecz", recognize("Dodaj 200 ml bulionu.")), RecipeStep("", recognize("Podaj."))))),
        )

        val described = DescribeRecipesUseCase(FakeRecipes(listOf(saved("1", recipe), saved("2", null)))).invoke()

        assertEquals(listOf("1"), described.map { it.id })
        assertEquals(
            """
            Title: Kasza z dynią
            Description: Danie jednogarnkowe z kaszy.
            Servings: 4
            Ingredients:
            - Kasza, 500 g, przepłukana
            - Czosnek, 4-5 cloves
            - Szalotki, 1.5
            Do podania:
            - Tymianek, kilka gałązek
            Steps:
            - Upiecz: Dodaj 200 ml bulionu.
            - Podaj.
            """.trimIndent(),
            described.single().text,
        )
    }

    private fun saved(id: String, recipe: Recipe?) =
        SavedRecipe(id, recipe?.title ?: "Unreadable", recipe, Instant.fromEpochSeconds(0), Instant.fromEpochSeconds(0))

    private class FakeRecipes(private val recipes: List<SavedRecipe>) : RecipeRepository {
        override fun observeRecipes(): Flow<List<SavedRecipe>> = flowOf(recipes)
        override fun observeRecipe(recipeId: String): Flow<SavedRecipe?> = flowOf(recipes.find { it.id == recipeId })
        override suspend fun createRecipe(recipe: Recipe, tagIds: Set<String>): String = error("Not needed")
        override suspend fun updateRecipe(recipeId: String, recipe: Recipe, tagIds: Set<String>?) = error("Not needed")
        override suspend fun deleteRecipe(recipeId: String) = error("Not needed")
    }
}
