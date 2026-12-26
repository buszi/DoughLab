package io.buszi.kitchenlab.feature.settings.trash

import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.DeletedItem
import io.buszi.kitchenlab.core.database.trash.ItemDescription
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.trash.TrashEntry
import io.buszi.kitchenlab.core.sync.trash.TrashProblem
import io.buszi.kitchenlab.core.sync.trash.TrashState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class TrashViewModelTest {
    private val manager = FakeTrashManager()
    private val viewModel by lazy { TrashViewModel(manager, PlannerRegistry(emptyList())) }
    private val state get() = viewModel.uiState.value

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(body: TestScope.() -> Unit) = runTest(UnconfinedTestDispatcher()) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        manager.state.value = TrashState(listOf(entry(SyncKind.RECIPE, ItemType.RECIPE), entry(SyncKind.TAG, ItemType.TAG), entry(SyncKind.TOPPING_SET, ItemType.TOPPING_SET)), isLoading = false)
        body()
    }

    /** All have the same id, as items of different kinds may. */
    private fun entry(kind: SyncKind, type: ItemType) =
        TrashEntry(DeletedItem(kind, "id", null, "{}", Instant.fromEpochMilliseconds(1)), ItemDescription(type, "Barley"), isOnPhone = true)

    private fun id(type: ItemType) = state.items.single { it.type == type }.id
    private fun types() = state.items.map { it.type }

    @Test
    fun bringsBackAndDeletesOnlyTheChosenItem() = test {
        assertEquals(listOf("Barley", "Barley", "Barley"), state.items.map { it.name })
        viewModel.onEvent(TrashEvent.BringBack(id(ItemType.TAG)))
        assertEquals(listOf(ItemType.RECIPE, ItemType.TOPPING_SET), types())
        viewModel.onEvent(TrashEvent.DeleteForGood(id(ItemType.RECIPE)))
        assertEquals(listOf(ItemType.TOPPING_SET), types())
        viewModel.onEvent(TrashEvent.Empty)
        assertEquals(emptyList(), types())
    }

    @Test
    fun saysWhatWentWrongUntilTheNextTry() = test {
        manager.problem = TrashProblem.Server(SyncFailure.UNREACHABLE)
        viewModel.onEvent(TrashEvent.Empty)
        assertEquals(TrashProblem.Server(SyncFailure.UNREACHABLE), state.problem)
        assertEquals(3, state.items.size)
        viewModel.onEvent(TrashEvent.Retry)
        assertEquals(1, manager.refreshCount)
        assertNull(state.problem)
    }

    @Test
    fun doesOneThingAtATime() = test {
        manager.gate = CompletableDeferred()
        viewModel.onEvent(TrashEvent.BringBack(id(ItemType.TAG)))
        assertTrue(state.isWorking)
        viewModel.onEvent(TrashEvent.Empty)
        manager.gate.complete(Unit)
        assertEquals(listOf(ItemType.RECIPE, ItemType.TOPPING_SET), types())
        assertEquals(false, state.isWorking)
    }
}
