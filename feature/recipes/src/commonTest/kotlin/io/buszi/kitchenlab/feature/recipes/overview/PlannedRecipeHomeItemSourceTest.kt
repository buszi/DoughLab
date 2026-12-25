package io.buszi.kitchenlab.feature.recipes.overview

import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.feature.recipes.FakePhotoRepository
import io.buszi.kitchenlab.feature.recipes.FakePlannedRecipeRepository
import io.buszi.kitchenlab.feature.recipes.FakeRecipeRepository
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.look
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class PlannedRecipeHomeItemSourceTest {

    private val dinner = Instant.parse("2026-12-26T18:00:00Z")
    private val barley = RecipeIngredient("barley", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    private val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley, barley.copy(id = "squash")))))
    private val soup = SavedRecipe("recipe", "Soup", recipe, Instant.DISTANT_PAST, Instant.DISTANT_PAST, listOf(RecipeTag.BuiltIn(BuiltInTag.SOUP)))
    private val planned = PlannedRecipe("1", "recipe", "Soup", recipe, ChosenSize(8.0), dinner, setOf("squash"), Instant.DISTANT_PAST, finishedAt = null)

    private val photos = FakePhotoRepository().apply { sourcePictures.value = mapOf("recipe" to "a.jpg") }

    @Test
    fun listsPlannedRecipesWithTheLookOfTheirRecipe() = runTest {
        val recipes = FakeRecipeRepository(listOf(soup))
        val unreadable = planned.copy(id = "2", recipeId = "deleted", recipe = null, checkedIngredientIds = emptySet())
        val items = PlannedRecipeHomeItemSource(FakePlannedRecipeRepository(recipes, listOf(planned, unreadable)), recipes, photos).observeItems().first()

        items.first().run {
            assertEquals(dinner, at)
            assertEquals(dinner, startsAt)
            assertEquals(1 to 2, checkedCount to ingredientCount)
            assertEquals(PlannedRecipeRoute("1"), route)
            assertEquals(PlannedRecipeLook(BuiltInTag.SOUP.look!!), look)
            assertEquals("a.jpg", photoPath)
        }
        items.last().run {
            assertEquals(0, ingredientCount)
            assertEquals(PlannedRecipeRoute("2"), route)
            assertEquals(PlannedRecipeLook(RecipeLook()), look)
            assertEquals(null, photoPath)
        }
    }

    @Test
    fun givesTheShoppingListInThePlannedSizeAndTicksIt() = runTest {
        val recipes = FakeRecipeRepository(listOf(soup))
        val repository = FakePlannedRecipeRepository(recipes, listOf(planned.copy(size = ChosenSize(16.0)), planned.copy(id = "2", recipe = null)))
        val source = PlannedRecipeHomeItemSource(repository, recipes, photos)
        val shopping = source.observeShopping().first().single()

        assertEquals(listOf("barley" to false, "squash" to true), shopping.ingredients.map { it.id to it.isChecked })
        assertEquals("a.jpg", shopping.photoPath)
        val texts = shopping.ingredients.first().texts as RecipeIngredientTexts
        assertEquals(1000.0, (texts.ingredient.quantity as Quantity.Amount).from)

        source.setIngredientChecked("1", "barley", isChecked = true)
        assertEquals(setOf("barley", "squash"), repository.planned.value.first().checkedIngredientIds)
    }
}
