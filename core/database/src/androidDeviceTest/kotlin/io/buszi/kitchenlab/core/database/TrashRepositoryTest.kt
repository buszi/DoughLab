package io.buszi.kitchenlab.core.database

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.database.repository.ToppingSetRepository
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.database.trash.BringBackResult
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.database.trash.describe
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test

class TrashRepositoryTest : DatabaseTest() {

    private val folder = File(ApplicationProvider.getApplicationContext<Context>().filesDir, "photos")
    private val trash get() = app.koin.get<TrashRepository>()
    private val plans get() = app.koin.get<PlanRepository>()
    private val planned get() = app.koin.get<PlannedRecipeRepository>()
    private val recipes get() = app.koin.get<RecipeRepository>()
    private val tags get() = app.koin.get<TagRepository>()
    private val sets get() = app.koin.get<ToppingSetRepository>()
    private val photos get() = app.koin.get<PhotoRepository>()

    @Before
    @After
    fun deletePhotos() {
        folder.deleteRecursively()
    }

    private suspend fun items() = trash.observe().first()
    private suspend fun documents() = app.koin.get<SyncStore>().items().associate { (it.kind to it.id) to it.content }
    private fun files() = folder.list().orEmpty().map { it.removeSuffix(".jpg") }.toSet()

    private suspend fun addPhotos(owner: PhotoOwner, vararg ids: String) {
        folder.mkdirs()
        for (id in ids) File(folder, "$id.jpg").writeText(id)
        photos.add(owner, ids.toList())
    }

    private suspend fun createBake(): String {
        val basil = IngredientItem("basil", "basil", amountGrams = 5.0, role = IngredientRole.OTHER)
        val planId = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), listOf(basil)))
        return assertNotNull(plans.startBake(planId, clock.now + 1.days))
    }

    @Test
    fun everythingComesBackAsItWas() = runBlocking {
        val tag = assertIs<RecipeTag.Own>(tags.addTag("Sunday", emptyMap()))
        val recipeId = recipes.createRecipe(SampleRecipe.recipe, setOf("soup"))
        val plannedId = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now))
        planned.setResult(plannedId, CookingResult(4, "More sage"))
        addPhotos(PhotoOwner.PlannedRecipe(plannedId), "a", "b")
        val bakeId = createBake()
        val planId = plans.observePlans().first().single { it.id != bakeId }.id
        addPhotos(PhotoOwner.Bake(bakeId), "c", "d")
        val setId = sets.saveToppingSet(PlannerCategory.PIZZA, ToppingSet("", "Mine", emptyList()))
        val before = documents()

        photos.change(PhotoChange.Delete("d"))
        clock.now += 1.days
        tags.deleteTag(tag.id)
        recipes.deleteRecipe(recipeId)
        planned.delete(plannedId)
        plans.deletePlan(bakeId)
        plans.deletePlan(planId)
        sets.deleteToppingSet(setId)
        assertEquals(emptyMap(), documents())
        assertEquals(setOf("a", "b", "c", "d"), files())

        stop()
        start()
        val deleted = items()
        assertEquals("d", deleted.last().id)
        assertEquals(ItemType.entries.toSet(), deleted.mapNotNull { it.describe()?.type }.toSet())
        assertEquals("Sunday", deleted.first { it.kind == SyncKind.TAG }.describe()?.title)
        // The photo was deleted before its bake, and brings it back too.
        assertEquals(BringBackResult.DONE, trash.bringBack(SyncKind.PHOTO, "d"))
        for (item in items()) assertEquals(BringBackResult.DONE, trash.bringBack(item.kind, item.id))
        assertEquals(before, documents())
        assertEquals(emptyList(), items())
        assertEquals(0L, rowCount("trash"))
        assertEquals(BringBackResult.NOT_HERE, trash.bringBack(SyncKind.TAG, tag.id))
    }

    @Test
    fun aRecipeComesBackWithoutADeletedTagAndATagWithoutItsRecipes() = runBlocking {
        val tag = assertIs<RecipeTag.Own>(tags.addTag("Święta", emptyMap()))
        val recipeId = recipes.createRecipe(SampleRecipe.recipe, setOf(tag.id, "soup"))
        recipes.deleteRecipe(recipeId)
        tags.deleteTag(tag.id)
        assertEquals(BringBackResult.DONE, trash.bringBack(SyncKind.RECIPE, recipeId))
        suspend fun recipeTags() = assertNotNull(recipes.observeRecipe(recipeId).first()).tags.map { it.id }
        assertEquals(listOf("soup"), recipeTags())

        val other = assertIs<RecipeTag.Own>(tags.addTag("swieta", emptyMap()))
        assertEquals(BringBackResult.NAME_TAKEN, trash.bringBack(SyncKind.TAG, tag.id))
        tags.renameTag(other.id, "Zima", emptyMap())
        assertEquals(BringBackResult.DONE, trash.bringBack(SyncKind.TAG, tag.id))
        assertEquals(listOf("soup"), recipeTags())
    }

    @Test
    fun aClassicToppingSetChangedAgainIsKeptNextToTheOldOne() = runBlocking {
        val classic = ToppingSet("margherita", "margherita", emptyList())
        sets.saveToppingSet(PlannerCategory.PIZZA, classic)
        sets.deleteToppingSet(classic.id)
        sets.saveToppingSet(PlannerCategory.PIZZA, classic.copy(nameKey = "Better"))
        assertEquals(BringBackResult.DONE, trash.bringBack(SyncKind.TOPPING_SET, classic.id))
        val saved = sets.observeToppingSets(PlannerCategory.PIZZA).first()
        assertEquals(setOf("margherita", "Better"), saved.map { it.nameKey }.toSet())
        assertEquals("Better", saved.single { it.id == classic.id }.nameKey)
    }

    @Test
    fun deletingForGoodTakesOnlyTheFilesOfThatItem() = runBlocking {
        val (first, second) = listOf(createBake(), createBake())
        addPhotos(PhotoOwner.Bake(first), "a", "b")
        addPhotos(PhotoOwner.Bake(second), "c")
        plans.deletePlan(first)
        plans.deletePlan(second)
        val seen = items()
        assertEquals(BringBackResult.DONE, trash.bringBack(SyncKind.PLAN, second))
        clock.now += 1.days
        plans.deletePlan(second)
        // What was deleted again since the user saw it stays.
        trash.delete(seen)
        assertEquals(setOf("c"), files())
        assertEquals(listOf(second), items().map { it.id })
    }

    @Test
    fun theTrashIsKeptFor90DaysAlsoFromCleaningUpPhotos() = runBlocking {
        val bakeId = createBake()
        addPhotos(PhotoOwner.Bake(bakeId), "a")
        plans.deletePlan(bakeId)
        assertTrue(File(folder, "a.jpg").setLastModified((clock.now - 30.days).toEpochMilliseconds()))
        clock.now += 90.days
        trash.cleanUp()
        photos.cleanUp()
        assertEquals(setOf("a"), files())
        clock.now += 1.days
        trash.cleanUp()
        assertEquals(emptySet(), files())
        assertEquals(0L, rowCount("trash"))
    }

    @Test
    fun builtInTagsAndMissingItemsDontGoToTheTrash() = runBlocking {
        tags.observeTags().first()
        tags.deleteTag("soup")
        recipes.deleteRecipe("missing")
        assertEquals(emptyList(), items())
    }
}
