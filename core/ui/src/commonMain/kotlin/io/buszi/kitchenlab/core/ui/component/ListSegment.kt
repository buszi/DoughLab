package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_salt
import io.buszi.kitchenlab.core.ui.resources.ic_water

/** Holds [ListSegment]s, which look like one card cut into rows. */
@Composable
fun SegmentedList(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth(), Arrangement.spacedBy(2.dp), content = content)
}

/**
 * One row of a [SegmentedList]. It turns into a round card of its own while it is pressed, and stays one when [isDone].
 *
 * @param onClick null for a row that can't be tapped, or handles taps in its [content].
 */
@Composable
fun ListSegment(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    isDone: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val isPressed by interactions.collectIsPressedAsState()
    val isAlone = isDone || isPressed
    val top by corner(isRound = index == 0 || isAlone)
    val bottom by corner(isRound = index == count - 1 || isAlone)
    val color by animateColorAsState(
        targetValue = if (isDone) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    // The spatial springs overshoot, and corners can't be negative.
    val shape = RoundedCornerShape(topStart = top.coerceAtLeast(0.dp), topEnd = top.coerceAtLeast(0.dp), bottomStart = bottom.coerceAtLeast(0.dp), bottomEnd = bottom.coerceAtLeast(0.dp))
    val contentColor = MaterialTheme.colorScheme.onSurface
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape, color, contentColor, content = content)
    } else {
        Surface(onClick, modifier.fillMaxWidth(), shape = shape, color = color, contentColor = contentColor, interactionSource = interactions, content = content)
    }
}

@Composable
private fun corner(isRound: Boolean) = animateDpAsState(if (isRound) ROUND else STRAIGHT, MaterialTheme.motionScheme.fastSpatialSpec())

/** As the theme's `large` shape. */
private val ROUND: Dp = 24.dp
private val STRAIGHT: Dp = 6.dp

@PreviewLightDark
@Composable
private fun SegmentedListPreview() {
    val padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    PreviewSurface {
        SegmentedList {
            ListSegment(0, 3) { IngredientRow("Flour", "619 g", checked = false, onCheckedChange = {}, icon = Res.drawable.ic_flour, contentPadding = padding) }
            ListSegment(1, 3, isDone = true) { IngredientRow("Water", "403 g", checked = true, onCheckedChange = {}, icon = Res.drawable.ic_water, contentPadding = padding) }
            ListSegment(2, 3) { IngredientRow("Salt", "17 g", checked = false, onCheckedChange = {}, icon = Res.drawable.ic_salt, contentPadding = padding) }
        }
    }
}
