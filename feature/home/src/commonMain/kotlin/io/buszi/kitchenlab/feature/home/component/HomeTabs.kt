package io.buszi.kitchenlab.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.home.model.HomeTab
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_tab_baking
import io.buszi.kitchenlab.feature.home.resources.home_tab_create
import io.buszi.kitchenlab.feature.home.resources.home_tab_plans
import org.jetbrains.compose.resources.stringResource

/** @param countIn the number shown next to the tab's name, or 0 for none. */
@Composable
internal fun HomeTabs(
    selected: HomeTab,
    countIn: (HomeTab) -> Int,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    SecondaryTabRow(selectedTabIndex = selected.ordinal, modifier = modifier, containerColor = Color.Transparent) {
        for (tab in HomeTab.entries) {
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("home_tab_${tab.name.lowercase()}"),
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                TabLabel(tab, countIn(tab))
            }
        }
    }
}

@Composable
private fun TabLabel(tab: HomeTab, count: Int) {
    val name = when (tab) {
        HomeTab.BAKING -> Res.string.home_tab_baking
        HomeTab.PLANS -> Res.string.home_tab_plans
        HomeTab.CREATE -> Res.string.home_tab_create
    }
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(name),
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (count > 0) {
            Text(
                text = rememberNumberFormat().format(count.toDouble(), decimals = 0),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, PillShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
                    .testTag("home_tab_${tab.name.lowercase()}_count"),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeTabsPreview() {
    PreviewSurface {
        HomeTabs(HomeTab.PLANS, countIn = { if (it == HomeTab.CREATE) 0 else 12 }, onSelect = {})
    }
}
