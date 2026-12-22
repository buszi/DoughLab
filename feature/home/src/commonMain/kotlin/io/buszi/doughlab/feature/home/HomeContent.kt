package io.buszi.doughlab.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import io.buszi.doughlab.core.model.planner.PlannerCategory
import io.buszi.doughlab.core.ui.component.DoughLabSearchBar
import io.buszi.doughlab.core.ui.component.MetricStripCard
import io.buszi.doughlab.core.ui.format.celsiusText
import io.buszi.doughlab.core.ui.format.durationText
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.resources.ic_check
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.feature.home.component.CategoryChips
import io.buszi.doughlab.feature.home.component.PlannerCard
import io.buszi.doughlab.feature.home.component.SavedPlanCard
import io.buszi.doughlab.feature.home.component.UpdateCard
import io.buszi.doughlab.feature.home.model.ActiveTimerUi
import io.buszi.doughlab.feature.home.model.HomeUiState
import io.buszi.doughlab.feature.home.model.PlannerCardUi
import io.buszi.doughlab.feature.home.model.SavedPlanCardUi
import io.buszi.doughlab.feature.home.resources.Res
import io.buszi.doughlab.feature.home.resources.home_no_results
import io.buszi.doughlab.feature.home.resources.home_saved_plans_empty
import io.buszi.doughlab.feature.home.resources.home_search_placeholder
import io.buszi.doughlab.feature.home.resources.home_section_active_plans
import io.buszi.doughlab.feature.home.resources.home_section_planners
import io.buszi.doughlab.feature.home.resources.home_section_saved_plans
import io.buszi.doughlab.feature.home.resources.home_timer_before_start
import kotlin.time.Instant
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.doughlab.core.ui.resources.Res as CoreRes

@Composable
internal fun HomeContent(
    uiState: HomeUiState,
    searchState: TextFieldState,
    onCategorySelect: (PlannerCategory?) -> Unit,
    onOpen: (route: NavKey) -> Unit,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Two columns on phones, more on wide screens, one in a narrow bubble.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = modifier,
        contentPadding = WindowInsets.safeDrawing
            .add(WindowInsets(left = Spacing.screenHorizontal, top = 16.dp, right = Spacing.screenHorizontal, bottom = 16.dp))
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        fullWidthItem("search") {
            DoughLabSearchBar(
                state = searchState,
                placeholder = stringResource(Res.string.home_search_placeholder),
                testTag = "home_search_bar",
            )
        }
        if (uiState.isLoading) return@LazyVerticalGrid

        uiState.appUpdate?.let { update ->
            fullWidthItem("app_update") { UpdateCard(update, onUpdateClick) }
        }
        fullWidthItem("categories") {
            CategoryChips(uiState.categories, uiState.selectedCategory, onCategorySelect)
        }
        uiState.activeTimer?.let { timer ->
            fullWidthItem("active_timer") {
                MetricStripCard(
                    stage = timer.stage ?: stringResource(Res.string.home_timer_before_start),
                    remaining = durationText(timer.remainingMinutes),
                    targetTemperature = timer.temperatureCelsius?.let { celsiusText(it) } ?: "–",
                    onClick = { timer.route?.let(onOpen) },
                    modifier = Modifier.testTag("home_active_fermentation_card"),
                )
            }
        }
        if (uiState.activePlans.isNotEmpty()) {
            sectionHeader(Res.string.home_section_active_plans)
            planCards(uiState.activePlans, onOpen, testTag = "active_plan_card")
        }
        if (uiState.planners.isNotEmpty()) {
            sectionHeader(Res.string.home_section_planners)
            items(uiState.planners, key = { it.id }) { planner ->
                PlannerCard(
                    title = planner.title,
                    subtitle = planner.subtitle,
                    icon = painterResource(planner.icon),
                    onClick = { onOpen(planner.route) },
                    modifier = Modifier.testTag("planner_card_${planner.id}"),
                )
            }
        }
        if (uiState.savedPlans.isNotEmpty()) {
            sectionHeader(Res.string.home_section_saved_plans)
            planCards(uiState.savedPlans, onOpen, testTag = "saved_plan_card")
        } else if (uiState.activePlans.isNotEmpty()) {
            return@LazyVerticalGrid
        } else if (!uiState.isFiltered) {
            sectionHeader(Res.string.home_section_saved_plans)
            message(Res.string.home_saved_plans_empty, testTag = "home_saved_plans_empty")
        } else if (uiState.planners.isEmpty()) {
            message(Res.string.home_no_results, testTag = "home_no_results")
        }
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

private fun LazyGridScope.planCards(plans: List<SavedPlanCardUi>, onOpen: (NavKey) -> Unit, testTag: String) {
    items(plans, key = { it.id }, span = { GridItemSpan(maxLineSpan) }) { plan ->
        SavedPlanCard(plan, onClick = { plan.route?.let(onOpen) }, Modifier.testTag(testTag))
    }
}

private fun LazyGridScope.sectionHeader(title: StringResource) = fullWidthItem(title.key) {
    Text(
        text = stringResource(title),
        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
}

private fun LazyGridScope.message(text: StringResource, testTag: String) = fullWidthItem(text.key) {
    Text(
        text = stringResource(text),
        modifier = Modifier.testTag(testTag),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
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
private fun HomeContentPreview() {
    PreviewSurface { HomeContent(previewState, rememberTextFieldState(), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun HomeContentNoResultsPreview() {
    PreviewSurface {
        HomeContent(
            uiState = previewState.copy(planners = emptyList(), activePlans = emptyList(), savedPlans = emptyList(), isFiltered = true),
            searchState = rememberTextFieldState("lasagne"),
            onCategorySelect = {},
            onOpen = {},
            onUpdateClick = {},
        )
    }
}
