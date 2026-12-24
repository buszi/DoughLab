package io.buszi.kitchenlab.feature.dough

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
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.component.MetricStripCard
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.component.rememberTabPagerState
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.navigation.growsInto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.archive
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.dough.component.CategoryChips
import io.buszi.kitchenlab.feature.dough.component.EmptyTab
import io.buszi.kitchenlab.feature.dough.component.DoughHomeTabs
import io.buszi.kitchenlab.feature.dough.component.PlannerCard
import io.buszi.kitchenlab.feature.dough.component.SavedPlanCard
import io.buszi.kitchenlab.feature.dough.model.ActiveTimerUi
import io.buszi.kitchenlab.feature.dough.model.DoughHomeTab
import io.buszi.kitchenlab.feature.dough.model.DoughHomeUiState
import io.buszi.kitchenlab.feature.dough.model.PlannerCardUi
import io.buszi.kitchenlab.feature.dough.model.SavedPlanCardUi
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.dough_search_placeholder
import io.buszi.kitchenlab.feature.dough.resources.dough_timer_before_start
import io.buszi.kitchenlab.feature.dough.resources.dough_title
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The search and tabs stay in place, and only the chosen list scrolls. The lists can be swiped sideways. */
@Composable
internal fun DoughHomeContent(
    uiState: DoughHomeUiState,
    searchState: TextFieldState,
    onCategorySelect: (PlannerCategory?) -> Unit,
    onTabSelect: (DoughHomeTab) -> Unit,
    onOpen: (route: NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // A low window, such as a phone on its side, needs the space for the list.
            if (LocalWindowInfo.current.containerDpSize.height >= 480.dp) {
                Text(
                    text = stringResource(Res.string.dough_title),
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal).semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            Row(Modifier.padding(start = Spacing.screenHorizontal, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                KitchenLabSearchBar(
                    state = searchState,
                    placeholder = stringResource(Res.string.dough_search_placeholder),
                    testTag = "home_search_bar",
                    modifier = Modifier.weight(1f),
                )
                IconButton({ onOpen(BakeArchiveRoute) }, IconButtonDefaults.shapes(), Modifier.padding(start = 4.dp).size(Spacing.minTouchTarget).testTag("btn_open_archive")) {
                    Icon(painterResource(CoreRes.drawable.ic_history), stringResource(CoreRes.string.archive), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (!uiState.isLoading) {
                CategoryChips(
                    categories = uiState.categories,
                    icons = uiState.categoryIcons,
                    selected = uiState.selectedCategory,
                    onSelect = onCategorySelect,
                )
            }
        }
        if (!uiState.isLoading) Tabs(uiState, onTabSelect, onOpen)
    }
}

@Composable
private fun Tabs(uiState: DoughHomeUiState, onTabSelect: (DoughHomeTab) -> Unit, onOpen: (route: NavKey) -> Unit) {
    val tabs = rememberTabPagerState(uiState.selectedTab.ordinal, DoughHomeTab.entries.size, onSelect = { onTabSelect(DoughHomeTab.entries[it]) })
    DoughHomeTabs(
        selected = DoughHomeTab.entries[tabs.selectedIndex],
        // All planners are always the same, so their number only says something in a search.
        countIn = { if (it == DoughHomeTab.CREATE && !uiState.isFiltered) 0 else uiState.countIn(it) },
        onSelect = { tabs.select(it.ordinal) },
        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        position = { tabs.position },
    )
    HorizontalPager(tabs.pagerState, Modifier.fillMaxSize(), key = { DoughHomeTab.entries[it].name }) { index ->
        val tab = DoughHomeTab.entries[index]
        if (uiState.countIn(tab) == 0) EmptyTabContent(tab, uiState, onOpen) else TabContent(tab, uiState, onOpen)
    }
}

@Composable
private fun TabContent(tab: DoughHomeTab, uiState: DoughHomeUiState, onOpen: (route: NavKey) -> Unit) {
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
        when (tab) {
            DoughHomeTab.BAKING -> {
                val timerRoute = uiState.activeTimer?.route
                uiState.activeTimer?.let { timer ->
                    fullWidthItem("active_timer") { ActiveTimerCard(timer, onOpen, itemMotion().growsInto(timerRoute, MaterialTheme.shapes.extraLarge)) }
                }
                // The timer's card opens the same bake, and only one of them can grow into it.
                planCards(uiState.activePlans, onOpen, testTag = "active_plan_card", growsInto = { it.takeIf { it != timerRoute } })
            }
            DoughHomeTab.PLANS -> planCards(uiState.savedPlans, onOpen, testTag = "saved_plan_card")
            DoughHomeTab.CREATE -> items(uiState.planners, key = { it.id }) { planner ->
                PlannerCard(
                    planner = planner,
                    onClick = { onOpen(planner.route) },
                    modifier = itemMotion().growsInto(planner.route).testTag("planner_card_${planner.id}"),
                )
            }
        }
    }
}

/** What the tab shows above its list, with the rest of the screen left to [EmptyTab]. */
@Composable
private fun EmptyTabContent(tab: DoughHomeTab, uiState: DoughHomeUiState, onOpen: (route: NavKey) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = Spacing.screenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (tab == DoughHomeTab.BAKING) uiState.activeTimer?.let { ActiveTimerCard(it, onOpen) }
        EmptyTab(tab, uiState, Modifier.weight(1f))
    }
}

@Composable
private fun ActiveTimerCard(timer: ActiveTimerUi, onOpen: (route: NavKey) -> Unit, modifier: Modifier = Modifier) {
    MetricStripCard(
        stage = timer.stage ?: stringResource(Res.string.dough_timer_before_start),
        remaining = durationText(timer.remainingMinutes),
        targetTemperature = timer.temperatureCelsius?.let { celsiusText(it) } ?: "–",
        onClick = { timer.route?.let(onOpen) },
        modifier = modifier.testTag("home_active_fermentation_card"),
    )
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable LazyGridItemScope.() -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

/** @param growsInto the route whose screen a card turns into when opened. */
private fun LazyGridScope.planCards(
    plans: List<SavedPlanCardUi>,
    onOpen: (NavKey) -> Unit,
    testTag: String,
    growsInto: (NavKey?) -> NavKey? = { it },
) {
    items(plans, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { plan ->
        SavedPlanCard(plan, onClick = { plan.route?.let(onOpen) }, itemMotion().growsInto(growsInto(plan.route)).testTag(testTag))
    }
}

private val previewState = DoughHomeUiState(
    isLoading = false,
    categories = listOf(PlannerCategory.PIZZA),
    categoryIcons = mapOf(PlannerCategory.PIZZA to CoreRes.drawable.ic_flour),
    planners = listOf(
        PlannerCardUi("napoletana", "Pizza Napoletana", "55–75% hydr.", CoreRes.drawable.ic_flour, DoughHomeRoute, PlannerCategory.PIZZA),
        PlannerCardUi("teglia", "Teglia alla Romana", "Any pan · 80% hydr.", CoreRes.drawable.ic_flour, DoughHomeRoute, PlannerCategory.PIZZA),
    ),
    activeTimer = ActiveTimerUi("In the fridge", remainingMinutes = 860, temperatureCelsius = 4.0, DoughHomeRoute),
    activePlans = listOf(
        SavedPlanCardUi("2", "Sunday Teglia", "2 pans · 80%", 9, 9, DoughHomeRoute, bakeAt = Instant.parse("2026-12-27T18:00:00Z"), PlannerCategory.FOCACCIA, CoreRes.drawable.ic_flour),
    ),
    savedPlans = listOf(SavedPlanCardUi("1", "Friday Napoletana", "4 balls · 65%", 4, 8, DoughHomeRoute, category = PlannerCategory.PIZZA, icon = CoreRes.drawable.ic_flour)),
)

@PreviewLightDark
@Composable
private fun DoughHomeBakingPreview() {
    PreviewSurface { DoughHomeContent(previewState.copy(selectedTab = DoughHomeTab.BAKING), rememberTextFieldState(), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun DoughHomePlansPreview() {
    PreviewSurface { DoughHomeContent(previewState.copy(selectedTab = DoughHomeTab.PLANS), rememberTextFieldState(), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun DoughHomeCreatePreview() {
    PreviewSurface { DoughHomeContent(previewState.copy(selectedTab = DoughHomeTab.CREATE), rememberTextFieldState(), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun DoughHomeResultsInOtherTabsPreview() {
    val uiState = previewState.copy(planners = emptyList(), activePlans = emptyList(), isFiltered = true)
    PreviewSurface { DoughHomeContent(uiState, rememberTextFieldState("friday"), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun DoughHomeNothingBakingPreview() {
    val uiState = previewState.copy(selectedTab = DoughHomeTab.BAKING, activeTimer = null, activePlans = emptyList())
    PreviewSurface { DoughHomeContent(uiState, rememberTextFieldState(), {}, {}, {}) }
}
