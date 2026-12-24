package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanTimer
import io.buszi.kitchenlab.core.planner.plan.previewArchivedBake
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_start
import io.buszi.kitchenlab.core.planner.resources.plan_duration
import io.buszi.kitchenlab.core.planner.resources.preferment_biga
import io.buszi.kitchenlab.core.planner.resources.schedule_start_and_bake
import io.buszi.kitchenlab.core.planner.resources.timer_notifications_off
import io.buszi.kitchenlab.core.planner.resources.timer_start
import io.buszi.kitchenlab.core.planner.resources.timer_stop
import io.buszi.kitchenlab.core.planner.text.batchText
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** What the plan makes and how long it takes. While it is being baked, also when, and its live timer. */
@Composable
internal fun PlanHeader(
    plan: PlanDetailUiState.Ready,
    areNotificationsOff: Boolean,
    onScheduleBake: () -> Unit,
    onFinishBake: () -> Unit,
    onStartTimer: () -> Unit,
    onStopTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        plan.config?.let { config ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Chip(batchText(config.batch), testTag = "plan_batch")
                Chip(percentText(config.hydrationPercent), testTag = "plan_hydration")
                if (config.usesBiga) Chip(stringResource(Res.string.preferment_biga), testTag = "plan_biga")
            }
        }
        plan.archived?.let {
            Text(
                text = rememberDateFormat().dayAndYear(it.cookedAt),
                modifier = Modifier.testTag("plan_baked_on"),
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
        }
        val startAt = plan.steps.firstOrNull()?.startAt
        val bakeAt = plan.steps.lastOrNull()?.startAt
        if (startAt != null && bakeAt != null) {
            val dates = rememberDateFormat()
            Text(
                text = stringResource(Res.string.schedule_start_and_bake, dates.weekdayAndTime(startAt), dates.weekdayAndTime(bakeAt)),
                modifier = Modifier.testTag("plan_schedule"),
                style = MaterialTheme.typography.labelLarge.tabular(),
            )
        } else if (plan.steps.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.plan_duration, durationText(plan.steps.last().offsetMinutes)),
                modifier = Modifier.testTag("plan_duration"),
                style = MaterialTheme.typography.labelLarge.tabular(),
            )
            Button(
                onClick = onScheduleBake,
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_start_baking"),
            ) {
                Text(stringResource(Res.string.bake_start))
            }
        }
        when (plan.timer) {
            PlanTimer.UNAVAILABLE -> Unit
            PlanTimer.READY -> Button(
                onClick = onStartTimer,
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_start_live_timer"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
            ) {
                Text(stringResource(Res.string.timer_start))
            }
            PlanTimer.RUNNING -> OutlinedButton(
                onClick = onStopTimer,
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_stop_live_timer"),
            ) {
                Text(stringResource(Res.string.timer_stop))
            }
        }
        if (plan.isBaking) {
            TextButton(
                onClick = onFinishBake,
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_finish_bake"),
            ) {
                Text(stringResource(CoreRes.string.finish))
            }
        }
        if (plan.timer == PlanTimer.RUNNING && areNotificationsOff) {
            Text(
                text = stringResource(Res.string.timer_notifications_off),
                modifier = Modifier.testTag("timer_notifications_off"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Chip(text: String, testTag: String) {
    Text(
        text = text,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow, PillShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag),
        style = MaterialTheme.typography.labelLarge.tabular(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@PreviewLightDark
@Composable
private fun PlanHeaderPreview() {
    val plan = previewPlan(PreviewDoughConfig())
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PreviewHeader(previewPlan(PreviewDoughConfig(), isBaking = false))
            PreviewHeader(plan)
            PreviewHeader(previewArchivedBake)
            PreviewHeader(plan.copy(timer = PlanTimer.RUNNING), areNotificationsOff = true)
        }
    }
}

@Composable
private fun PreviewHeader(plan: PlanDetailUiState.Ready, areNotificationsOff: Boolean = false) {
    PlanHeader(plan, areNotificationsOff, onScheduleBake = {}, onFinishBake = {}, onStartTimer = {}, onStopTimer = {})
}
