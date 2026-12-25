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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
    private val store get() = app.koin.get<SyncStore>()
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

    @Test
    fun restoresEverythingOnANewPhone() = runBlocking {
        addOneOfEach()
        sync()
        // The tag now comes after the recipe that has it.
        database.tagDao().renameOwnTag("own", "Weekend")
        sync()
        val items = store.items().toSet()
        server.pageSize = 2

        useNewPhone()
        server.lostPage = server.pageCount + 2
        assertEquals(SyncResult.Failed(SyncFailure.UNREACHABLE), engine.sync(address))
        assertEquals(emptyList(), store.items())

        val sent = server.requests.size
        sync()
        assertEquals(items, store.items().toSet())
        assertEquals(setOf("own", "soup"), database.syncDao().recipes().single().tags.map { it.id }.toSet())
        // Nothing of it looks changed, so nothing goes back.
        sync()
        assertEquals(sent, server.requests.size)
    }

    @Test
    fun bringsWhatChangedOnTheServer() = runBlocking {
        addOneOfEach()
        addRecipe("both")
        sync()
        val sent = server.requests.size
        server.change("recipe", "recipe") { JsonObject(it + ("title" to JsonPrimitive("Changed")) + ("later" to JsonPrimitive(1))) }
        server.change("plan", "bake") { JsonObject(it + ("title" to JsonPrimitive("Saturday"))) }
        server.change("topping_set", "set") { null }
        sync()
        assertEquals("Changed", titleOf("recipe"))
        val bake = database.syncDao().plans().single()
        assertEquals(listOf("Saturday", "Basil"), listOf(bake.plan.title, bake.ingredients.single().name))
        assertEquals("photo", database.syncDao().photos().single().id)
        assertEquals(emptyList(), database.syncDao().toppingSets())
        assertEquals(sent, server.requests.size)

        // The phone's own change wins over one it didn't know of, also over a deletion.
        database.recipeDao().updateContent("both", "Mine", "{}", 9)
        database.recipeDao().updateContent("recipe", "Mine too", "{}", 9)
        server.change("recipe", "both") { JsonObject(it + ("title" to JsonPrimitive("Theirs"))) }
        server.change("recipe", "recipe") { null }
        sync()
        assertEquals(listOf("Mine", "Mine too"), listOf(titleOf("both"), titleOf("recipe")))
        assertEquals("Mine", server.contentOf("recipe", "both").getValue("title").jsonPrimitive.content)
        assertEquals("Mine too", server.contentOf("recipe", "recipe").getValue("title").jsonPrimitive.content)
    }

    @Test
    fun addsWhatIsOnTheServerToAnAppInUse() = runBlocking {
        addRecipe("r1")
        sync()
        useNewPhone()
        addRecipe("r2")
        sync()
        assertEquals(setOf("r1", "r2"), store.items().map { it.id }.toSet())
        assertEquals(setOf("r1", "r2"), server.documents.keys.map { it.second }.toSet())
    }

    @Test
    fun leavesNewerFormatsAloneUntilItCanReadThem() = runBlocking {
        addOneOfEach()
        addRecipe("r1")
        sync()
        server.change("plan", "bake", formatVersion = 2) { it }
        server.change("recipe", "r1") { JsonObject(it - "title") }
        server.change("recipe", "recipe") { JsonObject(it + ("title" to JsonPrimitive("Changed"))) }
        val documents = server.documents.toMap()
        useNewPhone()
        repeat(2) { assertEquals(SyncResult.Done(refusedCount = 3), engine.sync(address)) }
        assertEquals(setOf("recipe", "planned", "own", "set"), store.items().map { it.id }.toSet())
        assertEquals(documents, server.documents)

        // As if the app was updated.
        server.documents.replaceAll { key, document -> if (key.second == "bake") document.copy(formatVersion = 1) else document }
        assertEquals(SyncResult.Done(refusedCount = 1), engine.sync(address))
        assertEquals(setOf("recipe", "planned", "own", "set", "bake", "photo"), store.items().map { it.id }.toSet())
    }

    /** With an empty app. */
    private fun useNewPhone() {
        stop()
        context.deleteDatabase("kitchenlab.db")
        start()
    }

    private suspend fun titleOf(recipeId: String) = database.syncDao().recipes().single { it.recipe.id == recipeId }.recipe.title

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
