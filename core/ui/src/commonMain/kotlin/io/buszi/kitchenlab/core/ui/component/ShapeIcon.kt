package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.photo.PhotoImage
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import org.jetbrains.compose.resources.painterResource

/**
 * A decorative icon on an expressive shape, for whatever a card or header is about.
 *
 * @param shape a category has its own, `PlannerCategory.shape`.
 * @param photoPath a photo to show in place of the icon, or null.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShapeIcon(
    icon: Painter,
    color: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    shape: Shape = MaterialShapes.Cookie9Sided.toShape(),
    photoPath: String? = null,
) {
    if (photoPath != null) return PhotoImage(photoPath, contentDescription = null, modifier.size(size).clip(shape))
    Box(modifier.size(size).background(color, shape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, Modifier.size(size * 0.54f), tint)
    }
}

@PreviewLightDark
@Composable
private fun ShapeIconPreview() {
    PreviewSurface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (category in PlannerCategory.entries) {
                val colors = category.colors
                ShapeIcon(painterResource(Res.drawable.ic_flour), colors.accent, colors.onAccent, shape = category.shape)
            }
        }
    }
}
