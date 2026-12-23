package io.buszi.kitchenlab.core.database

import android.database.sqlite.SQLiteDatabase
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class PlannedRecipeRepositoryTest : DatabaseTest() {

    private val recipes get() = app.koin.get<RecipeRepository>()
    private val repository get() = app.koin.get<PlannedRecipeRepository>()
    private val recipe = SampleRecipe.recipe
    private val size = ChosenSize(800.0, "barley", RecipeUnit.GRAM)
    private val saturday = clock.now + 2.days

    private suspend fun plan(recipeId: String) = assertNotNull(repository.planRecipe(recipeId, size, saturday))
    private suspend fun planned(id: String): PlannedRecipe = assertNotNull(repository.observePlannedRecipe(id).first())
    private suspend fun listed() = repository.observePlannedRecipes().first().map { it.id }

    @Test
    fun aPlannedRecipeIsReadBackAfterReopening() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val id = plan(recipeId)
        stop()
        start()
        val expected = PlannedRecipe(id, recipeId, recipe.title, recipe, size, saturday, emptySet(), createdAt = clock.now, finishedAt = null)
        assertEquals(expected, planned(id))
        assertEquals(listOf(id), listed())
    }

    @Test
    fun theNextOneComesFirst() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val later = plan(recipeId)
        val sooner = assertNotNull(repository.planRecipe(recipeId, ChosenSize(), saturday - 1.hours))
        assertEquals(listOf(sooner, later), listed())
        assertEquals(ChosenSize(), planned(sooner).size)
    }

    @Test
    fun changingOrDeletingTheRecipeLeavesThePlannedOneAlone() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val id = plan(recipeId)
        repository.setIngredientChecked(id, "sage", true)
        val before = planned(id)
        recipes.updateRecipe(recipeId, recipe.copy(title = "Renamed", servings = 2.0))
        assertEquals(before, planned(id))
        recipes.deleteRecipe(recipeId)
        assertEquals(before, planned(id))
    }

    @Test
    fun ticksAndSizeBelongToOnePlannedRecipe() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val saved = recipes.observeRecipe(recipeId).first()
        val id = plan(recipeId)
        val other = plan(recipeId)
        // Twice, as after a double tap.
        repeat(2) { repository.setIngredientChecked(id, "barley", true) }
        repository.setIngredientChecked(id, "sage", true)
        repository.setIngredientChecked(id, "garlic", true)
        repository.setIngredientChecked(id, "garlic", false)
        repository.setSize(id, ChosenSize(12.0))
        assertEquals(setOf("barley", "sage") to ChosenSize(12.0), planned(id).let { it.checkedIngredientIds to it.size })
        assertEquals(emptySet<String>() to size, planned(other).let { it.checkedIngredientIds to it.size })
        assertEquals(saved, recipes.observeRecipe(recipeId).first())

        repository.clearChecks(id)
        assertEquals(emptySet(), planned(id).checkedIngredientIds)
    }

    @Test
    fun aFinishedOneIsKeptButNoLongerListed() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val id = plan(recipeId)
        val other = plan(recipeId)
        repository.setIngredientChecked(id, "barley", true)
        val before = planned(id)
        clock.now += 3.days
        val finishedAt = clock.now
        repository.finish(id)
        clock.now += 1.hours
        repository.finish(id)
        assertEquals(listOf(other), listed())
        assertEquals(before.copy(finishedAt = finishedAt), planned(id))
    }

    @Test
    fun deletingOneRemovesItsTicksAndKeepsTheOthers() = runBlocking<Unit> {
        val recipeId = recipes.createRecipe(recipe)
        val deleted = plan(recipeId)
        val kept = plan(recipeId)
        for (id in listOf(deleted, kept)) repository.setIngredientChecked(id, "barley", true)
        repository.delete(deleted)
        assertNull(repository.observePlannedRecipe(deleted).first())
        assertEquals(1L, rowCount("planned_recipe_check"))
        assertEquals(setOf("barley"), planned(kept).checkedIngredientIds)
        assertNotNull(recipes.observeRecipe(recipeId).first())
    }

    @Test
    fun onlyAReadableRecipeCanBePlanned() = runBlocking {
        assertNull(repository.planRecipe("missing", size, saturday))
        val recipeId = recipes.createRecipe(recipe)
        val wrongContent = plan(recipeId)
        val wrongSize = plan(recipeId)
        stop()
        openFile(SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("UPDATE recipe SET contentJson = '{'")
            it.execSQL("UPDATE planned_recipe SET contentJson = '{' WHERE id = '$wrongContent'")
            it.execSQL("UPDATE planned_recipe SET sizeJson = '{' WHERE id = '$wrongSize'")
        }
        start()
        assertNull(repository.planRecipe(recipeId, size, saturday))
        for (id in listOf(wrongContent, wrongSize)) assertEquals(recipe.title to null, planned(id).let { it.title to it.recipe })
        assertEquals(2, listed().size)
    }
}
