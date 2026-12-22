package io.buszi.doughlab.feature.home.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.PillShape
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import io.buszi.doughlab.feature.home.HomeRoute
import io.buszi.doughlab.feature.home.model.SavedPlanCardUi
import io.buszi.doughlab.feature.home.resources.Res
import io.buszi.doughlab.feature.home.resources.home_plan_progress
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavedPlanCard(plan: SavedPlanCardUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = plan.route != null,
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
                Text(plan.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = plan.summary,
                    modifier = Modifier.testTag("saved_plan_summary"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = stringResource(Res.string.home_plan_progress, plan.checkedCount, plan.ingredientCount),
                modifier = Modifier
                    .testTag("saved_plan_progress")
                    .background(MaterialTheme.colorScheme.secondaryContainer, PillShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SavedPlanCardPreview() {
    PreviewSurface {
        SavedPlanCard(
            plan = SavedPlanCardUi("1", "Friday Napoletana", "4 balls · 65%", checkedCount = 4, ingredientCount = 8, route = HomeRoute),
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
