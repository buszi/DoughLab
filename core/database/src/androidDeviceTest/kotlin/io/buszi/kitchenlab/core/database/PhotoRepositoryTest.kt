package io.buszi.kitchenlab.core.database

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.database.sync.SyncedItem
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.DishPictures
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoOwner
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test

class PhotoRepositoryTest : DatabaseTest() {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val source = File(context.cacheDir, "source.jpg")
    private val photos get() = app.koin.get<PhotoRepository>()
    private val files get() = app.koin.get<PhotoFiles>()
    private val planned get() = app.koin.get<PlannedRecipeRepository>()
    private val plans get() = app.koin.get<PlanRepository>()

    @Before
    fun preparePhoto() {
        deletePhotos()
        source.outputStream().use { Bitmap.createBitmap(4, 3, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it) }
    }

    @After
    fun deletePhotos() {
        File(context.filesDir, "photos").deleteRecursively()
        source.delete()
    }

    private suspend fun copy(): String = assertNotNull(files.import(Uri.fromFile(source).toString()))
    private fun exists(photoId: String) = File(files.pathOf(photoId)).exists()
    private suspend fun of(owner: PhotoOwner): List<DishPhoto> = photos.observePhotos(owner).first()
    private suspend fun main(owner: PhotoOwner) = of(owner).single { it.isMain }.id

    private suspend fun createRecipe() = app.koin.get<RecipeRepository>().createRecipe(SampleRecipe.recipe)

