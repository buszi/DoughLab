package io.buszi.kitchenlab.feature.home

import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.feature.home.model.RelativeDay
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZoneContext

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    /** 23:30 in Warsaw, an hour ahead of UTC. */
    private var now = Instant.parse("2026-12-24T22:30:00Z")
    private var language = "en"
    private val bakes = MutableStateFlow(emptyList<HomeItemUi>())
    private val recipes = MutableStateFlow(emptyList<HomeItemUi>())
    private val appUpdater = FakeAppUpdater()
    private val syncManager = FakeSyncManager()

    private val viewModel by lazy {
        HomeViewModel(
            sources = HomeItemSources(listOf(FakeHomeItemSource(bakes, language = { language }), FakeHomeItemSource(recipes, language = { language }))),
            timeCalculator = TimeCalculator(
                clock = object : Clock { override fun now() = now },
                timeZoneProvider = { TimeZoneContext.System.get("Europe/Warsaw") },
            ),
            appUpdater = appUpdater,
            syncManager = syncManager,
        )
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(body: TestScope.() -> Unit) = runTest(UnconfinedTestDispatcher()) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        viewModel.loadTexts()
        body()
    }

    private val state get() = viewModel.uiState.value
    private val comingIds get() = state.comingUp.associate { day -> day.day to day.items.map { it.id } }

    @Test
    fun saysWhenNothingIsPlanned() = test {
        assertFalse(state.isLoading)
        assertTrue(state.isEmpty)
    }

    @Test
    fun warnsWhenSyncingHasFailedForDays() = test {
        val lastSyncedAt = now - 73.hours
        syncManager.state.value = SyncState("https://example.com", connectedAt = lastSyncedAt - 1.hours, lastSyncedAt = lastSyncedAt)
        assertNull(state.syncFailedSince)
        syncManager.state.update { it.copy(failure = SyncFailure.WRONG_KEY) }
        assertEquals(lastSyncedAt, state.syncFailedSince)
    }

    @Test
    fun loadsWithoutAnySection() = runTest {
        HomeItemSources(emptyList()).observeItems().collect { assertEquals(emptyList(), it) }
    }

    @Test
    fun putsBothSectionsInOneListByDay() = test {
        bakes.value = listOf(bake("bake", startsAt = now + 3.hours, bakeAt = now + 27.hours))
        recipes.value = listOf(item("tonight", at = now + 29.minutes), item("after midnight", at = now + 30.minutes), item("weekend", at = now + 24.5.hours))

        assertEquals(
            mapOf(
                RelativeDay.TODAY to listOf("tonight"),
                // The dough has to be started tomorrow, though it is baked a day later.
                RelativeDay.TOMORROW to listOf("after midnight", "bake"),
                RelativeDay.LATER to listOf("weekend"),
            ),
            comingIds,
        )
    }

    @Test
    fun aNewDayStartsAtMidnight() = test {
        recipes.value = listOf(item("1", at = now + 5.hours))
        assertEquals(mapOf(RelativeDay.TOMORROW to listOf("1")), comingIds)

        now += 30.minutes
        testScheduler.advanceTimeBy(1.minutes + 1.seconds)
        assertEquals(mapOf(RelativeDay.TODAY to listOf("1")), comingIds)
    }

    @Test
    fun showsTheCurrentStepAndFollowsTheClock() = test {
        bakes.value = listOf(bake("1", startsAt = now, bakeAt = now + 2.hours))
        state.current.single().run {
            assertEquals("mix", step?.title)
            assertEquals("rise", next?.title)
            assertEquals(60, remainingMinutes)
        }

        now += 2.hours
        testScheduler.advanceTimeBy(1.minutes + 1.seconds)
        state.current.single().run {
            assertEquals("bake", step?.title)
            assertNull(next)
            assertNull(remainingMinutes)
        }
        assertEquals(emptyList(), state.past)
    }

    @Test
    fun theTimerIsFirstEvenBeforeItsFirstStep() = test {
        bakes.value = listOf(
            bake("later", startsAt = now - 10.minutes, bakeAt = now + 5.hours),
            bake("sooner", startsAt = now - 50.minutes, bakeAt = now + 5.hours),
            bake("timer", startsAt = now + 10.minutes, bakeAt = now + 5.hours).copy(isTimerRunning = true),
        )

        assertEquals(listOf("timer", "sooner", "later"), state.current.map { it.item.id })
        assertNull(state.current.first().step)
        assertEquals(10, state.current.first().remainingMinutes)
        assertEquals(emptyList(), state.comingUp)
    }

    @Test
    fun asksHowItTurnedOutAnHourAfterItsTime() = test {
        recipes.value = listOf(item("old", at = now - 24.hours), item("hour ago", at = now - 1.hours), item("eating", at = now - 59.minutes))

        assertEquals(listOf("hour ago", "old"), state.past.map { it.id })
        assertEquals(listOf("eating"), state.current.map { it.item.id })
    }

    @Test
    fun countsWhatIsLeftToBuyForEverythingThatIsNotOver() = test {
        assertEquals(0, state.toBuyCount)
        bakes.value = listOf(item("1", at = now + 24.hours).copy(checkedCount = 1), item("over", at = now - 24.hours))
        recipes.value = listOf(item("2", at = now))

        assertEquals(5, state.toBuyCount)
    }

    @Test
    fun whatCannotBeReadIsStillListedByItsTime() = test {
        bakes.value = listOf(item("1", at = now + 24.hours).copy(route = null, ingredientCount = 0))

        assertEquals(mapOf(RelativeDay.TOMORROW to listOf("1")), comingIds)
    }

    @Test
    fun reloadsTextsInTheNewLanguage() = test {
        recipes.value = listOf(item("1", at = now + 5.hours))
        language = "pl"
        viewModel.loadTexts()

        assertEquals("pl", state.comingUp.single().items.single().summary)
    }

    @Test
    fun offersUpdate() = test {
        assertNull(state.appUpdate)

        appUpdater.availableUpdate.value = AppUpdate("1.0.7")
        assertEquals("1.0.7", state.appUpdate?.versionName)

        viewModel.onUpdateClick()
        assertEquals(true, state.appUpdate?.isDownloading)
    }

    private fun item(id: String, at: Instant) =
        HomeItemUi(id, id, summary = "", at, steps = emptyList(), checkedCount = 0, ingredientCount = 3, route = HomeRoute, look = FakeLook)

    /** It rises from an hour after the start. */
    private fun bake(id: String, startsAt: Instant, bakeAt: Instant) =
        item(id, bakeAt).copy(steps = listOf(HomeStepUi("mix", startsAt), HomeStepUi("rise", startsAt + 1.hours), HomeStepUi("bake", bakeAt)))
}
