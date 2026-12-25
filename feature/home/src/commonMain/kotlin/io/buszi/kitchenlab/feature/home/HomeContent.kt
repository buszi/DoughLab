package io.buszi.kitchenlab.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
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
import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.MetricStripCard
import io.buszi.kitchenlab.core.ui.component.PartTitle
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.format.DateFormat
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.navigation.growsInto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.resources.ic_star
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.home.component.HomeItemCard
import io.buszi.kitchenlab.feature.home.component.PreviewLook
import io.buszi.kitchenlab.feature.home.component.ShoppingCard
import io.buszi.kitchenlab.feature.home.component.SyncWarningCard
import io.buszi.kitchenlab.feature.home.component.UpdateCard
import io.buszi.kitchenlab.feature.home.component.previewItem
import io.buszi.kitchenlab.feature.home.component.previewNow
import io.buszi.kitchenlab.feature.home.model.CurrentItemUi
import io.buszi.kitchenlab.feature.home.model.HomeDayUi
import io.buszi.kitchenlab.feature.home.model.HomeUiState
import io.buszi.kitchenlab.feature.home.model.RelativeDay
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_before_start
import io.buszi.kitchenlab.feature.home.resources.home_coming_up
import io.buszi.kitchenlab.feature.home.resources.home_empty
import io.buszi.kitchenlab.feature.home.resources.home_empty_hint
import io.buszi.kitchenlab.feature.home.resources.home_next_step
import io.buszi.kitchenlab.feature.home.resources.home_now
import io.buszi.kitchenlab.feature.home.resources.home_open_dough
import io.buszi.kitchenlab.feature.home.resources.home_open_recipes
import io.buszi.kitchenlab.feature.home.resources.home_past
import io.buszi.kitchenlab.feature.home.resources.home_step_at
import io.buszi.kitchenlab.feature.home.resources.home_settings
import io.buszi.kitchenlab.feature.home.resources.home_title
import io.buszi.kitchenlab.feature.home.resources.home_today
import io.buszi.kitchenlab.feature.home.resources.home_tomorrow
import io.buszi.kitchenlab.feature.home.resources.ic_settings
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** One list for the whole app: what is being made, what comes next and what waits for its result. */
@Composable
internal fun HomeContent(
    uiState: HomeUiState,
    onOpen: (route: NavKey) -> Unit,
    onOpenDough: () -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSync: () -> Unit,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().testTag("home_screen")) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                .padding(start = Spacing.screenHorizontal, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // A low window, such as a phone on its side, needs the space for the list.
            val isLow = LocalWindowInfo.current.containerDpSize.height < 480.dp
            if (isLow) {
                Spacer(Modifier.weight(1f))
            } else {
                Text(
                    text = stringResource(Res.string.home_title),
                    modifier = Modifier.weight(1f).padding(top = 16.dp, bottom = 4.dp).semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            IconButton(onOpenSettings, IconButtonDefaults.shapes(), Modifier.padding(top = if (isLow) 0.dp else 12.dp).testTag("btn_open_settings")) {
                Icon(painterResource(Res.drawable.ic_settings), stringResource(Res.string.home_settings))
            }
        }
        when {
            uiState.isLoading -> Unit
            uiState.isEmpty -> NothingPlanned(uiState, onOpenDough, onOpenRecipes, onOpenSync, onUpdateClick)
            else -> Items(uiState, onOpen, onOpenSync, onUpdateClick)
        }
    }
}

@Composable
private fun Items(uiState: HomeUiState, onOpen: (NavKey) -> Unit, onOpenSync: () -> Unit, onUpdateClick: () -> Unit) {
    val dates = rememberDateFormat()
    // One column on phones, more on wide screens.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        modifier = Modifier.fillMaxSize().testTag("home_list"),
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .add(WindowInsets(left = Spacing.screenHorizontal, right = Spacing.screenHorizontal, bottom = 16.dp))
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.appUpdate?.let { fullWidthItem("app_update") { UpdateCard(it, onUpdateClick, itemMotion()) } }
        uiState.syncFailedSince?.let { fullWidthItem("sync_warning") { SyncWarningCard(it, dates, onOpenSync, itemMotion()) } }
        if (uiState.current.isNotEmpty()) {
            fullWidthItem("now") { PartTitle(stringResource(Res.string.home_now), itemMotion(), CoreRes.drawable.ic_schedule, spaceAbove = 8.dp) }
            items(uiState.current, key = { it.item.id }) { CurrentCard(it, uiState.now, dates, onOpen, itemMotion()) }
        }
        if (uiState.toBuyCount > 0) {
            fullWidthItem("shopping") { ShoppingCard(uiState.toBuyCount, { onOpen(ShoppingRoute) }, itemMotion().growsInto(ShoppingRoute)) }
        }
        if (uiState.comingUp.isNotEmpty()) {
            fullWidthItem("coming_up") { PartTitle(stringResource(Res.string.home_coming_up), itemMotion(), CoreRes.drawable.ic_event, spaceAbove = 8.dp) }
            for (day in uiState.comingUp) {
                fullWidthItem("day_${dates.dayAndYear(day.date)}") { DayTitle(day, dates, itemMotion()) }
                items(day.items, key = { it.id }) { item ->
                    HomeItemCard(item, onOpen, itemMotion().growsInto(item.route).testTag("home_coming_card")) { ComingTimes(item, dates) }
                }
            }
        }
        if (uiState.past.isNotEmpty()) {
            fullWidthItem("past") { PartTitle(stringResource(Res.string.home_past), itemMotion(), CoreRes.drawable.ic_star, spaceAbove = 8.dp) }
            items(uiState.past, key = { it.id }) { item ->
                HomeItemCard(item, onOpen, itemMotion().growsInto(item.route).testTag("home_past_card"), isFilled = false) {
                    Fact("${dates.day(item.at)}, ${dates.time(item.at)}", CoreRes.drawable.ic_event, "home_item_time")
                }
            }
        }
    }
}

