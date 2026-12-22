package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.feature.recipes.format.unitName
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_unit
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UnitMenu(selected: DisplayUnit, onSelect: (DisplayUnit) -> Unit, modifier: Modifier = Modifier) {
    var isOpen by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = isOpen, onExpandedChange = { isOpen = it }, modifier = modifier) {
        OutlinedTextField(
            value = unitName(selected),
            onValueChange = {},
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth().testTag("input_unit"),
            readOnly = true,
            label = { Text(stringResource(Res.string.editor_unit), maxLines = 1) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(isOpen) },
            singleLine = true,
        )
        ExposedDropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }, modifier = Modifier.exposeTestTags()) {
            for (unit in DisplayUnit.entries) {
                DropdownMenuItem(
                    text = { Text(unitName(unit)) },
                    onClick = {
                        onSelect(unit)
                        isOpen = false
                    },
                    modifier = Modifier.testTag("unit_${unit.name.lowercase()}"),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UnitMenuPreview() {
    PreviewSurface { UnitMenu(DisplayUnit.CLOVE, {}, Modifier.width(140.dp).padding(8.dp)) }
}
