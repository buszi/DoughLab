package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.ProgressPill
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.planned_for
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PlannedRecipeCard(planned: PlannedRecipeCardUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(planned.title, Modifier.testTag("planned_title"), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(Res.string.planned_for, dates.day(planned.plannedFor), dates.time(planned.plannedFor)),
                    modifier = Modifier.testTag("planned_time"),
                    style = MaterialTheme.typography.labelLarge.tabular(),
                )
            }
            ProgressPill(planned.checkedCount, planned.ingredientCount)
        }
    }
}

@PreviewLightDark
@Composable
private fun PlannedRecipeCardPreview() {
    PreviewSurface {
        PlannedRecipeCard(PlannedRecipeCardUi("1", "Barley with squash", Instant.parse("2026-12-26T18:00:00Z"), 3, 8), {}, Modifier.padding(16.dp))
    }
}
