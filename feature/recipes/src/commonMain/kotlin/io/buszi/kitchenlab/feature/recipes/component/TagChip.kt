package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_soup
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * A tag that can be chosen.
 *
 * @param icon shown while it isn't chosen. A tick takes its place, so that the chip doesn't change its width.
 */
@Composable
internal fun TagChip(name: String, isChosen: Boolean, onChange: (isChosen: Boolean) -> Unit, modifier: Modifier = Modifier, icon: DrawableResource? = null) {
    val shownIcon = if (isChosen) CoreRes.drawable.ic_check else icon
    FilterChip(
        selected = isChosen,
        onClick = { onChange(!isChosen) },
        label = { Text(name, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        leadingIcon = shownIcon?.let { { Icon(painterResource(it), contentDescription = null, Modifier.size(FilterChipDefaults.IconSize)) } },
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
            TagChip("Soup", isChosen = false, {}, icon = Res.drawable.ic_soup)
        }
    }
}
