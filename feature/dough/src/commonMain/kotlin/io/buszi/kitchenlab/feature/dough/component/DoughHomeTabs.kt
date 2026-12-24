package io.buszi.kitchenlab.feature.dough.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.CountedTab
import io.buszi.kitchenlab.core.ui.component.CountedTabRow
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.dough.model.DoughHomeTab
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.dough_tab_baking
import io.buszi.kitchenlab.feature.dough.resources.dough_tab_create
import io.buszi.kitchenlab.feature.dough.resources.dough_tab_plans
import org.jetbrains.compose.resources.stringResource

/**
 * @param countIn the number shown next to the tab's name, or 0 for none.
 * @param position see [CountedTabRow].
 */
@Composable
internal fun DoughHomeTabs(
    selected: DoughHomeTab,
    countIn: (DoughHomeTab) -> Int,
    onSelect: (DoughHomeTab) -> Unit,
    modifier: Modifier = Modifier,
    position: (() -> Float)? = null,
) {
    CountedTabRow(
        tabs = DoughHomeTab.entries.map { CountedTab(stringResource(it.label), countIn(it), "home_tab_${it.name.lowercase()}") },
        selectedIndex = selected.ordinal,
        onSelect = { onSelect(DoughHomeTab.entries[it]) },
        modifier = modifier,
        position = position,
    )
}

private val DoughHomeTab.label
    get() = when (this) {
        DoughHomeTab.BAKING -> Res.string.dough_tab_baking
        DoughHomeTab.PLANS -> Res.string.dough_tab_plans
        DoughHomeTab.CREATE -> Res.string.dough_tab_create
    }

@PreviewLightDark
@Composable
private fun DoughHomeTabsPreview() {
    PreviewSurface {
        DoughHomeTabs(DoughHomeTab.PLANS, countIn = { if (it == DoughHomeTab.CREATE) 0 else 12 }, onSelect = {})
    }
}
