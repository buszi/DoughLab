package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource

/**
 * One part of a [ProportionBar].
 *
 * @property id stays the same while the [size] changes.
 * @property icon shown in [tint] if there is room for it.
 */
internal data class BarPart(val id: String, val size: Double, val color: Color, val tint: Color = color, val icon: DrawableResource? = null)
