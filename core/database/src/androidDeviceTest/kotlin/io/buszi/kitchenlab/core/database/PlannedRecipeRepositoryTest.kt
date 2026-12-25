package io.buszi.kitchenlab.core.database

import android.database.sqlite.SQLiteDatabase
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.model.result.CookingResult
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
    fun theCookingStepBelongsToOnePlannedRecipeAndSurvivesReopening() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val id = plan(recipeId)
        val other = plan(recipeId)
        assertEquals(0, planned(id).cookingStep)
        repository.setCookingStep(id, 2)
        stop()
        start()
        assertEquals(2 to 0, planned(id).cookingStep to planned(other).cookingStep)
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
        assertEquals(listOf(planned(id)), repository.observeFinishedRecipes().first())
        repository.delete(id)
        assertEquals(emptyList(), repository.observeFinishedRecipes().first())
    }

    @Test
    fun theArchiveStartsWithTheLatest() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val now = clock.now
        val (finishedLate, finishedEarly, onTime) = listOf(1, 9, 2).map { assertNotNull(repository.planRecipe(recipeId, size, now + it.days)) }
        clock.now = now + 3.days
        repository.finish(finishedEarly)
        repository.finish(onTime)
        clock.now = now + 5.days
        repository.finish(finishedLate)
        assertEquals(listOf(finishedEarly, onTime, finishedLate), repository.observeFinishedRecipes().first().map { it.id })
    }

    @Test
    fun theLastResultComesFromTheLatestFinishedOneThatHasOne() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val other = plan(recipes.createRecipe(recipe))
        val now = clock.now
        val (first, second, third, active) = List(4) { assertNotNull(repository.planRecipe(recipeId, size, now + (it + 1).days)) }
        clock.now = now + 9.days
        for (id in listOf(first, second, third, other)) repository.finish(id)
        suspend fun last() = repository.observeLastWithResult(recipeId).first()

        repository.setResult(other, CookingResult(1))
        repository.setResult(active, CookingResult(1))
        assertNull(last())
        repository.setResult(first, CookingResult(note = "  More sage\n"))
        assertEquals(planned(first), last())
        assertEquals(CookingResult(note = "More sage"), last()?.result)
        repository.setResult(second, CookingResult(rating = 4))
        assertEquals(second to CookingResult(rating = 4), last()?.let { it.id to it.result })
        repository.setResult(second, CookingResult(note = " "))
        // The recipe isn't needed for it.
        recipes.deleteRecipe(recipeId)
        assertEquals(first, last()?.id)
        repository.delete(first)
        assertNull(last())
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
    fun aFinishedOneIsPlannedAgainAsItWasThen() = runBlocking {
        val recipeId = recipes.createRecipe(recipe)
        val id = plan(recipeId)
        repository.setIngredientChecked(id, "barley", true)
        repository.setCookingStep(id, 2)
        repository.setResult(id, CookingResult(4, "More sage"))
        repository.finish(id)
        val finished = planned(id)
        recipes.updateRecipe(recipeId, recipe.copy(title = "Renamed", servings = 2.0))
        clock.now += 1.days
        suspend fun expectCopy(size: ChosenSize) {
            val again = assertNotNull(repository.planAgain(id, size, saturday + 7.days))
            val expected = PlannedRecipe(again, recipeId, recipe.title, recipe, size, saturday + 7.days, emptySet(), createdAt = clock.now, finishedAt = null)
            assertEquals(expected, planned(again))
            assertEquals(finished, planned(id))
        }
        expectCopy(size)
        recipes.deleteRecipe(recipeId)
        expectCopy(ChosenSize(12.0))
        assertNull(repository.planAgain("missing", size, saturday))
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
        assertNull(repository.planAgain(wrongContent, size, saturday))
        for (id in listOf(wrongContent, wrongSize)) assertEquals(recipe.title to null, planned(id).let { it.title to it.recipe })
        assertEquals(2, listed().size)
    }
}
