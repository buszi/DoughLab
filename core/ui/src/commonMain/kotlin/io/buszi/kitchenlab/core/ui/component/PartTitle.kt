package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Starts a part of a screen, such as the ingredients of a recipe or the shopping list of a plan. */
@Composable
fun PartTitle(text: String, modifier: Modifier = Modifier, icon: DrawableResource? = null, spaceAbove: Dp = 20.dp) {
    Row(modifier.padding(top = spaceAbove, bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        icon?.let { Icon(painterResource(it), contentDescription = null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) }
        Text(
            text = text,
            modifier = Modifier.semantics { heading() },
            // Beside buttons with large text there may be little space.
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = MaterialTheme.typography.titleLarge.fontSize, stepSize = 1.sp),
            maxLines = 1,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@PreviewLightDark
@Composable
private fun PartTitlePreview() {
    PreviewSurface { PartTitle("Ingredients", icon = Res.drawable.ic_basket) }
}
