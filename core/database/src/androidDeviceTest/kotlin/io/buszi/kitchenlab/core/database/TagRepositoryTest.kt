package io.buszi.kitchenlab.core.database

import android.database.sqlite.SQLiteDatabase
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test

class TagRepositoryTest : DatabaseTest() {

    private val repository get() = app.koin.get<TagRepository>()
    private val recipes get() = app.koin.get<RecipeRepository>()

    private val polishNames = mapOf(BuiltInTag.SOUP to "Zupa", BuiltInTag.ITALIAN to "Włoskie")

    private suspend fun tagsOf(recipeId: String) = assertNotNull(recipes.observeRecipe(recipeId).first()).tags.map { it.id }

    private suspend fun ownNames() = repository.observeTags().first().filterIsInstance<RecipeTag.Own>().map { it.name }

    private suspend fun addOwn(name: String) = assertIs<RecipeTag.Own>(repository.addTag(name, polishNames))

    @Test
    fun builtInTagsAreThereOnceAlsoAfterReopening() = runBlocking {
        val expected = BuiltInTag.entries.map { RecipeTag.BuiltIn(it) }
        assertEquals(expected, repository.observeTags().first())
        val recipeId = recipes.createRecipe(SampleRecipe.recipe, setOf("soup"))
        stop()
        start()
        assertEquals(expected, repository.observeTags().first())
        assertEquals(listOf("soup"), tagsOf(recipeId))
    }

    @Test
    fun aBuiltInTagOfALaterVersionIsAddedAndAnUnknownOneIsHidden() = runBlocking {
        repository.observeTags().first()
        stop()
        openFile(SQLiteDatabase.OPEN_READWRITE).use {
            it.execSQL("DELETE FROM tag WHERE id = 'festive'")
            it.execSQL("INSERT INTO tag VALUES ('future', 'future', NULL, 'DISH', 0)")
        }
        start()
        assertEquals(BuiltInTag.entries.map { RecipeTag.BuiltIn(it) }, repository.observeTags().first())
    }

    @Test
    fun ownTagsFollowTheBuiltInOnesByName() = runBlocking {
        listOf("Zima", "Święta", "  na   obiad ").forEach { addOwn(it) }
        assertEquals(listOf("na obiad", "Święta", "Zima"), ownNames())
        assertEquals(BuiltInTag.entries.size + 3, repository.observeTags().first().size)
        assertFailsWith<IllegalArgumentException> { repository.addTag("  ", polishNames) }
        assertEquals(3, ownNames().size)
    }

    @Test
    fun aNameIsNotAddedTwice() = runBlocking {
        val own = addOwn("Święta")
        assertEquals(own, repository.addTag(" swieta", polishNames))
        assertEquals<RecipeTag>(RecipeTag.BuiltIn(BuiltInTag.ITALIAN), repository.addTag("wloskie", polishNames))
        val added = List(5) { async(Dispatchers.Default) { repository.addTag("Zima", polishNames) } }.awaitAll()
        assertEquals(1, added.toSet().size)
        assertEquals(listOf("Święta", "Zima"), ownNames())
    }

    @Test
    fun renamingChangesTheTagEverywhereUnlessTheNameIsTaken() = runBlocking {
        val tag = addOwn("Zima")
        addOwn("Święta")
        val recipeId = recipes.createRecipe(SampleRecipe.recipe, setOf(tag.id))

        assertFalse(repository.renameTag(tag.id, "swieta", polishNames))
        assertFalse(repository.renameTag(tag.id, "zupa", polishNames))
        assertEquals(listOf("Święta", "Zima"), ownNames())
        assertTrue(repository.renameTag(tag.id, "zima", polishNames))
        assertTrue(repository.renameTag(tag.id, "Na zimę", polishNames))
        assertEquals(listOf<RecipeTag>(RecipeTag.Own(tag.id, "Na zimę")), recipes.observeRecipe(recipeId).first()?.tags)
    }

    @Test
    fun deletingATagOrARecipeRemovesOnlyTheLinks() = runBlocking {
        val tag = addOwn("Zima")
        val first = recipes.createRecipe(SampleRecipe.recipe, setOf(tag.id, "soup"))
        val second = recipes.createRecipe(SampleRecipe.recipe, setOf(tag.id, "soup"))

        repository.deleteTag(tag.id)
        assertEquals(listOf("soup"), tagsOf(first))
        assertEquals(emptyList(), ownNames())
        recipes.deleteRecipe(first)
        assertEquals(listOf("soup"), tagsOf(second))
        assertEquals(1L, rowCount("recipe_tag"))
        assertEquals(BuiltInTag.entries.size.toLong(), rowCount("tag"))
    }

    @Test
    fun builtInTagsCannotBeRenamedOrDeleted() = runBlocking {
        val recipeId = recipes.createRecipe(SampleRecipe.recipe, setOf("soup"))
        repository.renameTag("soup", "Rosół", polishNames)
        repository.deleteTag("soup")
        assertEquals(listOf<RecipeTag>(RecipeTag.BuiltIn(BuiltInTag.SOUP)), recipes.observeRecipe(recipeId).first()?.tags)
        assertEquals(emptyList(), ownNames())
    }

    @Test
    fun aRecipeIsSavedTogetherWithItsTags() = runBlocking {
        val tag = addOwn("Zima")
        val id = recipes.createRecipe(SampleRecipe.recipe, setOf("vegetarian", tag.id, "soup", "deleted meanwhile"))
        assertEquals(listOf("soup", "vegetarian", tag.id), tagsOf(id))
        assertEquals(listOf("soup", "vegetarian", tag.id), recipes.observeRecipes().first().single().tags.map { it.id })

        recipes.updateRecipe(id, SampleRecipe.recipe.copy(title = "Renamed"))
        assertEquals(3, tagsOf(id).size)
        recipes.updateRecipe(id, SampleRecipe.recipe, setOf("stew", "deleted meanwhile"))
        assertEquals(listOf("stew"), tagsOf(id))
        recipes.updateRecipe(id, SampleRecipe.recipe, emptySet())
        assertEquals(emptyList(), tagsOf(id))
        assertFailsWith<NoSuchElementException> { recipes.updateRecipe("missing", SampleRecipe.recipe, setOf("soup")) }
        assertEquals(0L, rowCount("recipe_tag"))
    }

    @Test
    fun aTagIsGivenToExactlyTheChosenRecipes() = runBlocking {
        val first = recipes.createRecipe(SampleRecipe.recipe, setOf("soup", "stew"))
        clock.now += 1.hours
        val second = recipes.createRecipe(SampleRecipe.recipe)
        clock.now += 1.hours
        repository.setRecipes("soup", setOf(second, "deleted meanwhile"))
        assertEquals(listOf("stew") to listOf("soup"), tagsOf(first) to tagsOf(second))
        // Tagging doesn't count as a change, so the order of the list stays.
        assertEquals(listOf(second, first), recipes.observeRecipes().first().map { it.id })

        repository.setRecipes("soup", setOf(first, second))
        assertEquals(listOf(second, first), recipes.observeRecipes().first().map { it.id })
        repository.setRecipes("soup", emptySet())
        assertEquals(listOf("stew") to emptyList(), tagsOf(first) to tagsOf(second))
    }

    @Test
    fun aPlannedCopyIsNotAffected() = runBlocking {
        val recipeId = recipes.createRecipe(SampleRecipe.recipe, setOf("soup"))
        val planned = app.koin.get<PlannedRecipeRepository>()
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now))
        recipes.deleteRecipe(recipeId)
        assertEquals(SampleRecipe.recipe, planned.observePlannedRecipe(id).first()?.recipe)
    }
}
