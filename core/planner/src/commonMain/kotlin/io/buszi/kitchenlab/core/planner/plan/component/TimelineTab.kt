package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.model.PlanLook
import io.buszi.kitchenlab.core.planner.plan.model.TimelineStepUi
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.timeline_after
import io.buszi.kitchenlab.core.planner.resources.timeline_start
import io.buszi.kitchenlab.core.ui.component.PrepTimelineItem
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TimelineTab(steps: List<TimelineStepUi>, names: Map<String, String>, look: PlanLook, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    Column(modifier.testTag("timeline")) {
        steps.forEachIndexed { index, step ->
            PrepTimelineItem(
                time = step.startAt?.let { dates.weekdayAndTime(it) } ?: offsetText(step.offsetMinutes),
                title = names[step.titleKey] ?: step.titleKey,
                status = step.status,
                icon = look.iconOf(step.titleKey),
                modifier = Modifier.testTag(step.titleKey),
                duration = step.durationMinutes?.let { durationText(it) },
                temperature = step.temperatureCelsius?.let { celsiusText(it) },
                progress = step.progress,
                isFirst = index == 0,
                isLast = index == steps.lastIndex,
            )
        }
    }
}

/** How far into the preparation a step begins, for plans without dates. */
@Composable
private fun offsetText(minutes: Int): String =
    if (minutes == 0) stringResource(Res.string.timeline_start) else stringResource(Res.string.timeline_after, durationText(minutes))

@PreviewLightDark
@Composable
private fun TimelineTabPreview() {
    val plan = previewPlan(PreviewDoughConfig())
    val savedPlan = previewPlan(PreviewDoughConfig(), isBaking = false)
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(32.dp)) {
            TimelineTab(plan.steps, plan.names, plan.look)
            TimelineTab(savedPlan.steps, savedPlan.names, savedPlan.look)
        }
    }
}
