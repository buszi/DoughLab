package io.buszi.kitchenlab.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import io.buszi.kitchenlab.core.model.planner.PlannerCategory

/**
 * How everything of one [PlannerCategory] is coloured, so that it is recognised at a glance.
 *
 * @property container fills cards.
 * @property onContainer text on [container].
 * @property accent the shape behind an icon.
 * @property onAccent the icon on [accent].
 */
@Immutable
data class CategoryColors(val container: Color, val onContainer: Color, val accent: Color, val onAccent: Color)

val PlannerCategory.colors: CategoryColors
    @Composable get() = with(MaterialTheme.colorScheme) {
        when (this@colors) {
            PlannerCategory.PIZZA -> CategoryColors(primaryContainer, onPrimaryContainer, primary, onPrimary)
            PlannerCategory.FOCACCIA -> CategoryColors(tertiaryContainer, onTertiaryContainer, tertiary, onTertiary)
            PlannerCategory.PASTA -> CategoryColors(secondaryContainer, onSecondaryContainer, secondary, onSecondary)
            PlannerCategory.BREAD, PlannerCategory.OTHER -> CategoryColors(surfaceContainerHigh, onSurface, onSurfaceVariant, surface)
        }
    }
