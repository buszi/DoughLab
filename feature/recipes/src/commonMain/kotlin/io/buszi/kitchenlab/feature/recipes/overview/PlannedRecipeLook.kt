package io.buszi.kitchenlab.feature.recipes.overview

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.ui.home.HomeItemLook
import io.buszi.kitchenlab.core.ui.theme.CategoryColors
import io.buszi.kitchenlab.feature.recipes.look.RecipeLook
import io.buszi.kitchenlab.feature.recipes.look.RecipeShape
import io.buszi.kitchenlab.feature.recipes.look.colors
import org.jetbrains.compose.resources.DrawableResource

internal data class PlannedRecipeLook(val recipe: RecipeLook) : HomeItemLook {
    override val icon: DrawableResource get() = recipe.icon
    override val colors: CategoryColors
        @Composable get() = recipe.tone.colors
    override val shape: Shape
        @Composable get() = RecipeShape
}
