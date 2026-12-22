package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.metric_remaining
import io.buszi.kitchenlab.core.ui.resources.metric_stage
import io.buszi.kitchenlab.core.ui.resources.metric_target_temperature
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.stringResource

/** Active fermentation banner, laid out like the Android 17 Live Update. Values arrive formatted. */
@Composable
fun MetricStripCard(
    stage: String,
    remaining: String,
    targetTemperature: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
    ) {
        Row(Modifier.height(IntrinsicSize.Min).padding(vertical = Spacing.cardPadding)) {
            Metric(stringResource(Res.string.metric_stage), stage, "metric_stage")
            Hairline()
            Metric(stringResource(Res.string.metric_remaining), remaining, "metric_remaining")
            Hairline()
            Metric(stringResource(Res.string.metric_target_temperature), targetTemperature, "metric_target_temperature")
        }
    }
}

@Composable
private fun RowScope.Metric(label: String, value: String, testTag: String) {
    Column(
        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = value,
            modifier = Modifier.testTag(testTag),
            style = MaterialTheme.typography.titleMedium.tabular(),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Hairline() {
    VerticalDivider(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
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
