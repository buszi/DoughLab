package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.planned_progress
import org.jetbrains.compose.resources.stringResource

/** How many ingredients of a planned recipe are ready. Shows nothing if it has none. */
@Composable
internal fun ProgressPill(checkedCount: Int, ingredientCount: Int, modifier: Modifier = Modifier) {
    if (ingredientCount == 0) return
    Text(
        text = stringResource(Res.string.planned_progress, checkedCount, ingredientCount),
        modifier = modifier
            .testTag("planned_progress")
            .background(MaterialTheme.colorScheme.secondaryContainer, PillShape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelSmall.tabular(),
        color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}

@PreviewLightDark
@Composable
private fun ProgressPillPreview() {
    PreviewSurface { ProgressPill(3, 8, Modifier.padding(16.dp)) }
}
