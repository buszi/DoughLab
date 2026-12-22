package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.math.roundToInt

/**
 * A large readout with a slider and optional quick picks.
 *
 * @param step the slider reports values rounded to this.
 * @param testTag prefix for the `_value`, `_slider` and `_preset_<number>` tags.
 */
@Composable
fun SliderCard(
    label: String,
    value: Double,
    valueText: @Composable (Double) -> String,
    range: ClosedFloatingPointRange<Double>,
    step: Double,
    onValueChange: (Double) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    presets: List<Double> = emptyList(),
) {
    val text = valueText(value)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(Spacing.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = text,
                    modifier = Modifier.testTag("${testTag}_value"),
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                )
            }
            val state = remember(range) {
                SliderState(value.toFloat(), trackRange = range.start.toFloat()..range.endInclusive.toFloat())
            }
            SideEffect { state.value = value.toFloat() }
            Slider(
                state = state,
                onValueChange = { raw ->
                    val steps = ((raw - range.start) / step).roundToInt()
                    // The second rounding removes binary noise such as 0.6000000000000001.
                    val rounded = ((range.start + steps * step) * 1000).roundToInt() / 1000.0
                    onValueChange(rounded.coerceIn(range))
                },
                modifier = Modifier.testTag("${testTag}_slider").semantics {
                    contentDescription = label
                    stateDescription = text
                },
                colors = SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            )
            if (presets.isNotEmpty()) PresetChips(presets, value, valueText, onValueChange, testTag)
        }
    }
}

@PreviewLightDark
@Composable
private fun SliderCardPreview() {
    PreviewSurface {
        SliderCard(
            label = "Hydration",
            value = 65.0,
            valueText = { "${it.toInt()}%" },
            range = 55.0..75.0,
            step = 1.0,
            onValueChange = {},
            testTag = "hydration",
            modifier = Modifier.padding(16.dp),
            presets = listOf(62.0, 65.0, 68.0, 70.0),
        )
    }
}
