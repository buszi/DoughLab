package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** The shape of a card that can be tapped: the theme's `large`, and rounder while it is pressed. */
@Composable
fun pressShape(interactions: InteractionSource): Shape {
    val isPressed by interactions.collectIsPressedAsState()
    val corner by animateDpAsState(if (isPressed) 40.dp else 24.dp, MaterialTheme.motionScheme.fastSpatialSpec())
    return RoundedCornerShape(corner)
}
