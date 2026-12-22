package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.tabular

/** Quick picks for a number. Tagged `<testTag>_preset_<whole number>`. */
@Composable
fun PresetChips(
    presets: List<Double>,
    selected: Double,
    label: @Composable (Double) -> String,
    onSelect: (Double) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (preset in presets) {
            FilterChip(
                selected = preset == selected,
                onClick = { onSelect(preset) },
                label = { Text(label(preset), style = MaterialTheme.typography.labelLarge.tabular()) },
                modifier = Modifier.testTag("${testTag}_preset_${preset.toInt()}"),
                shape = PillShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
                border = null,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PresetChipsPreview() {
    PreviewSurface {
        PresetChips(listOf(62.0, 65.0, 68.0, 70.0), 65.0, { "${it.toInt()}%" }, {}, "preview", Modifier.padding(16.dp))
    }
}
