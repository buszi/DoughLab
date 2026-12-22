package io.buszi.kitchenlab.feature.home.component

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
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.home.HomeRoute
import io.buszi.kitchenlab.feature.home.model.SavedPlanCardUi
import io.buszi.kitchenlab.feature.home.resources.Res
import io.buszi.kitchenlab.feature.home.resources.home_plan_bake_at
import io.buszi.kitchenlab.feature.home.resources.home_plan_progress
import kotlin.time.Instant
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
                plan.bakeAt?.let { bakeAt ->
                    val dates = rememberDateFormat()
                    Text(
                        text = stringResource(Res.string.home_plan_bake_at, dates.day(bakeAt), dates.time(bakeAt)),
                        modifier = Modifier.testTag("active_plan_bake_time"),
                        style = MaterialTheme.typography.labelLarge.tabular(),
                    )
                }
            }
            // A saved plan is only a template, so there is nothing to prepare until it is baked.
            if (plan.bakeAt != null && plan.ingredientCount > 0) {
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
}

@PreviewLightDark
@Composable
private fun SavedPlanCardPreview() {
    PreviewSurface {
        val plan = SavedPlanCardUi("1", "Friday Napoletana", "4 balls · 65%", checkedCount = 4, ingredientCount = 8, route = HomeRoute)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SavedPlanCard(plan, onClick = {})
            SavedPlanCard(plan.copy(bakeAt = Instant.parse("2026-12-26T18:00:00Z")), onClick = {})
        }
    }
}