private fun LazyGridScope.fullWidthItem(key: String, content: @Composable LazyGridItemScope.() -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun DayTitle(day: HomeDayUi, dates: DateFormat, modifier: Modifier = Modifier) {
    Text(
        text = when (day.day) {
            RelativeDay.TODAY -> stringResource(Res.string.home_today)
            RelativeDay.TOMORROW -> stringResource(Res.string.home_tomorrow)
            RelativeDay.LATER -> dates.day(day.date)
        },
        modifier = modifier.testTag("home_day").semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun CurrentCard(current: CurrentItemUi, now: Instant?, dates: DateFormat, onOpen: (NavKey) -> Unit, modifier: Modifier = Modifier) {
    val item = current.item
    if (item.isTimerRunning && current.remainingMinutes != null) {
        MetricStripCard(
            stage = current.step?.title ?: stringResource(Res.string.home_before_start),
            remaining = durationText(current.remainingMinutes),
            targetTemperature = current.step?.temperatureCelsius?.let { celsiusText(it) } ?: "–",
            onClick = { item.route?.let(onOpen) },
            modifier = modifier.growsInto(item.route, MaterialTheme.shapes.extraLarge).testTag("home_timer_card"),
            title = item.title,
        )
        return
    }
    HomeItemCard(item, onOpen, modifier.growsInto(item.route).testTag("home_now_card")) {
        current.step?.let { Text(it.title, Modifier.testTag("home_current_step"), style = MaterialTheme.typography.titleMedium) }
        val next = current.next
        if (next != null) {
            Fact(stringResource(Res.string.home_next_step, next.title, dates.timeSeenFrom(now, next.startAt)), CoreRes.drawable.ic_schedule, "home_next_step")
        } else {
            Fact(dates.time(item.at), CoreRes.drawable.ic_schedule, "home_item_time")
        }
    }
}

/** The day is in the heading, so only a last step on another day needs its own. */
@Composable
private fun ComingTimes(item: HomeItemUi, dates: DateFormat) {
    val first = item.steps.firstOrNull()
    val last = item.steps.lastOrNull()
    if (first == null || last == null) {
        Fact(dates.time(item.at), CoreRes.drawable.ic_schedule, "home_item_time")
        return
    }
    Fact(stringResource(Res.string.home_step_at, first.title, dates.time(first.startAt)), CoreRes.drawable.ic_schedule, "home_first_step")
    if (last != first) {
        Fact(stringResource(Res.string.home_step_at, last.title, dates.timeSeenFrom(first.startAt, last.startAt)), CoreRes.drawable.ic_event, "home_last_step")
    }
}

/** With the weekday if it isn't the day of [from]. */
private fun DateFormat.timeSeenFrom(from: Instant?, instant: Instant): String =
    if (from != null && dayAndYear(from) == dayAndYear(instant)) time(instant) else weekdayAndTime(instant)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NothingPlanned(uiState: HomeUiState, onOpenDough: () -> Unit, onOpenRecipes: () -> Unit, onOpenSync: () -> Unit, onUpdateClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = Spacing.screenHorizontal, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.appUpdate?.let { UpdateCard(it, onUpdateClick) }
        uiState.syncFailedSince?.let { SyncWarningCard(it, rememberDateFormat(), onOpenSync) }
        EmptyState(
            icon = painterResource(CoreRes.drawable.ic_event),
            title = stringResource(Res.string.home_empty),
            modifier = Modifier.weight(1f).testTag("home_empty"),
            hint = stringResource(Res.string.home_empty_hint),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(onOpenDough, ButtonDefaults.shapes(), Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_open_dough")) {
                Text(stringResource(Res.string.home_open_dough))
            }
            FilledTonalButton(onOpenRecipes, ButtonDefaults.shapes(), Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_open_recipes")) {
                Text(stringResource(Res.string.home_open_recipes))
            }
        }
    }
}

private val previewState = HomeUiState(
    isLoading = false,
    now = previewNow,
    current = listOf(
        CurrentItemUi(previewItem.copy(isTimerRunning = true), previewItem.steps[1], previewItem.steps[2], remainingMinutes = 860),
        CurrentItemUi(
            previewItem.copy(id = "2", title = "Focaccia for lunch", look = PreviewLook(PlannerCategory.FOCACCIA)),
            previewItem.steps[0],
            previewItem.steps[1],
            remainingMinutes = 20,
        ),
    ),
    comingUp = listOf(
        HomeDayUi(RelativeDay.TODAY, previewNow, listOf(previewItem.copy(id = "3", title = "Barley with squash", summary = "", steps = emptyList(), at = previewNow + 1.hours, look = PreviewLook(PlannerCategory.PASTA)))),
        HomeDayUi(RelativeDay.LATER, previewNow + 3.days, listOf(previewItem.copy(id = "4", title = "Sunday Teglia"))),
    ),
    toBuyCount = 14,
    past = listOf(previewItem.copy(id = "5", title = "Tuesday soup", at = previewNow - 2.days)),
)

@PreviewLightDark
@Composable
private fun HomePreview() {
    PreviewSurface { HomeContent(previewState.copy(syncFailedSince = previewNow - 4.days), {}, {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun HomeNothingPlannedPreview() {
    PreviewSurface { HomeContent(HomeUiState(isLoading = false, appUpdate = AppUpdate("2.4.0")), {}, {}, {}, {}, {}, {}) }
}
