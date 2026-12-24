package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.tab_dough
import io.buszi.kitchenlab.core.planner.resources.tab_timeline
import io.buszi.kitchenlab.core.planner.resources.tab_toppings
import io.buszi.kitchenlab.core.ui.component.CountedTab
import io.buszi.kitchenlab.core.ui.component.CountedTabRow
import io.buszi.kitchenlab.core.ui.component.rememberTabPagerState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.stringResource

/**
 * [header] scrolls away, the tabs stay at the top, and their pages can be swiped. Everything scrolls as one, so the
 * whole height of the screen is there to read.
 *
 * @param bottomPadding what the last row must be able to scroll clear of, besides the assistant button.
 * @param page the content of a tab, given its horizontal padding.
 */
@Composable
internal fun PlanPages(
    tab: PlanTab,
    onTabSelect: (PlanTab) -> Unit,
    header: @Composable () -> Unit,
    page: @Composable (tab: PlanTab, modifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 0.dp,
) {
    val tabs = rememberTabPagerState(tab.ordinal, PlanTab.entries.size, onSelect = { onTabSelect(PlanTab.entries[it]) })
    val listState = rememberLazyListState()
    var tabsHeight by remember { mutableIntStateOf(0) }
    // The page the list is scrolled in. The others wait at their top, even if this one is scrolled far down.
    var scrolledPage by remember { mutableIntStateOf(tab.ordinal) }

    LaunchedEffect(tabs, listState) {
        snapshotFlow { tabs.pagerState.settledPage }.collect { settled ->
            if (settled == scrolledPage) return@collect
            if (listState.hiddenPageHeight(tabsHeight) > 0) listState.requestScrollToItem(TABS_INDEX)
            scrolledPage = settled
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        // The tabs can stay at the top even above a short page.
        val minPageHeight = maxHeight - Spacing.minTouchTarget
        LazyColumn(Modifier.fillMaxSize(), listState, horizontalAlignment = Alignment.CenterHorizontally) {
            item(key = "header") {
                Column(
                    modifier = Modifier.widthIn(max = MAX_WIDTH).padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    header()
                }
            }
            stickyHeader(key = "tabs") {
                CountedTabRow(
                    tabs = PlanTab.entries.map { it.asCountedTab() },
                    selectedIndex = tabs.selectedIndex,
                    onSelect = tabs::select,
                    modifier = Modifier.background(MaterialTheme.colorScheme.background).onSizeChanged { tabsHeight = it.height },
                    position = { tabs.position },
                )
            }
            item(key = PAGES_KEY) {
                HorizontalPager(tabs.pagerState, Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minPageHeight)
                            .graphicsLayer { translationY = if (index == scrolledPage) 0f else listState.hiddenPageHeight(tabsHeight).toFloat() },
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        page(
                            PlanTab.entries[index],
                            Modifier
                                .widthIn(max = MAX_WIDTH)
                                .fillMaxWidth()
                                // Lets the last row scroll clear of the assistant button.
                                .padding(start = Spacing.screenHorizontal, top = 16.dp, end = Spacing.screenHorizontal, bottom = 88.dp + bottomPadding),
                        )
                    }
                }
            }
        }
    }
}

/** How much of the page is scrolled under the tabs. */
private fun LazyListState.hiddenPageHeight(tabsHeight: Int): Int {
    val pages = layoutInfo.visibleItemsInfo.find { it.key == PAGES_KEY } ?: return 0
    return (tabsHeight - pages.offset).coerceAtLeast(0)
}

@Composable
private fun PlanTab.asCountedTab() = when (this) {
    PlanTab.TOPPINGS -> CountedTab(stringResource(Res.string.tab_toppings), count = 0, "tab_toppings")
    PlanTab.DOUGH -> CountedTab(stringResource(Res.string.tab_dough), count = 0, "tab_dough")
    PlanTab.TIMELINE -> CountedTab(stringResource(Res.string.tab_timeline), count = 0, "tab_timeline")
}

private const val TABS_INDEX = 1
private const val PAGES_KEY = "pages"
private val MAX_WIDTH = 640.dp

@PreviewLightDark
@Composable
private fun PlanPagesPreview() {
    PreviewSurface { PlanPages(PlanTab.DOUGH, {}, header = { Text("Header") }, page = { tab, modifier -> Text(tab.name, modifier) }) }
}
