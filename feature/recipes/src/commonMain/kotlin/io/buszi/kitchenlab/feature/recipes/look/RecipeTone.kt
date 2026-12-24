package io.buszi.kitchenlab.feature.recipes.look

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.ui.theme.CategoryColors

/** What a recipe is coloured by, so that kinds of food are told apart at a glance. */
internal enum class RecipeTone { SAVOURY, WHEAT, GREEN }

internal val RecipeTone.colors: CategoryColors
    @Composable get() = with(MaterialTheme.colorScheme) {
        when (this@colors) {
            RecipeTone.SAVOURY -> CategoryColors(primaryContainer, onPrimaryContainer, primary, onPrimary)
            RecipeTone.WHEAT -> CategoryColors(tertiaryContainer, onTertiaryContainer, tertiary, onTertiary)
            RecipeTone.GREEN -> CategoryColors(secondaryContainer, onSecondaryContainer, secondary, onSecondary)
        }
    }