    /** A finished one, cooked on the given day from now. */
    private suspend fun cook(recipeId: String, day: Int): PhotoOwner {
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now + day.days))
        val now = clock.now
        clock.now += 30.days
        planned.finish(id)
        clock.now = now
        return PhotoOwner.PlannedRecipe(id)
    }

    @Test
    fun photosKeepTheirOrderAndTheFirstIsTheMainOne() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val other = cook(createRecipe(), 2)
        val (a, b, c) = List(3) { copy() }
        photos.add(owner, listOf(b, a))
        // As after a double tap.
        photos.add(owner, listOf(a, c))
        stop()
        start()
        assertEquals(listOf(b, a, c), of(owner).map { it.id })
        assertEquals(DishPhoto(b, files.pathOf(b), isMain = true, isPicture = true), of(owner).first())
        assertEquals(b, main(owner))
        assertEquals(emptyList(), of(other))
    }

    @Test
    fun thePickedMainPhotoStandsForItsItemUntilItIsDeleted() = runBlocking {
        val recipeId = createRecipe()
        val (owner, other) = listOf(cook(recipeId, 1), cook(recipeId, 2))
        val (a, b, c, d) = List(4) { copy() }
        photos.add(owner, listOf(a, b, c))
        photos.add(other, listOf(d))
        photos.change(PhotoChange.MakeMain(b))
        photos.change(PhotoChange.MakeMain(c))
        assertEquals(c to d, main(owner) to main(other))
        assertEquals(mapOf(owner.id to files.pathOf(c), other.id to files.pathOf(d)), photos.observeRecipePictures().first().ofItems)
        photos.change(PhotoChange.Delete(c))
        assertEquals(a, main(owner))
        assertEquals(listOf(a, b), of(owner).map { it.id })
    }

    @Test
    fun aRecipeHasTheMainPhotoOfTheLatestTimeUntilOneIsPicked() = runBlocking {
        val recipeId = createRecipe()
        val (first, second, withoutPhoto) = listOf(cook(recipeId, 1), cook(recipeId, 2), cook(recipeId, 3))
        val elsewhere = cook(createRecipe(), 9)
        val (a, b, c, d, e) = List(5) { copy() }
        // The latest time counts, not the photo added last.
        photos.add(second, listOf(c, d))
        photos.add(first, listOf(a, b))
        photos.add(elsewhere, listOf(e))
        suspend fun picture() = photos.observeRecipePictures().first().ofSources[recipeId]

        assertEquals(files.pathOf(c), picture())
        photos.change(PhotoChange.MakeMain(d))
        assertEquals(files.pathOf(d), picture())
        photos.change(PhotoChange.MakePicture(c))
        photos.change(PhotoChange.MakePicture(b))
        assertEquals(files.pathOf(b), picture())
        assertEquals(listOf(false, true), of(first).map { it.isPicture })
        assertEquals(listOf(false, false), of(second).map { it.isPicture })
        // Its own main photo is another one.
        assertEquals(a, main(first))
        assertEquals(e, of(elsewhere).single { it.isPicture }.id)

        photos.change(PhotoChange.Delete(b))
        assertEquals(files.pathOf(d), picture())
        planned.delete(second.id)
        assertEquals(files.pathOf(a), picture())
        assertEquals(emptyList(), of(withoutPhoto))
    }

    @Test
    fun aPhotoOfSomethingUnfinishedIsNoPictureYet() = runBlocking {
        val recipeId = createRecipe()
        val id = assertNotNull(planned.planRecipe(recipeId, ChosenSize(), clock.now))
        val photo = copy()
        photos.add(PhotoOwner.PlannedRecipe(id), listOf(photo))
        assertEquals(emptyMap(), photos.observeRecipePictures().first().ofSources)
        planned.finish(id)
        assertEquals(mapOf(recipeId to files.pathOf(photo)), photos.observeRecipePictures().first().ofSources)
    }

    @Test
    fun bakesGiveTheirPlanAPicture() = runBlocking {
        val planId = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), emptyList()))
        val (first, second) = List(2) { assertNotNull(plans.startBake(planId, clock.now + it.hours)) }
        clock.now += 1.days
        for (id in listOf(first, second)) plans.finishBake(id)
        val (a, b, c) = List(3) { copy() }
        photos.add(PhotoOwner.Bake(first), listOf(a))
        photos.add(PhotoOwner.Bake(second), listOf(b))
        // Only what was made has photos.
        photos.add(PhotoOwner.Bake(planId), listOf(c))
        photos.add(PhotoOwner.Bake("missing"), listOf(c))
        val paths = mapOf(first to files.pathOf(a), second to files.pathOf(b))
        assertEquals(DishPictures(paths, mapOf(planId to files.pathOf(b))), photos.observeBakePictures().first())
        photos.change(PhotoChange.MakePicture(a))
        assertEquals(DishPictures(paths, mapOf(planId to files.pathOf(a))), photos.observeBakePictures().first())
        assertEquals(DishPictures(), photos.observeRecipePictures().first())
        // The bake outlives its plan, and keeps its photo.
        plans.deletePlan(planId)
        assertEquals(a, main(PhotoOwner.Bake(first)))
    }

    @Test
    fun deletingAnItemMovesOnlyItsPhotosToTheTrash() = runBlocking {
        val recipeId = createRecipe()
        val (deleted, kept) = listOf(cook(recipeId, 1), cook(recipeId, 2))
        val planId = plans.createPlan(PlanDraft("pizza_napoletana", "Friday", "{}", emptyList(), emptyList()))
        val bake = assertNotNull(plans.startBake(planId, clock.now))
        val (a, b, c, d) = List(4) { copy() }
        photos.add(deleted, listOf(a, b))
        photos.add(kept, listOf(c))
        photos.add(PhotoOwner.Bake(bake), listOf(d))
        planned.delete(deleted.id)
        plans.deletePlan(bake)
        assertEquals(listOf(c), of(kept).map { it.id })
        assertEquals(1L, rowCount("photo"))
        assertEquals(setOf(setOf(a, b), setOf(d)), app.koin.get<TrashRepository>().observe().first().map { it.photoIds.toSet() }.toSet())
        assertTrue(listOf(a, b, c, d).all(::exists))
    }

    @Test
    fun cleaningUpDeletesOldLeftoversAndForgetsMissingFiles() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val (added, missing, leftover, recent) = List(4) { copy() }
        photos.add(owner, listOf(missing, added))
        photos.change(PhotoChange.MakeMain(missing))
        fun age(photoId: String, at: Instant) = assertTrue(File(files.pathOf(photoId)).setLastModified(at.toEpochMilliseconds()))
        age(added, clock.now - 90.days)
        age(leftover, clock.now - 25.hours)
        age(recent, clock.now - 23.hours)
        File(files.pathOf(missing)).delete()
        photos.cleanUp()
        assertEquals(setOf(added, recent), files.savedAt()?.keys)
        assertEquals(listOf(added), of(owner).map { it.id })
        assertEquals(added, main(owner))
    }

    @Test
    fun cleaningUpWithoutThePhotoFolderForgetsAllPhotos() = runBlocking {
        val owner = cook(createRecipe(), 1)
        photos.add(owner, listOf(copy()))
        // As after restoring from the server, before the files are here.
        File(context.filesDir, "photos").deleteRecursively()
        photos.cleanUp()
        assertEquals(emptyList(), of(owner))
    }

    @Test
    fun cleaningUpKeepsAPhotoThatTheServerKnows() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val photo = copy()
        photos.add(owner, listOf(photo))
        app.koin.get<SyncStore>().saveSynced(listOf(SyncedItem(SyncKind.PHOTO, photo, owner.id, "hash", 1)), emptyList(), latestRevision = 1)
        File(files.pathOf(photo)).delete()
        photos.cleanUp()
        assertEquals(listOf(photo), of(owner).map { it.id })
    }

    @Test
    fun replacingAddsAndDeletes() = runBlocking {
        val owner = cook(createRecipe(), 1)
        val (a, b, c, missing) = List(4) { copy() }
        photos.add(owner, listOf(a, b))
        File(files.pathOf(missing)).delete()
        photos.replace(owner, listOf(b, missing, c))
        assertEquals(listOf(b, c), of(owner).map { it.id })
        assertEquals(b, main(owner))
        photos.replace(owner, emptyList())
        assertEquals(emptyList(), of(owner))
        // Each can be brought back on its own.
        assertEquals(setOf(a, b, c), app.koin.get<TrashRepository>().observe().first().map { it.id }.toSet())
    }
}
