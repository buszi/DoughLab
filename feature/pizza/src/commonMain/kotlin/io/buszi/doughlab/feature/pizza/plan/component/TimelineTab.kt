package io.buszi.doughlab.feature.pizza.plan.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.doughlab.core.ui.component.PrepTimelineItem
import io.buszi.doughlab.core.ui.format.celsiusText
import io.buszi.doughlab.core.ui.format.durationText
import io.buszi.doughlab.core.ui.format.rememberDateFormat
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.pizzaText
import io.buszi.doughlab.feature.pizza.plan.model.TimelineStepUi
import io.buszi.doughlab.feature.pizza.plan.previewPlan

@Composable
internal fun TimelineTab(steps: List<TimelineStepUi>, modifier: Modifier = Modifier) {
    val dates = rememberDateFormat()
    Column(modifier.testTag("timeline")) {
        steps.forEachIndexed { index, step ->
            PrepTimelineItem(
                time = dates.weekdayAndTime(step.startAt),
                title = pizzaText(step.titleKey),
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
    PreviewSurface { TimelineTab(previewPlan(PizzaConfig(PizzaStyle.NAPOLETANA)).steps, Modifier.padding(16.dp)) }
}
