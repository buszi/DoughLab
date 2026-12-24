package io.buszi.kitchenlab.core.ui.component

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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.resources.ic_thermostat
import io.buszi.kitchenlab.core.ui.resources.metric_remaining
import io.buszi.kitchenlab.core.ui.resources.metric_stage
import io.buszi.kitchenlab.core.ui.resources.metric_target_temperature
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Active fermentation banner with the same values as the Android 17 Live Update. They arrive formatted.
 *
 * @param title what the timer is for, where that isn't clear from the screen.
 */
@Composable
fun MetricStripCard(
    stage: String,
    remaining: String,
    targetTemperature: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    val interactions = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = pressShape(interactions, corner = 32.dp),
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        interactionSource = interactions,
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (title != null) Text(title, Modifier.testTag("metric_title"), style = MaterialTheme.typography.titleMedium)
            Metric(stringResource(Res.string.metric_stage), stage, "metric_stage", MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                Metric(
                    label = stringResource(Res.string.metric_remaining),
                    value = remaining,
                    testTag = "metric_remaining",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.weight(1f),
                    icon = Res.drawable.ic_schedule,
                )
                Metric(
                    label = stringResource(Res.string.metric_target_temperature),
                    value = targetTemperature,
                    testTag = "metric_target_temperature",
                    style = MaterialTheme.typography.headlineLarge,
                    icon = Res.drawable.ic_thermostat,
                )
            }
        }
    }
}

@Composable
private fun Metric(
    label: String,
    value: String,
    testTag: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
) {
    Column(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) Icon(painterResource(icon), contentDescription = null, Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        RollingText(value, Modifier.testTag(testTag), style = style.tabular())
    }
}

@PreviewLightDark
@Composable
private fun MetricStripCardPreview() {
    PreviewSurface {
        MetricStripCard(
            stage = "Cold ferment",
            remaining = "14h 20m",
            targetTemperature = "4°C",
            onClick = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
