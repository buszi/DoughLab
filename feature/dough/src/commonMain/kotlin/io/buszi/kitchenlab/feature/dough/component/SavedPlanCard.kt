package io.buszi.kitchenlab.feature.dough.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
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
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.component.ProgressWave
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.pressShape
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.dough.DoughHomeRoute
import io.buszi.kitchenlab.feature.dough.model.SavedPlanCardUi
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.dough_plan_bake_at
import io.buszi.kitchenlab.feature.dough.resources.dough_plan_progress
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** A bake is filled with the colour of its category and shows how much is ready. A saved plan is only a template. */
@Composable
internal fun SavedPlanCard(plan: SavedPlanCardUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = plan.category.colors
    val interactions = remember { MutableInteractionSource() }
    val isBake = plan.bakeAt != null
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = plan.route != null,
        shape = pressShape(interactions),
        color = if (isBake) colors.container else MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = if (isBake) colors.onContainer else MaterialTheme.colorScheme.onSurface,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                plan.icon?.let {
                    ShapeIcon(
                        icon = painterResource(it),
                        color = if (isBake) colors.accent else colors.container,
                        tint = if (isBake) colors.onAccent else colors.onContainer,
                        size = 56.dp,
                        shape = plan.category.shape,
                        photoPath = plan.photoPath,
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(plan.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = plan.summary,
                        modifier = Modifier.testTag("saved_plan_summary"),
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = if (isBake) colors.onContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    plan.bakeAt?.let { BakeTime(it) }
                }
            }
            if (isBake && plan.ingredientCount > 0) Progress(plan)
        }
    }
}

@Composable
private fun BakeTime(bakeAt: Instant) {
    val dates = rememberDateFormat()
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(CoreRes.drawable.ic_schedule), contentDescription = null, Modifier.size(16.dp))
        Text(
            text = stringResource(Res.string.dough_plan_bake_at, dates.day(bakeAt), dates.time(bakeAt)),
            modifier = Modifier.testTag("active_plan_bake_time"),
            style = MaterialTheme.typography.labelLarge.tabular(),
        )
    }
}

@Composable
private fun Progress(plan: SavedPlanCardUi) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        ProgressWave(
            progress = plan.checkedCount.toFloat() / plan.ingredientCount,
            color = plan.category.colors.accent,
            trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(Res.string.dough_plan_progress, plan.checkedCount, plan.ingredientCount),
            modifier = Modifier.testTag("saved_plan_progress"),
            style = MaterialTheme.typography.labelLarge.tabular(),
        )
    }
}

@PreviewLightDark
@Composable
private fun SavedPlanCardPreview() {
    PreviewSurface {
        val plan = SavedPlanCardUi("1", "Friday Napoletana", "4 balls · 65%", checkedCount = 4, ingredientCount = 8, route = DoughHomeRoute, category = PlannerCategory.PIZZA, icon = CoreRes.drawable.ic_flour)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SavedPlanCard(plan, onClick = {})
            SavedPlanCard(plan.copy(bakeAt = Instant.parse("2026-12-26T18:00:00Z")), onClick = {})
        }
    }
}
