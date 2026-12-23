package io.buszi.kitchenlab.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.SessionStep
import io.buszi.kitchenlab.core.model.text.TextResolver
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.feature.home.model.ActiveTimerUi
import io.buszi.kitchenlab.feature.home.model.HomeTab
import io.buszi.kitchenlab.feature.home.model.HomeUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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
class HomeViewModelTest {

    private val plans = MutableStateFlow(
        listOf(plan("1", "napoletana", "Friday dinner"), plan("2", "bread", "Sunday loaf"), plan("3", "removed", "Old plan")),
    )
    private var language = "en"
    private var now = Instant.parse("2026-12-22T18:00:00Z")
    private val sessionTracker = FakeSessionTracker()
    private val appUpdater = FakeAppUpdater()

    private val viewModel by lazy {
        HomeViewModel(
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
            timeCalculator = TimeCalculator(
                clock = object : Clock { override fun now() = now },
                timeZoneProvider = { TimeZone.UTC },
            ),
            sessionTracker = sessionTracker,
            appUpdater = appUpdater,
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
    private fun HomeUiState.plannerIds() = planners.map { it.id }
    private fun HomeUiState.planIds() = savedPlans.map { it.id }

    @Test
    fun showsEverythingByDefault() = test {
        assertEquals(listOf("napoletana", "teglia", "bread"), state.plannerIds())
        assertEquals(listOf("1", "2", "3"), state.planIds())
        assertEquals(listOf(PlannerCategory.PIZZA, PlannerCategory.BREAD), state.categories)
        assertFalse(state.isLoading)
        assertFalse(state.isFiltered)
    }

    @Test
    fun offersUpdate() = test {
        assertNull(state.appUpdate)

        appUpdater.availableUpdate.value = AppUpdate("1.0.7")
        assertEquals("1.0.7", state.appUpdate?.versionName)

        viewModel.onUpdateClick()
        assertEquals(true, state.appUpdate?.isDownloading)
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
        fun startingTab(vararg initial: SavedPlanSummary): HomeTab {
            return HomeViewModelTest().also { it.plans.value = initial.toList() }.run {
                var tab: HomeTab? = null
                test { tab = state.selectedTab }
                tab!!
            }
        }
        val plan = plan("1", "teglia", "Party")
        assertEquals(HomeTab.CREATE, startingTab())
        assertEquals(HomeTab.PLANS, startingTab(plan))
        assertEquals(HomeTab.BAKING, startingTab(plan, plan.copy(id = "2", targetBakeAt = now)))
    }

    @Test
    fun followsPlansSavedAndBakedOnOtherScreens() = test {
        viewModel.onTabSelect(HomeTab.CREATE)
        plans.value += plan("4", "teglia", "Party")
        assertEquals(HomeTab.PLANS, state.selectedTab)

        val bake = plan("5", "teglia", "Party").copy(targetBakeAt = now)
        plans.value += bake
        assertEquals(HomeTab.BAKING, state.selectedTab)
        plans.value -= bake
        assertEquals(HomeTab.PLANS, state.selectedTab)
    }

    @Test
    fun staysOnTheChosenTabOtherwise() = test {
        viewModel.onTabSelect(HomeTab.BAKING)
        plans.value = plans.value.map { it.copy(checkedCount = 3) }.drop(1)
        assertEquals(HomeTab.BAKING, state.selectedTab)

        viewModel.onQueryChange("sunday")
        assertEquals(HomeTab.BAKING, state.selectedTab)
        assertTrue(state.hasMatchesInOtherTabs)
        viewModel.onQueryChange("sushi")
        assertFalse(state.hasMatchesInOtherTabs)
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

    private class FakePlanner(override val id: String, override val category: PlannerCategory, tags: String) : PlannerDescriptor {
        override val titleRes = string("title_$id")
        override val subtitleRes = string("subtitle")
        override val iconRes = Res.drawable.ic_check
        override val searchTagsRes = listOf(string(tags))
        override val route = object : NavKey {}

        override fun planRoute(planId: String, showTimeline: Boolean) = FakePlanRoute(planId, showTimeline)
        override suspend fun stepTitle(titleKey: String) = "step-$titleKey"
        override suspend fun stepShortTitle(titleKey: String) = error("Not used")
        override suspend fun ingredientName(nameKey: String) = error("Not used")
        override suspend fun describePlan(configJson: String) = configJson.ifEmpty { null }

        private fun string(key: String) = StringResource(key, key, emptySet())
    }

    private data class FakePlanRoute(val planId: String, val showTimeline: Boolean = false) : NavKey

    private class FakePlanRepository(private val plans: Flow<List<SavedPlanSummary>>) : PlanRepository {
        override fun observePlans() = plans
        override fun observeFinishedBakes(): Flow<List<SavedPlanSummary>> = error("Not used")
        override fun observeLastBakeWithResult(planId: String): Flow<SavedPlanSummary?> = error("Not used")
        override fun observePlan(planId: String): Flow<SavedPlan?> = error("Not used")
        override suspend fun createPlan(draft: PlanDraft): String = error("Not used")
        override suspend fun updatePlan(plan: SavedPlan) = error("Not used")
        override suspend fun startBake(planId: String, bakeAt: Instant) = error("Not used")
        override suspend fun finishBake(bakeId: String) = error("Not used")
        override suspend fun setBakeResult(bakeId: String, result: CookingResult) = error("Not used")
        override suspend fun addIngredient(planId: String, ingredient: IngredientItem) = error("Not used")
        override suspend fun setIngredientChecked(ingredientId: String, checked: Boolean) = error("Not used")
        override suspend fun deleteIngredient(ingredientId: String) = error("Not used")
        override suspend fun deletePlan(planId: String) = error("Not used")
    }
}
