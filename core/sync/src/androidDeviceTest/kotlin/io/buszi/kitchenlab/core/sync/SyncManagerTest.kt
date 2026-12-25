package io.buszi.kitchenlab.core.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.ktor.client.HttpClient
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.ksp.generated.module

class SyncManagerTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val server = FakeServer()
    private val scheduler = FakeSyncScheduler()
    private val network = FakeSyncNetwork()
    private val folder = File(context.filesDir, "photos")
    private val address = SyncAddress("https://example.com", FakeServer.KEY)
    private lateinit var app: KoinApplication
    private val manager get() = app.koin.get<SyncManager>()

    @Before
    fun open() {
        context.deleteDatabase("kitchenlab.db")
        context.deleteSharedPreferences("sync")
        folder.deleteRecursively()
        start()
    }

    @After
    fun close() {
        stop()
        context.deleteDatabase("kitchenlab.db")
        context.deleteSharedPreferences("sync")
    }

    private fun start() {
        app = koinApplication {
            androidContext(context)
            allowOverride(true)
            modules(SyncKoinModule().module, module { single { HttpClient(server.engine) }; single<SyncScheduler> { scheduler }; single<SyncNetwork> { network } })
        }
    }

    private fun stop() {
        app.koin.get<AppDatabase>().close()
        app.close()
    }

    private suspend fun addRecipe(id: String) = app.koin.get<AppDatabase>().recipeDao().insertRecipe(RecipeEntity(id, "Barley", "{}", 1, 2))

    @Test
    fun staysConnectedAndRemembersHowTheLastSyncWent() = runBlocking {
        assertNull(manager.sync())
        assertEquals(SyncFailure.WRONG_KEY, manager.connect(address.copy(key = "wrong")))
        assertNull(manager.state.value.serverUrl)

        assertNull(manager.connect(address))
        addRecipe("r1")
        assertEquals(1, manager.observeWaiting().first().changes)
        assertEquals(SyncResult.Done(0), manager.sync())
        assertEquals(Waiting(needsWifi = true), manager.observeWaiting().first())
        val lastSyncedAt = assertNotNull(manager.state.value.lastSyncedAt)
        server.isOffline = true
        manager.sync()

        stop()
        start()
        val state = manager.state.value
        assertEquals(listOf("https://example.com", lastSyncedAt, SyncFailure.UNREACHABLE, false), listOf(state.serverUrl, state.lastSyncedAt, state.failure, state.isSyncing))
        server.isOffline = false
        manager.sync()
        assertNull(manager.state.value.failure)

        manager.disconnect()
        stop()
        start()
        assertEquals(SyncState(), manager.state.value)
    }

    @Test
    fun schedulesASyncOnlyAfterRealChanges() = runBlocking {
        val watching = launch { manager.syncAfterChanges() }
        addRecipe("before")
        delay(2.seconds)
        assertFalse(scheduler.isDaily)

        manager.connect(address)
        waitUntil { scheduler.soonCount == 1 }
        assertTrue(scheduler.isDaily)
        manager.sync()
        delay(2.seconds)
        assertEquals(1, scheduler.soonCount)

        addRecipe("after")
        waitUntil { scheduler.soonCount == 2 }
        watching.cancel()
    }

    /** A bake with these photos. */
    private suspend fun addPhotos(vararg ids: String) {
        val database = app.koin.get<AppDatabase>()
        database.planDao().savePlan(SavedPlanEntity("bake", "pizza_napoletana", "Friday", 5, "{}", 1, 2, "[]"), emptyList())
        folder.mkdirs()
        for (id in ids) File(folder, "$id.jpg").writeText("Photo $id")
        database.photoDao().addToBake("bake", ids.toList())
    }

    private suspend fun waiting() = manager.observeWaiting().first()

    @Test
    fun photosWaitForWifiUntilTheUserSendsThem() = runBlocking {
        manager.connect(address)
        addPhotos("a", "b")
        assertEquals(SyncResult.Done(0), manager.sync())
        assertEquals(Waiting(photosToSend = 2, needsWifi = true), waiting())
        assertEquals(emptySet(), server.photos.keys)
        assertEquals(listOf(false), scheduler.photoSyncs)

        server.photosUntilLost = 1
        assertEquals(SyncResult.Failed(SyncFailure.UNREACHABLE), manager.syncPhotosNow())
        assertEquals(1, waiting().photosToSend)
        // The user's wish goes on in the background.
        assertTrue(true in scheduler.photoSyncs)
        server.photosUntilLost = 1
        assertEquals(SyncResult.Done(0), manager.sync(photosOnAnyNetwork = true))
        assertEquals(mapOf("a" to "Photo a", "b" to "Photo b"), server.photos.mapValues { it.value.decodeToString() })
        assertEquals(0, waiting().photos)

        val count = scheduler.photoSyncs.size
        network.unmetered.value = true
        manager.sync()
        assertEquals(count, scheduler.photoSyncs.size)
    }

    @Test
    fun missingFilesAreCopiedAndNeverTakenForDeletions() = runBlocking {
        network.unmetered.value = true
        manager.connect(address)
        addPhotos("a", "b", "c")
        manager.sync()
        val documents = server.documents.toMap()

        // A new phone, which is not on Wi-Fi at first.
        network.unmetered.value = false
        stop()
        context.deleteDatabase("kitchenlab.db")
        folder.deleteRecursively()
        start()
        manager.sync()
        assertEquals(Waiting(photosToGet = 3, needsWifi = true), waiting())
        // As at each start of the app.
        app.koin.get<PhotoRepository>().cleanUp()
        network.unmetered.value = true
        server.photosUntilLost = 1
        assertEquals(SyncResult.Failed(SyncFailure.UNREACHABLE), manager.sync())
        assertEquals(1, folder.list()?.size)
        server.photosUntilLost = Int.MAX_VALUE
        assertEquals(SyncResult.Done(0), manager.sync())
        assertEquals(listOf("Photo a", "Photo b", "Photo c"), listOf("a", "b", "c").map { File(folder, "$it.jpg").readText() })
        assertEquals(0, waiting().photos)
        assertEquals(documents, server.documents)

        // The server lost one and the phone another. One that is gone on both sides stays known.
        server.photos -= listOf("a", "c")
        for (id in listOf("b", "c")) File(folder, "$id.jpg").delete()
        app.koin.get<PhotoRepository>().cleanUp()
        assertEquals(SyncResult.Done(0), manager.sync())
        assertEquals(setOf("a", "b"), server.photos.keys)
        assertEquals(setOf("a.jpg", "b.jpg"), folder.list().orEmpty().toSet())
        assertEquals(documents, server.documents)

        // Only the user deletes photos.
        app.koin.get<PhotoRepository>().change(PhotoChange.Delete("b"))
        manager.sync()
        assertNull(server.documents.getValue("photo" to "b").content)
        assertEquals(setOf("a.jpg"), folder.list().orEmpty().toSet())
    }

    private suspend fun waitUntil(condition: () -> Boolean) = withTimeout(10.seconds) { while (!condition()) delay(50) }
}
