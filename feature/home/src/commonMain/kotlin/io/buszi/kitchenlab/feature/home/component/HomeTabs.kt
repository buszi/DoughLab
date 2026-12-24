package io.buszi.kitchenlab.feature.home.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.CountedTab
import io.buszi.kitchenlab.core.ui.component.CountedTabRow
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.home.model.HomeTab
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_tab_baking
import io.buszi.kitchenlab.feature.home.resources.home_tab_create
import io.buszi.kitchenlab.feature.home.resources.home_tab_plans
import org.jetbrains.compose.resources.stringResource

/**
 * @param countIn the number shown next to the tab's name, or 0 for none.
 * @param position see [CountedTabRow].
 */
@Composable
internal fun HomeTabs(
    selected: HomeTab,
    countIn: (HomeTab) -> Int,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
    position: (() -> Float)? = null,
) {
    CountedTabRow(
        tabs = HomeTab.entries.map { CountedTab(stringResource(it.label), countIn(it), "home_tab_${it.name.lowercase()}") },
        selectedIndex = selected.ordinal,
        onSelect = { onSelect(HomeTab.entries[it]) },
        modifier = modifier,
        position = position,
    )
}

private val HomeTab.label
    get() = when (this) {
        HomeTab.BAKING -> Res.string.home_tab_baking
        HomeTab.PLANS -> Res.string.home_tab_plans
        HomeTab.CREATE -> Res.string.home_tab_create
    }

@PreviewLightDark
@Composable
private fun HomeTabsPreview() {
    PreviewSurface {
        HomeTabs(HomeTab.PLANS, countIn = { if (it == HomeTab.CREATE) 0 else 12 }, onSelect = {})
    }
}
