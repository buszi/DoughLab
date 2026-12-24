package io.buszi.kitchenlab.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Cards use `large`, and the main card of a screen `extraLarge`. */
internal val KitchenLabShapes = Shapes(large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(32.dp))

/** Chips, pills and the search bar. */
val PillShape = RoundedCornerShape(50)
