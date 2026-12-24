package io.buszi.kitchenlab.feature.recipes.look

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape

/** Behind the icon of every recipe. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val RecipeShape: Shape
    @Composable get() = MaterialShapes.Clover4Leaf.toShape()
