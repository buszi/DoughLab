package io.buszi.kitchenlab.core.sync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.ktor.client.HttpClient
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
    private val address = SyncAddress("https://example.com", FakeServer.KEY)
    private lateinit var app: KoinApplication
    private val manager get() = app.koin.get<SyncManager>()

    @Before
    fun open() {
        context.deleteDatabase("kitchenlab.db")
        context.deleteSharedPreferences("sync")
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
            modules(SyncKoinModule().module, module { single { HttpClient(server.engine) }; single<SyncScheduler> { scheduler } })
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
        assertEquals(1, manager.observeWaitingCount().first())
        assertEquals(SyncResult.Done(0), manager.sync())
        assertEquals(0, manager.observeWaitingCount().first())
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

    private suspend fun waitUntil(condition: () -> Boolean) = withTimeout(10.seconds) { while (!condition()) delay(50) }
}
