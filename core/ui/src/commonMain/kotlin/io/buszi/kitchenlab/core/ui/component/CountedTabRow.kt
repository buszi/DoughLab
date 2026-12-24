package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabIndicatorScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.math.floor

/**
 * Underlined tabs, each with the number of its items.
 *
 * @param position where the line is, as an index with a fraction, so that it can follow a finger swiping between the tabs.
 * Null makes it slide to the selected tab by itself.
 */
@Composable
fun CountedTabRow(
    tabs: List<CountedTab>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    position: (() -> Float)? = null,
) {
    val ownPosition by animateFloatAsState(selectedIndex.toFloat(), MaterialTheme.motionScheme.defaultSpatialSpec())
    SecondaryTabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier,
        containerColor = Color.Transparent,
        indicator = { TabLine(position ?: { ownPosition }) },
        divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
    ) {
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

/** Read only while laying out, so that a swipe doesn't recompose the tabs. */
@Composable
private fun TabIndicatorScope.TabLine(position: () -> Float) {
    Box(
        Modifier
            .tabIndicatorLayout { line, constraints, tabs ->
                val at = position().coerceIn(0f, tabs.lastIndex.toFloat())
                val from = tabs[floor(at).toInt()]
                val to = tabs[(floor(at).toInt() + 1).coerceAtMost(tabs.lastIndex)]
                val fraction = at - floor(at)
                val width = lerp(from.contentWidth, to.contentWidth, fraction)
                val center = lerp(from.left + from.width / 2, to.left + to.width / 2, fraction)
                val placeable = line.measure(Constraints.fixedWidth(width.roundToPx()))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeable.place((center - width / 2).roundToPx(), constraints.maxHeight - placeable.height)
                }
            }
            .height(4.dp)
            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)),
    )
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
