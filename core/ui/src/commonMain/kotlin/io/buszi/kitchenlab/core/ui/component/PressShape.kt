package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The shape of a card that can be tapped, which gets rounder while it is pressed.
 *
 * @param corner as the theme's `large` shape. The main card of a screen has `32.dp`, as `extraLarge`.
 */
@Composable
fun pressShape(interactions: InteractionSource, corner: Dp = 24.dp): Shape {
    val isPressed by interactions.collectIsPressedAsState()
    val shown by animateDpAsState(if (isPressed) corner + 16.dp else corner, MaterialTheme.motionScheme.fastSpatialSpec())
    return RoundedCornerShape(shown)
}
