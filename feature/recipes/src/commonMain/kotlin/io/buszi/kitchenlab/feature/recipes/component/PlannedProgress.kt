package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.ProgressWave
import io.buszi.kitchenlab.core.ui.component.RollingText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.look.RecipeTone
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.planned_progress
import org.jetbrains.compose.resources.stringResource

/** How many ingredients of a planned recipe are ready, on a card in the colour of its [tone]. Shows nothing if it has none. */
@Composable
internal fun PlannedProgress(checkedCount: Int, ingredientCount: Int, tone: RecipeTone, modifier: Modifier = Modifier) {
    if (ingredientCount == 0) return
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressWave(
            progress = checkedCount.toFloat() / ingredientCount,
            color = tone.colors.accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.weight(1f),
        )
        RollingText(
            text = stringResource(Res.string.planned_progress, checkedCount, ingredientCount),
            modifier = Modifier.testTag("planned_progress"),
            style = MaterialTheme.typography.labelLarge.tabular(),
        )
    }
}

@PreviewLightDark
@Composable
private fun PlannedProgressPreview() {
    PreviewSurface {
        Surface(color = RecipeTone.GREEN.colors.container) { PlannedProgress(3, 8, RecipeTone.GREEN, Modifier.padding(16.dp)) }
    }
}
