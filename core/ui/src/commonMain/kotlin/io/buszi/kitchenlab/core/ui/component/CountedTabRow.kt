package io.buszi.kitchenlab.core.ui.component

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

/** Underlined tabs for the first screen of a section, each with the number of its items. */
@Composable
fun CountedTabRow(
    tabs: List<CountedTab>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    SecondaryTabRow(selectedTabIndex = selectedIndex, modifier = modifier, containerColor = Color.Transparent) {
        tabs.forEachIndexed { index, tab ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag(tab.testTag),
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                TabLabel(tab)
            }
        }
    }
}

@Composable
private fun TabLabel(tab: CountedTab) {
    Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = tab.label,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (tab.count > 0) {
            Text(
                text = rememberNumberFormat().format(tab.count.toDouble(), decimals = 0),
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, PillShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
                    .testTag("${tab.testTag}_count"),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CountedTabRowPreview() {
    PreviewSurface {
        CountedTabRow(
            tabs = listOf(CountedTab("Baking", 2, "baking"), CountedTab("Plans", 12, "plans"), CountedTab("New plan", 0, "create")),
            selectedIndex = 1,
            onSelect = {},
        )
    }
}
