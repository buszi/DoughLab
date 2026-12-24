package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular

/** Buttons with quick picks for a number. Tagged `<testTag>_preset_<whole number>`. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
            ToggleButton(
                checked = preset == selected,
                onCheckedChange = { onSelect(preset) },
                modifier = Modifier.semantics { role = Role.RadioButton }.testTag("${testTag}_preset_${preset.toInt()}"),
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp),
            ) {
                Text(label(preset), style = MaterialTheme.typography.labelLarge.tabular())
            }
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
