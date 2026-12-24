package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_star
import io.buszi.kitchenlab.core.ui.theme.PillShape
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** A small pill that says something about a line, such as that it needs correcting. */
@Composable
internal fun StatusLabel(text: String, color: Color, contentColor: Color, modifier: Modifier = Modifier, icon: DrawableResource? = null) {
    Surface(modifier, shape = PillShape, color = color, contentColor = contentColor) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            icon?.let { Icon(painterResource(it), contentDescription = null, Modifier.size(12.dp)) }
            Text(text, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@PreviewLightDark
@Composable
private fun StatusLabelPreview() {
    PreviewSurface {
        StatusLabel("Main ingredient", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Modifier.padding(16.dp), CoreRes.drawable.ic_star)
    }
}
