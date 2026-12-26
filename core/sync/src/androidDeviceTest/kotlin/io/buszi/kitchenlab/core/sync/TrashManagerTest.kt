package io.buszi.kitchenlab.core.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.database.repository.TagRepository
import io.buszi.kitchenlab.core.database.repository.ToppingSetRepository
import io.buszi.kitchenlab.core.database.trash.TrashRepository
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.sync.trash.TrashManager
import io.buszi.kitchenlab.core.sync.trash.TrashProblem
import io.buszi.kitchenlab.core.sync.trash.TrashState
import io.ktor.client.HttpClient
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.ksp.generated.module

class TrashManagerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val server = FakeServer()
    private val network = FakeSyncNetwork()
    private val folder = File(context.filesDir, "photos")
    private val address = SyncAddress("https://example.com", FakeServer.KEY)
    private lateinit var app: KoinApplication
    private val sync get() = app.koin.get<SyncManager>()
    private val trash get() = app.koin.get<TrashManager>()
    private val database get() = app.koin.get<AppDatabase>()

    @Before
    fun open() {
        deleteEverything()
        app = koinApplication {
            androidContext(context)
            allowOverride(true)
            modules(SyncKoinModule().module, module { single { HttpClient(server.engine) }; single<SyncScheduler> { FakeSyncScheduler() }; single<SyncNetwork> { network } })
        }
    }

    @After
    fun close() {
        database.close()
        app.close()
        deleteEverything()
    }

    private fun deleteEverything() {
        context.deleteDatabase("kitchenlab.db")
        // Deleting the file isn't enough, because the last test may still be writing it.
        context.getSharedPreferences("sync", Context.MODE_PRIVATE).edit().clear().commit()
        folder.deleteRecursively()
    }

    /** Also what the server says. */
    private suspend fun state(): TrashState = trash.observe().first { !it.isLoading }
    private suspend fun ids() = state().entries.map { it.item.id }.toSet()
    private suspend fun onPhone() = app.koin.get<TrashRepository>().observe().first().map { it.id }.toSet()
    private suspend fun bringBack(id: String) = trash.bringBack(state().entries.single { it.item.id == id })
    private fun files() = folder.list().orEmpty().map { it.removeSuffix(".jpg") }.toSet()
    private suspend fun recipeCount() = app.koin.get<RecipeRepository>().observeRecipes().first().size

    private suspend fun addBake(vararg photoIds: String) {
        database.planDao().savePlan(SavedPlanEntity("bake", "pizza_napoletana", "Friday", 5, "{}", 1, 2, "[]"), emptyList())
        folder.mkdirs()
        for (id in photoIds) File(folder, "$id.jpg").writeText("Photo $id")
        database.photoDao().addToBake("bake", photoIds.toList())
    }

    private suspend fun addRecipe(id: String) = database.recipeDao().insertRecipe(RecipeEntity(id, "Barley", RECIPE, 1, 2))
    private suspend fun deleteRecipe(id: String) = app.koin.get<RecipeRepository>().deleteRecipe(id)
    private suspend fun deleteBake() = app.koin.get<PlanRepository>().deletePlan("bake")

    @Test
    fun whatTheServerHasLeavesThePhoneAndComesBackFromIt() = runBlocking {
        network.unmetered.value = true
        sync.connect(address)
        addRecipe("recipe")
        addBake("a", "b")
        database.tagDao().upsertTag(TagEntity("tag", null, "Sunday", null, 1))
        database.toppingSetDao().upsertToppingSet(ToppingSetEntity("set", "PIZZA", "Mine", "[]"))
        sync.sync()
        deleteRecipe("recipe")
        deleteBake()
        app.koin.get<TagRepository>().deleteTag("tag")
        app.koin.get<ToppingSetRepository>().deleteToppingSet("set")
        assertEquals(setOf("recipe", "bake", "tag", "set"), onPhone())
        assertEquals(SyncResult.Done(0), sync.sync())
        assertEquals(emptySet(), onPhone())
        assertEquals(emptySet(), files())

        assertEquals(setOf("recipe", "bake", "tag", "set"), ids())
        server.isOffline = true
        assertEquals(TrashProblem.Server(SyncFailure.UNREACHABLE), bringBack("recipe"))
        server.isOffline = false
        for (id in listOf("recipe", "bake", "tag", "set")) assertNull(bringBack(id))
        assertEquals(emptySet(), ids())
        assertEquals(1, recipeCount())
        assertEquals(listOf("tag"), database.tagDao().ownTags().map { it.id })
        assertEquals(setOf("a", "b"), database.syncDao().photosOf("bake").map { it.id }.toSet())
        sync.sync()
        assertEquals(setOf("a", "b"), files())
        assertTrue(listOf("recipe", "plan").all { kind -> server.documents.values.any { it.kind == kind && it.content != null } })
    }

    @Test
    fun photosDeletedBeforeTheyWereSentAreNotLost() = runBlocking {
        sync.connect(address)
        addBake("a", "b")
        // Not on Wi-Fi, so only the documents go.
        sync.sync()
        deleteBake()
        sync.sync()
        assertEquals(setOf("bake"), onPhone())
        assertEquals(setOf("a", "b"), files())

        network.unmetered.value = true
        sync.sync()
        assertEquals(emptySet(), onPhone())
        assertEquals(emptySet(), files())
        assertEquals(setOf("a", "b"), server.photos.keys)
        // One of them brings back the bake, and so the other one.
        assertNull(bringBack("bake"))
        sync.sync()
        assertEquals(setOf("a", "b"), files())
    }

    @Test
    fun whatTheServerNeverHadStaysOnThePhone() = runBlocking {
        network.unmetered.value = true
        sync.connect(address)
        addRecipe("recipe")
        deleteRecipe("recipe")
        addBake("a", "b")
        sync.sync()
        // Its own photo is on the server, but it was changed after that.
        database.planDao().savePlan(SavedPlanEntity("bake", "pizza_napoletana", "Saturday", 5, "{}", 1, 3, "[]"), emptyList())
        app.koin.get<PhotoRepository>().change(PhotoChange.Delete("a"))
        deleteBake()
        sync.sync()
        // The photo is on the server, but would be hidden there behind its bake.
        assertEquals(setOf("recipe", "bake", "a"), onPhone())
        assertEquals(setOf("a", "b"), files())
        server.isOffline = true
        assertNull(bringBack("recipe"))
        assertNull(bringBack("a"))
        assertEquals("Saturday", app.koin.get<PlanRepository>().observePlan("bake").first()?.title)
        assertEquals(emptySet(), ids())
        server.isOffline = false
        sync.sync()
        assertEquals(1 to setOf("a", "b"), recipeCount() to files())
        assertEquals(emptySet(), ids())
    }

    @Test
    fun anEmptiedTrashStaysEmpty() = runBlocking {
        network.unmetered.value = true
        sync.connect(address)
        addBake("a")
        addRecipe("recipe")
        addRecipe("kept")
        sync.sync()
        deleteBake()
        sync.sync()
        deleteRecipe("recipe")
        assertEquals(setOf("bake", "recipe"), ids())

        val entries = state().entries
        server.isOffline = true
        assertEquals(TrashProblem.Server(SyncFailure.UNREACHABLE), trash.deleteForGood(entries))
        assertEquals(setOf("recipe"), onPhone())
        server.isOffline = false
        assertNull(trash.deleteForGood(entries))
        assertEquals(emptySet(), ids())
        sync.sync()
        assertEquals(emptySet(), ids())
        assertTrue(server.photos.isEmpty() && server.trash.isEmpty() && files().isEmpty())
        assertEquals(1, recipeCount())
    }

    @Test
    fun anOldServerLeavesTheTrashOnThePhone() = runBlocking {
        network.unmetered.value = true
        server.hasTrash = false
        sync.connect(address)
        addBake("a")
        sync.sync()
        deleteBake()
        // Syncing itself is fine.
        assertEquals(SyncResult.Done(0), sync.sync())
        assertEquals(SyncFailure.SERVER_TOO_OLD, state().failure)
        assertEquals(setOf("bake") to setOf("a"), onPhone() to files())
        assertEquals(TrashProblem.Server(SyncFailure.SERVER_TOO_OLD), trash.deleteForGood(state().entries))
        assertEquals(setOf("bake"), onPhone())
        assertNull(bringBack("bake"))
        assertEquals(setOf("a"), files())
    }

    @Test
    fun worksWithoutAServer() = runBlocking {
        addBake("a")
        addRecipe("recipe")
        deleteBake()
        deleteRecipe("recipe")
        assertEquals(listOf(false, null), state().run { listOf(hasServer, failure) })
        assertNull(bringBack("recipe"))
        assertNull(trash.deleteForGood(state().entries))
        assertEquals(emptySet(), ids() + files())
        assertEquals(1, recipeCount())
    }

    @Test
    fun knowsWhenTheServerMadeItsLastCopy() = runBlocking {
        sync.connect(address)
        sync.sync()
        assertNull(assertNotNull(sync.state.value).lastCopyDate)
        server.lastCopyDate = "2026-12-20"
        sync.sync()
        assertEquals(LocalDate(2026, 12, 20), sync.state.value.lastCopyDate)
    }

    private companion object {
        const val RECIPE = """{"title":"Barley","servings":4.0}"""
    }
}
