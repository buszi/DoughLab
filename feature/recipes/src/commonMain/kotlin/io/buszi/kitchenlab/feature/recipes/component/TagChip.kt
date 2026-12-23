package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.theme.PillShape
import org.jetbrains.compose.resources.painterResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** A tag that can be chosen. */
@Composable
internal fun TagChip(name: String, isChosen: Boolean, onChange: (isChosen: Boolean) -> Unit, modifier: Modifier = Modifier) {
    FilterChip(
        selected = isChosen,
        onClick = { onChange(!isChosen) },
        label = { Text(name, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        leadingIcon = if (isChosen) {
            { Icon(painterResource(CoreRes.drawable.ic_check), contentDescription = null) }
        } else {
            null
        },
        shape = PillShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
        ),
        border = null,
    )
}

@PreviewLightDark
@Composable
private fun TagChipPreview() {
    PreviewSurface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TagChip("Dinner", isChosen = true, {})
            TagChip("Soup", isChosen = false, {})
        }
    }
}
