package io.buszi.kitchenlab.core.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeEntity
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.SyncStore
import io.buszi.kitchenlab.core.syncmodel.PHOTO_KIND
import io.ktor.client.HttpClient
import io.ktor.http.HttpStatusCode
import java.security.cert.CertificateExpiredException
import javax.net.ssl.SSLHandshakeException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.ksp.generated.module

/** Runs against the real Koin graph and database, and a [FakeServer]. */
class SyncEngineTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val server = FakeServer()
    private val address = SyncAddress("https://example.com", FakeServer.KEY)
    private lateinit var app: KoinApplication
    private val database get() = app.koin.get<AppDatabase>()
    private val engine get() = app.koin.get<SyncEngine>()

    @Before
    fun open() {
        context.deleteDatabase("kitchenlab.db")
        start()
    }

    @After
    fun close() {
        stop()
        context.deleteDatabase("kitchenlab.db")
    }

    private fun start() {
        app = koinApplication {
            androidContext(context)
            allowOverride(true)
            modules(SyncKoinModule().module, module { single { HttpClient(server.engine) } })
        }
    }

    private fun stop() {
        database.close()
        app.close()
    }

    @Test
    fun sendsEachKindOfItemOnceAndThenOnlyWhatChanged() = runBlocking {
        addOneOfEach()
        sync()
        assertEquals(SyncKind.entries.map { it.key }.toSet(), server.documents.keys.map { it.first }.toSet())
        assertEquals(PHOTO_KIND, SyncKind.PHOTO.key)
        val recipe = server.contentOf("recipe", "recipe")
        assertEquals(setOf("own", "soup"), recipe.getValue("tagIds").jsonArray.map { it.jsonPrimitive.content }.toSet())
        assertEquals("barley", server.contentOf("planned_recipe", "planned").getValue("checkedIngredientIds").jsonArray.single().jsonPrimitive.content)
        assertEquals("Basil", server.contentOf("plan", "bake").getValue("ingredients").jsonArray.single().jsonObject.getValue("name").jsonPrimitive.content)
        assertEquals("bake", server.documents.getValue("photo" to "photo").parentId)

        sync()
        assertEquals(1, server.requests.size)

        // Each of them changes only a row that belongs to the item.
        database.planDao().setIngredientChecked("basil", true)
        database.plannedRecipeDao().deleteChecks("planned")
        database.tagDao().setRecipes("own", emptySet())
        sync()
        assertEquals(setOf("bake", "planned", "recipe"), server.requests.last().changes.map { it.id }.toSet())
    }

    @Test
    fun sendsDeletionsTogetherWithWhatBelongedToTheItem() = runBlocking {
        addOneOfEach()
        sync()
        database.planDao().deletePlan("bake")
        database.recipeDao().deleteRecipe("recipe")
        sync()
        val changes = server.requests.last().changes
        assertEquals(setOf("bake", "photo", "recipe"), changes.map { it.id }.toSet())
        assertTrue(changes.all { it.content == null && it.baseRevision > 0 })
        assertEquals("bake", changes.single { it.id == "photo" }.parentId)

        val count = server.requests.size
        sync()
        assertEquals(count, server.requests.size)
    }

    @Test
    fun changesMadeOfflineAreSentLater() = runBlocking {
        server.isOffline = true
        addOneOfEach()
        assertEquals(SyncResult.Failed(SyncFailure.UNREACHABLE), engine.sync(address))
        database.toppingSetDao().deleteToppingSet("set")
        // Also after the app was closed.
        stop()
        start()
        server.isOffline = false
        sync()
        // The server never knew of the topping set, so it doesn't learn of its deletion either.
        assertFalse(server.documents.keys.any { it.second == "set" })
        assertEquals(5, server.documents.size)
    }

    @Test
    fun goesOnAfterAnInterruptedSync() = runBlocking {
        repeat(120) { addRecipe("r$it") }
        server.lostAnswer = 2
        assertEquals(SyncResult.Failed(SyncFailure.UNREACHABLE), engine.sync(address))
        assertEquals(100, server.documents.size)
        sync()
        assertEquals(120, server.documents.size)
        // The first request got its answer, so it isn't repeated, and nothing was saved twice.
        assertEquals(listOf(50, 50, 50, 20), server.requests.map { it.changes.size })
        assertEquals(120, server.revision)
        assertEquals(1, server.requests.map { it.deviceId }.distinct().size)
    }

    @Test
    fun sendsEverythingAgainToAServerThatLostItsData() = runBlocking {
        addOneOfEach()
        sync()
        database.toppingSetDao().deleteToppingSet("set")
        server.loseEverything("server-2")
        sync()
        assertEquals(5, server.documents.size)
        assertTrue(server.requests.flatMap { it.changes }.all { it.content != null && it.baseRevision == 0L })

        // The same server, restored from an old copy.
        server.loseEverything("server-2")
        sync()
        assertEquals(5, server.documents.size)
    }

    @Test
    fun keepsARefusedItemForLater() = runBlocking {
        addRecipe("r1")
        server.newerKinds += "recipe"
        assertEquals(SyncResult.Done(refusedCount = 1), engine.sync(address))
        server.newerKinds.clear()
        sync()
        assertEquals("r1", server.documents.keys.single().second)
    }

    @Test
    fun tellsWhatWentWrongAndForgetsNothing() = runBlocking {
        addRecipe("r1")
        sync()
        val synced = app.koin.get<SyncStore>().syncedItems()
        assertEquals(SyncResult.Failed(SyncFailure.WRONG_KEY), engine.sync(address.copy(key = "wrong")))
        server.statusCode = HttpStatusCode.BadGateway
        assertEquals(SyncResult.Failed(SyncFailure.UNREACHABLE), engine.sync(address))
        server.statusCode = HttpStatusCode.NotFound
        assertEquals(SyncResult.Failed(SyncFailure.UNEXPECTED_ANSWER), engine.sync(address))
        assertEquals(synced, app.koin.get<SyncStore>().syncedItems())
        assertTrue(SSLHandshakeException("").initCause(CertificateExpiredException()).isCertificateProblem())
        assertFalse(java.io.IOException("No network").isCertificateProblem())
        assertFalse("secret" in SyncAddress("https://example.com", "secret").toString())
    }

    private suspend fun sync() = assertEquals(SyncResult.Done(refusedCount = 0), engine.sync(address))

    private fun FakeServer.contentOf(kind: String, id: String) = checkNotNull(documents.getValue(kind to id).content).jsonObject

    private suspend fun addRecipe(id: String) = database.recipeDao().insertRecipe(RecipeEntity(id, "Barley", "{}", 1, 2))

    /** Six items: a bake with its photo, a topping set, a tag, a recipe with two tags and a planned recipe. */
    private suspend fun addOneOfEach() {
        val basil = PlanIngredientEntity("basil", "bake", "Basil", null, 5.0, null, "OTHER", isChecked = false, sortOrder = 0)
        database.planDao().savePlan(SavedPlanEntity("bake", "pizza_napoletana", "Friday", 5, "{}", 1, 2, "[]"), listOf(basil))
        database.photoDao().addToBake("bake", listOf("photo"))
        database.toppingSetDao().upsertToppingSet(ToppingSetEntity("set", "PIZZA", "Mine", "[]"))
        database.tagDao().insertTag(TagEntity("own", null, "Sunday", null, 3))
        database.recipeDao().createRecipe(RecipeEntity("recipe", "Barley", "{}", 1, 2), setOf("own", "soup"))
        database.plannedRecipeDao().insert(PlannedRecipeEntity("planned", "recipe", "Barley", "{}", "{}", 5, 1))
        database.plannedRecipeDao().addCheck(PlannedRecipeCheckEntity("planned", "barley"))
    }
}
