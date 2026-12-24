package io.buszi.kitchenlab.core.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.model.planner.PlannerCategory

/** The shape behind the icon of everything of one category, so that it isn't told apart by colour alone. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val PlannerCategory.shape: Shape
    @Composable get() = when (this) {
        PlannerCategory.PIZZA -> MaterialShapes.Cookie12Sided
        PlannerCategory.FOCACCIA -> MaterialShapes.Cookie4Sided
        PlannerCategory.PASTA -> MaterialShapes.Clover8Leaf
        PlannerCategory.BREAD, PlannerCategory.OTHER -> MaterialShapes.Cookie9Sided
    }.toShape()
