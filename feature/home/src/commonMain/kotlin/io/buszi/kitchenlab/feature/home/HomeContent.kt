package io.buszi.kitchenlab.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.component.MetricStripCard
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.archive
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.home.component.CategoryChips
import io.buszi.kitchenlab.feature.home.component.EmptyTab
import io.buszi.kitchenlab.feature.home.component.HomeTabs
import io.buszi.kitchenlab.feature.home.component.PlannerCard
import io.buszi.kitchenlab.feature.home.component.SavedPlanCard
import io.buszi.kitchenlab.feature.home.component.UpdateCard
import io.buszi.kitchenlab.feature.home.model.ActiveTimerUi
import io.buszi.kitchenlab.feature.home.model.HomeTab
import io.buszi.kitchenlab.feature.home.model.HomeUiState
import io.buszi.kitchenlab.feature.home.model.PlannerCardUi
import io.buszi.kitchenlab.feature.home.model.SavedPlanCardUi
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_search_placeholder
import io.buszi.kitchenlab.feature.home.resources.home_timer_before_start
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The search and tabs stay in place, and only the chosen list scrolls. */
@Composable
internal fun HomeContent(
    uiState: HomeUiState,
    searchState: TextFieldState,
    onCategorySelect: (PlannerCategory?) -> Unit,
    onTabSelect: (HomeTab) -> Unit,
    onOpen: (route: NavKey) -> Unit,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keeps how far each tab was scrolled.
    val tabStates = rememberSaveableStateHolder()

    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(Modifier.padding(start = Spacing.screenHorizontal, end = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                KitchenLabSearchBar(
                    state = searchState,
                    placeholder = stringResource(Res.string.home_search_placeholder),
                    testTag = "home_search_bar",
                    modifier = Modifier.weight(1f),
                )
                IconButton({ onOpen(BakeArchiveRoute) }, Modifier.padding(start = 4.dp).size(Spacing.minTouchTarget).testTag("btn_open_archive")) {
                    Icon(painterResource(CoreRes.drawable.ic_history), stringResource(CoreRes.string.archive), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (!uiState.isLoading) {
                CategoryChips(
                    categories = uiState.categories,
                    selected = uiState.selectedCategory,
                    onSelect = onCategorySelect,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
                )
                HomeTabs(
                    selected = uiState.selectedTab,
                    // All planners are always the same, so their number only says something in a search.
                    countIn = { if (it == HomeTab.CREATE && !uiState.isFiltered) 0 else uiState.countIn(it) },
                    onSelect = onTabSelect,
                )
            }
        }
        if (!uiState.isLoading) {
            if (uiState.countIn(uiState.selectedTab) == 0) {
                EmptyTabContent(uiState, onOpen, onUpdateClick)
            } else {
                tabStates.SaveableStateProvider(uiState.selectedTab.name) {
                    HomeTabContent(uiState, onOpen, onUpdateClick)
                }
            }
        }
    }
}

@Composable
private fun HomeTabContent(uiState: HomeUiState, onOpen: (route: NavKey) -> Unit, onUpdateClick: () -> Unit) {
    // Two columns on phones, more on wide screens, one in a narrow bubble.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .add(WindowInsets(left = Spacing.screenHorizontal, top = 16.dp, right = Spacing.screenHorizontal, bottom = 16.dp))
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.appUpdate?.let { update ->
            fullWidthItem("app_update") { UpdateCard(update, onUpdateClick) }
        }
        when (uiState.selectedTab) {
            HomeTab.BAKING -> {
                uiState.activeTimer?.let { timer ->
                    fullWidthItem("active_timer") { ActiveTimerCard(timer, onOpen) }
                }
                planCards(uiState.activePlans, onOpen, testTag = "active_plan_card")
            }
            HomeTab.PLANS -> planCards(uiState.savedPlans, onOpen, testTag = "saved_plan_card")
            HomeTab.CREATE -> items(uiState.planners, key = { it.id }) { planner ->
                PlannerCard(
                    title = planner.title,
                    subtitle = planner.subtitle,
                    icon = painterResource(planner.icon),
                    onClick = { onOpen(planner.route) },
                    modifier = Modifier.testTag("planner_card_${planner.id}"),
                )
            }
        }
    }
}

/** What the tab shows above its list, with the rest of the screen left to [EmptyTab]. */
@Composable
private fun EmptyTabContent(uiState: HomeUiState, onOpen: (route: NavKey) -> Unit, onUpdateClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = Spacing.screenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.appUpdate?.let { UpdateCard(it, onUpdateClick) }
        if (uiState.selectedTab == HomeTab.BAKING) uiState.activeTimer?.let { ActiveTimerCard(it, onOpen) }
        EmptyTab(uiState, Modifier.weight(1f))
    }
}

@Composable
private fun ActiveTimerCard(timer: ActiveTimerUi, onOpen: (route: NavKey) -> Unit) {
    MetricStripCard(
        stage = timer.stage ?: stringResource(Res.string.home_timer_before_start),
        remaining = durationText(timer.remainingMinutes),
        targetTemperature = timer.temperatureCelsius?.let { celsiusText(it) } ?: "–",
        onClick = { timer.route?.let(onOpen) },
        modifier = Modifier.testTag("home_active_fermentation_card"),
    )
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

private fun LazyGridScope.planCards(plans: List<SavedPlanCardUi>, onOpen: (NavKey) -> Unit, testTag: String) {
    items(plans, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { plan ->
        SavedPlanCard(plan, onClick = { plan.route?.let(onOpen) }, Modifier.testTag(testTag))
    }
}

private val previewState = HomeUiState(
    isLoading = false,
    categories = listOf(PlannerCategory.PIZZA),
    planners = listOf(
        PlannerCardUi("napoletana", "Pizza Napoletana", "55–75% hydr.", CoreRes.drawable.ic_check, HomeRoute),
        PlannerCardUi("teglia", "Teglia alla Romana", "Any pan · 80% hydr.", CoreRes.drawable.ic_check, HomeRoute),
    ),
    activeTimer = ActiveTimerUi("In the fridge", remainingMinutes = 860, temperatureCelsius = 4.0, HomeRoute),
    activePlans = listOf(
        SavedPlanCardUi("2", "Sunday Teglia", "2 pans · 80%", 9, 9, HomeRoute, bakeAt = Instant.parse("2026-12-27T18:00:00Z")),
    ),
    savedPlans = listOf(SavedPlanCardUi("1", "Friday Napoletana", "4 balls · 65%", 4, 8, HomeRoute)),
)

@PreviewLightDark
@Composable
private fun HomeBakingPreview() {
    PreviewSurface { HomeContent(previewState.copy(selectedTab = HomeTab.BAKING), rememberTextFieldState(), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun HomePlansPreview() {
    PreviewSurface { HomeContent(previewState.copy(selectedTab = HomeTab.PLANS), rememberTextFieldState(), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun HomeCreatePreview() {
    PreviewSurface { HomeContent(previewState.copy(selectedTab = HomeTab.CREATE), rememberTextFieldState(), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun HomeResultsInOtherTabsPreview() {
    val uiState = previewState.copy(planners = emptyList(), activePlans = emptyList(), isFiltered = true)
    PreviewSurface { HomeContent(uiState, rememberTextFieldState("friday"), {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun HomeNothingBakingPreview() {
    val uiState = previewState.copy(selectedTab = HomeTab.BAKING, activeTimer = null, activePlans = emptyList())
    PreviewSurface { HomeContent(uiState, rememberTextFieldState(), {}, {}, {}, {}) }
}
