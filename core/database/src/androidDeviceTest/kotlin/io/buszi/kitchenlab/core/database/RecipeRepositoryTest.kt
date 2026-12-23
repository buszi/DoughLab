package io.buszi.kitchenlab.core.database

import android.database.sqlite.SQLiteDatabase
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.SavedRecipe
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class RecipeRepositoryTest : DatabaseTest() {

    private val repository get() = app.koin.get<RecipeRepository>()

    private val recipe = SampleRecipe.recipe

    private suspend fun saved(id: String): SavedRecipe = assertNotNull(repository.observeRecipe(id).first())

    @Test
    fun createdRecipeIsReadBackUnchangedAfterReopening() = runBlocking {
        val id = repository.createRecipe(recipe)
        stop()
        start()
        assertEquals(SavedRecipe(id, recipe.title, recipe, clock.now, clock.now), saved(id))
    }

    @Test
    fun updateKeepsCreationTimeAndMovesTheRecipeToTheTop() = runBlocking {
        val first = repository.createRecipe(recipe)
        val createdAt = clock.now
        clock.now += 1.hours
        val second = repository.createRecipe(recipe.copy(title = "Other"))
        assertEquals(listOf(second, first), repository.observeRecipes().first().map { it.id })

        clock.now += 1.hours
        val changed = recipe.copy(title = "Renamed", servings = 4.0)
        repository.updateRecipe(first, changed)
        assertEquals(SavedRecipe(first, "Renamed", changed, createdAt, clock.now), saved(first))
        assertEquals(listOf(first, second), repository.observeRecipes().first().map { it.id })
    }

    @Test
    fun aMissingRecipeCannotBeUpdated() = runBlocking {
        assertFailsWith<NoSuchElementException> { repository.updateRecipe("missing", recipe) }
        assertEquals(emptyList(), repository.observeRecipes().first())
    }

    @Test
    fun deletingARecipeKeepsTheOthers() = runBlocking {
        val deleted = repository.createRecipe(recipe)
        val kept = repository.createRecipe(recipe)
        repository.deleteRecipe(deleted)
        assertNull(repository.observeRecipe(deleted).first())
        assertEquals(listOf(kept), repository.observeRecipes().first().map { it.id })
    }

    @Test
    fun anUnreadableRecipeKeepsItsTitleAndDoesNotHideTheOthers() = runBlocking {
        val damaged = repository.createRecipe(recipe)
        repository.createRecipe(recipe)
        stop()
        openFile(SQLiteDatabase.OPEN_READWRITE).use { it.execSQL("UPDATE recipe SET contentJson = '{' WHERE id = '$damaged'") }
        start()

        assertEquals(recipe.title to null, saved(damaged).let { it.title to it.recipe })
        assertEquals(2, repository.observeRecipes().first().size)
    }
}
