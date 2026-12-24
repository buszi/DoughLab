package io.buszi.kitchenlab.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.ui.home.HomeItemLook
import io.buszi.kitchenlab.core.ui.theme.CategoryColors

internal object FakeLook : HomeItemLook {
    override val icon = null
    override val colors: CategoryColors
        @Composable get() = error("Not used")
    override val shape: Shape
        @Composable get() = error("Not used")
}
