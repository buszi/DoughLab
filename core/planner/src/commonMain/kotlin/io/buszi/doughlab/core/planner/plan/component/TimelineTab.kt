package io.buszi.doughlab.core.planner.plan.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.planner.plan.model.TimelineStepUi
import io.buszi.doughlab.core.planner.plan.previewPlan
import io.buszi.doughlab.core.planner.preview.PreviewDoughConfig
import io.buszi.doughlab.core.ui.component.PrepTimelineItem
import io.buszi.doughlab.core.ui.format.celsiusText
import io.buszi.doughlab.core.ui.format.durationText
import io.buszi.doughlab.core.ui.format.rememberDateFormat
import io.buszi.doughlab.core.ui.preview.PreviewSurface

@Composable
internal fun TimelineTab(steps: List<TimelineStepUi>, names: Map<String, String>, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    Column(modifier.testTag("timeline")) {
        steps.forEachIndexed { index, step ->
            PrepTimelineItem(
                time = dates.weekdayAndTime(step.startAt),
                title = names[step.titleKey] ?: step.titleKey,
                status = step.status,
                modifier = Modifier.testTag(step.titleKey),
                duration = step.durationMinutes?.let { durationText(it) },
                temperature = step.temperatureCelsius?.let { celsiusText(it) },
                isFirst = index == 0,
                isLast = index == steps.lastIndex,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TimelineTabPreview() {
    val plan = previewPlan(PreviewDoughConfig())
    PreviewSurface { TimelineTab(plan.steps, plan.names, Modifier.padding(16.dp)) }
}
