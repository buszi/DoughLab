package io.buszi.kitchenlab.feature.home.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.ProgressWave
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.pressShape
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_progress
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Something planned or being made, in the colours it has in its own section.
 *
 * @param isFilled false for what is no longer active, which stands out less.
 * @param times what happens when, as [Fact]s.
 */
@Composable
internal fun HomeItemCard(
    item: HomeItemUi,
    onOpen: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
    isFilled: Boolean = true,
    times: @Composable ColumnScope.() -> Unit,
) {
    val colors = item.look.colors
    val interactions = remember { MutableInteractionSource() }
    Surface(
        onClick = { item.route?.let(onOpen) },
        modifier = modifier.fillMaxWidth(),
        enabled = item.route != null,
        shape = pressShape(interactions),
        color = if (isFilled) colors.container else MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = if (isFilled) colors.onContainer else MaterialTheme.colorScheme.onSurface,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                item.look.icon?.let {
                    ShapeIcon(
                        icon = painterResource(it),
                        color = if (isFilled) colors.accent else colors.container,
                        tint = if (isFilled) colors.onAccent else colors.onContainer,
                        size = 56.dp,
                        shape = item.look.shape,
                        photoPath = item.photoPath,
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.title, Modifier.testTag("home_item_title"), style = MaterialTheme.typography.titleLarge)
                    if (item.summary.isNotEmpty()) Text(item.summary, style = MaterialTheme.typography.bodyMedium.tabular())
                    times()
                }
            }
            if (isFilled && item.ingredientCount > 0) Progress(item)
        }
    }
}

@Composable
private fun Progress(item: HomeItemUi) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressWave(
            progress = item.checkedCount.toFloat() / item.ingredientCount,
            color = item.look.colors.accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(Res.string.home_progress, item.checkedCount, item.ingredientCount),
            modifier = Modifier.testTag("home_item_progress"),
            style = MaterialTheme.typography.labelLarge.tabular(),
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeItemCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (isFilled in listOf(true, false)) {
                HomeItemCard(previewItem, onOpen = {}, isFilled = isFilled) { Fact("Sat 19:00", CoreRes.drawable.ic_schedule, "a") }
            }
        }
    }
}
