package io.buszi.kitchenlab.feature.dough

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.SessionStep
import io.buszi.kitchenlab.core.model.text.TextResolver
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.feature.dough.model.ActiveTimerUi
import io.buszi.kitchenlab.feature.dough.model.DoughHomeTab
import io.buszi.kitchenlab.feature.dough.model.DoughHomeUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalCoroutinesApi::class, InternalResourceApi::class)
class DoughHomeViewModelTest {

    private val plans = MutableStateFlow(
        listOf(plan("1", "napoletana", "Friday dinner"), plan("2", "bread", "Sunday loaf"), plan("3", "removed", "Old plan")),
    )
    private var language = "en"
    private var now = Instant.parse("2026-12-22T18:00:00Z")
    private val photos = FakePhotoRepository()
    private val sessionTracker = FakeSessionTracker()

    private val viewModel by lazy {
        DoughHomeViewModel(
            savedStateHandle = SavedStateHandle(),
            registry = PlannerRegistry(
                listOf(
                    FakePlanner("napoletana", PlannerCategory.PIZZA, tags = "naples"),
                    FakePlanner("teglia", PlannerCategory.PIZZA, tags = "pan"),
                    FakePlanner("bread", PlannerCategory.BREAD, tags = "loaf"),
                ),
            ),
            textResolver = object : TextResolver {
                override suspend fun resolve(resource: StringResource) = "$language-${resource.key}"
            },
            planRepository = FakePlanRepository(plans),
            photoRepository = photos,
            timeCalculator = TimeCalculator(
                clock = object : Clock { override fun now() = now },
                timeZoneProvider = { TimeZone.UTC },
            ),
            sessionTracker = sessionTracker,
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
    private fun DoughHomeUiState.plannerIds() = planners.map { it.id }
    private fun DoughHomeUiState.planIds() = savedPlans.map { it.id }

    @Test
    fun showsEverythingByDefault() = test {
        assertEquals(listOf("napoletana", "teglia", "bread"), state.plannerIds())
        assertEquals(listOf("1", "2", "3"), state.planIds())
        assertEquals(listOf(PlannerCategory.PIZZA, PlannerCategory.BREAD), state.categories)
        assertFalse(state.isLoading)
        assertFalse(state.isFiltered)
    }

    @Test
    fun plansAndTheirBakesShowThePictureOfThePlan() = test {
        plans.value += plan("bake", "napoletana", "Friday dinner").copy(targetBakeAt = now + 1.days, sourcePlanId = "1")
        photos.sourcePictures.value = mapOf("1" to "a.jpg")
        assertEquals(listOf("a.jpg", null, null), state.savedPlans.map { it.photoPath })
        assertEquals("a.jpg", state.activePlans.single().photoPath)
        photos.sourcePictures.value = emptyMap()
        assertNull(state.activePlans.single().photoPath)
    }

    @Test
    fun searchesPlannerTitlesAndTags() = test {
        viewModel.onQueryChange("teglia")
        assertEquals(listOf("teglia"), state.plannerIds())

        viewModel.onQueryChange("naples")
        assertEquals(listOf("napoletana"), state.plannerIds())
        assertTrue(state.isFiltered)

        viewModel.onQueryChange("")
        assertEquals(3, state.planners.size)
    }

    @Test
    fun searchesSavedPlansByTitleAndPlanner() = test {
        viewModel.onQueryChange("friday")
        assertEquals(listOf("1"), state.planIds())
        assertEquals(emptyList(), state.plannerIds())

        viewModel.onQueryChange("title_bread")
        assertEquals(listOf("2"), state.planIds())
    }

    @Test
    fun categoryFiltersPlannersAndPlans() = test {
        viewModel.onCategorySelect(PlannerCategory.BREAD)
        assertEquals(listOf("bread"), state.plannerIds())
        assertEquals(listOf("2"), state.planIds())

        viewModel.onCategorySelect(null)
        assertEquals(listOf("1", "2", "3"), state.planIds())
    }

    @Test
    fun reloadsTextsInTheNewLanguage() = test {
        language = "pl"
        viewModel.loadTexts()

        assertEquals("pl-title_napoletana", state.planners.first().title)
        assertEquals("pl-title_napoletana", state.savedPlans.first().summary)
    }

    @Test
    fun describesAndOpensPlansThroughTheirPlanner() = test {
        plans.value = listOf(plan("1", "bread", "Loaf", configJson = "2 loaves"), plan("2", "removed", "Old plan"))

        assertEquals("2 loaves", state.savedPlans.first().summary)
        assertEquals(FakePlanRoute("1"), state.savedPlans.first().route)
        assertNull(state.savedPlans.last().route)
    }

    @Test
    fun showsNewPlansAsTheyAreSaved() = test {
        plans.value += plan("4", "teglia", "Party")

        assertEquals(listOf("1", "2", "3", "4"), state.planIds())
    }

    @Test
    fun separatesPlansBeingBaked() = test {
        plans.value = listOf(
            plan("1", "teglia", "Sunday").copy(targetBakeAt = now + 90.minutes),
            plan("2", "teglia", "Party"),
            plan("3", "bread", "Loaf").copy(targetBakeAt = now + 10.minutes),
        )

        assertEquals(listOf("3", "1"), state.activePlans.map { it.id })
        assertEquals(FakePlanRoute("3", showTimeline = true), state.activePlans.first().route)
        assertEquals(listOf("2"), state.planIds())

        viewModel.onCategorySelect(PlannerCategory.BREAD)
        assertEquals(listOf("3"), state.activePlans.map { it.id })
    }

    @Test
    fun startsWhereThereIsSomethingToSee() {
        fun startingTab(vararg initial: SavedPlanSummary): DoughHomeTab {
            return DoughHomeViewModelTest().also { it.plans.value = initial.toList() }.run {
                var tab: DoughHomeTab? = null
                test { tab = state.selectedTab }
                tab!!
            }
        }
        val plan = plan("1", "teglia", "Party")
        assertEquals(DoughHomeTab.CREATE, startingTab())
        assertEquals(DoughHomeTab.PLANS, startingTab(plan))
        assertEquals(DoughHomeTab.BAKING, startingTab(plan, plan.copy(id = "2", targetBakeAt = now)))
    }

    @Test
    fun followsPlansSavedAndBakedOnOtherScreens() = test {
        viewModel.onTabSelect(DoughHomeTab.CREATE)
        plans.value += plan("4", "teglia", "Party")
        assertEquals(DoughHomeTab.PLANS, state.selectedTab)

        val bake = plan("5", "teglia", "Party").copy(targetBakeAt = now)
        plans.value += bake
        assertEquals(DoughHomeTab.BAKING, state.selectedTab)
        plans.value -= bake
        assertEquals(DoughHomeTab.PLANS, state.selectedTab)
    }

    @Test
    fun staysOnTheChosenTabOtherwise() = test {
        viewModel.onTabSelect(DoughHomeTab.BAKING)
        plans.value = plans.value.map { it.copy(checkedCount = 3) }.drop(1)
        assertEquals(DoughHomeTab.BAKING, state.selectedTab)

        viewModel.onQueryChange("sunday")
        assertEquals(DoughHomeTab.BAKING, state.selectedTab)
        assertTrue(state.hasMatchesOutside(state.selectedTab))
        viewModel.onQueryChange("sushi")
        assertFalse(state.hasMatchesOutside(state.selectedTab))
    }

    @Test
    fun showsTheRunningTimerAndFollowsTheClock() = test {
        assertNull(state.activeTimer)

        val steps = listOf(SessionStep("mix", now + 5.minutes), SessionStep("fridge", now + 10.minutes, 4.0), SessionStep("bake", now + 90.minutes))
        sessionTracker.start(FermentationSession("7", "bread", "Loaf", steps))
        assertEquals(ActiveTimerUi(null, 5, null, FakePlanRoute("7", showTimeline = true)), state.activeTimer)

        now += 10.minutes
        testScheduler.advanceTimeBy(1.minutes + 1.seconds)
        assertEquals(ActiveTimerUi("step-fridge", 80, 4.0, FakePlanRoute("7", showTimeline = true)), state.activeTimer)

        sessionTracker.stop()
        assertNull(state.activeTimer)
    }

    private fun plan(id: String, plannerId: String, title: String, configJson: String = "") =
        SavedPlanSummary(id, plannerId, title, targetBakeAt = null, configJson = configJson, ingredientCount = 8, checkedCount = 2)
}
