package io.buszi.kitchenlab.feature.settings.sync

import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.sync.SyncAddress
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.sync.Waiting
import io.buszi.kitchenlab.feature.settings.sync.model.SyncUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class SyncViewModelTest {
    private val manager = FakeSyncManager()
    private val viewModel by lazy { SyncViewModel(manager, TimeCalculator(Clock.System, timeZoneProvider = { TimeZone.UTC })) }
    private val state get() = viewModel.uiState.value

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(body: TestScope.() -> Unit) = runTest(UnconfinedTestDispatcher()) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        body()
    }

    @Test
    fun connectsAndSyncsAtOnce() = test {
        viewModel.onEvent(SyncEvent.Connect(" example.com/ ", " key "))
        assertEquals(listOf(SyncAddress("https://example.com", "key")), manager.addresses)
        assertEquals(1, manager.syncCount)
        assertEquals(SyncUiState.Connected(SyncState("https://example.com"), Waiting(changes = 3)), state)

        viewModel.onEvent(SyncEvent.SyncPhotosNow)
        assertEquals(1, manager.photoSyncCount)

        viewModel.onEvent(SyncEvent.Disconnect)
        assertEquals(SyncUiState.Disconnected(), state)
    }

    @Test
    fun saysWhyItCannotConnect() = test {
        viewModel.onEvent(SyncEvent.Connect("http://example.com", "key"))
        assertEquals(SyncUiState.Disconnected(isAddressInvalid = true), state)
        assertEquals(emptyList(), manager.addresses)

        manager.failure = SyncFailure.WRONG_KEY
        viewModel.onEvent(SyncEvent.Connect("example.com", "key"))
        assertEquals(SyncUiState.Disconnected(failure = SyncFailure.WRONG_KEY), state)
        assertEquals(0, manager.syncCount)
    }
}
