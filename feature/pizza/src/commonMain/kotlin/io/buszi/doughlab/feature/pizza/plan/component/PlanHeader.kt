package io.buszi.doughlab.feature.pizza.plan.component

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.ui.format.percentText
import io.buszi.doughlab.core.ui.format.rememberDateFormat
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.theme.PillShape
import io.buszi.doughlab.core.ui.theme.Spacing
import io.buszi.doughlab.core.ui.theme.tabular
import io.buszi.doughlab.feature.pizza.calculator.component.batchText
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.model.PlanTimer
import io.buszi.doughlab.feature.pizza.plan.previewPlan
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.preferment_biga
import io.buszi.doughlab.feature.pizza.resources.schedule_start_and_bake
import io.buszi.doughlab.feature.pizza.resources.timer_notifications_off
import io.buszi.doughlab.feature.pizza.resources.timer_start
import io.buszi.doughlab.feature.pizza.resources.timer_stop
import org.jetbrains.compose.resources.stringResource

/** What the plan makes and when, and its live timer. */
@Composable
internal fun PlanHeader(
    plan: PlanDetailUiState.Ready,
    areNotificationsOff: Boolean,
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
                Chip(batchText(config), testTag = "plan_batch")
                Chip(percentText(config.hydrationPercent), testTag = "plan_hydration")
                if (config.usesBiga) Chip(stringResource(Res.string.preferment_biga), testTag = "plan_biga")
            }
        }
        if (plan.steps.isNotEmpty()) {
            val dates = rememberDateFormat()
            Text(
                text = stringResource(
                    Res.string.schedule_start_and_bake,
                    dates.weekdayAndTime(plan.steps.first().startAt),
                    dates.weekdayAndTime(plan.steps.last().startAt),
                ),
                modifier = Modifier.testTag("plan_schedule"),
                style = MaterialTheme.typography.labelLarge.tabular(),
            )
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
    val plan = previewPlan(PizzaConfig(PizzaStyle.NAPOLETANA))
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PlanHeader(plan, areNotificationsOff = false, onStartTimer = {}, onStopTimer = {})
            PlanHeader(plan.copy(timer = PlanTimer.RUNNING), areNotificationsOff = true, onStartTimer = {}, onStopTimer = {})
        }
    }
}
