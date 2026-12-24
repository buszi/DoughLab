package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * A number whose changed digits roll to the new ones, up if it grows and down if it shrinks.
 *
 * Only the drawing is animated. The text itself is the new one at once, so its layout, screen readers and tests never
 * see anything in between.
 */
@Composable
fun RollingText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    autoSize: TextAutoSize? = null,
) {
    val shownColor = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current } }
    val scope = rememberCoroutineScope()
    val roll = remember { DigitRoll() }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    Text(
        text = text,
        modifier = modifier.drawWithContent { if (!roll.draw(this, shownColor)) drawContent() },
        color = shownColor,
        textAlign = textAlign,
        maxLines = maxLines,
        autoSize = autoSize,
        style = style,
        onTextLayout = { roll.onLayout(it, scope, spec) },
    )
}

private class DigitRoll {
    private var current: TextLayoutResult? = null
    private var previous: TextLayoutResult? = null
    private var animation: Job? = null

    /** From 0 to 1. It may go a little beyond it, since the springs bounce. */
    private var progress by mutableFloatStateOf(1f)
    private var isRolling = false

    fun onLayout(layout: TextLayoutResult, scope: CoroutineScope, spec: FiniteAnimationSpec<Float>) {
        val last = current
        current = layout
        if (last == null || last.layoutInput.text == layout.layoutInput.text) return
        previous = last
        isRolling = true
        progress = 0f
        animation?.cancel()
        animation = scope.launch {
            animate(0f, 1f, animationSpec = spec) { value, _ -> progress = value }
            isRolling = false
            previous = null
            progress = 1f
        }
    }

    /** @return false if nothing is rolling, so that the text is to be drawn as usual. */
    fun draw(scope: DrawScope, color: Color): Boolean {
        // Read first, so that the end of the animation is drawn too.
        val progress = progress
        val new = current
        val old = previous
        if (!isRolling || new == null || old == null) return false
        val oldText = old.layoutInput.text.text
        val newText = new.layoutInput.text.text
        // What is cut off by an ellipsis has no place to roll in.
        if (new.hasVisualOverflow || old.hasVisualOverflow) return false
        val direction = if (isRollingUp(oldText, newText)) 1 else -1
        replacedIndices(oldText, newText).forEachIndexed { index, replaced ->
            val cell = new.getBoundingBox(index)
            if (replaced != null && oldText[replaced] == newText[index]) {
                scope.drawCharacter(new, cell, cell, color, offset = 0f, alpha = 1f)
            } else {
                val visible = progress.coerceIn(0f, 1f)
                scope.drawCharacter(new, cell, cell, color, offset = direction * (1 - progress) * cell.height, alpha = visible)
                if (replaced != null) {
                    scope.drawCharacter(old, old.getBoundingBox(replaced), cell, color, offset = -direction * progress * cell.height, alpha = 1 - visible)
                }
            }
        }
        return true
    }
}

/** Draws the character at [source] of [layout] into [target], moved down by [offset] and cut off at its edges. */
private fun DrawScope.drawCharacter(layout: TextLayoutResult, source: Rect, target: Rect, color: Color, offset: Float, alpha: Float) {
    val halfWidth = maxOf(source.width, target.width) / 2
    clipRect(target.center.x - halfWidth, target.top, target.center.x + halfWidth, target.bottom) {
        translate(target.center.x - source.center.x, target.top - source.top + offset) { drawText(layout, color, alpha = alpha) }
    }
}

@PreviewLightDark
@Composable
private fun RollingTextPreview() {
    var grams by remember { mutableIntStateOf(980) }
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            RollingText("$grams g", style = MaterialTheme.typography.headlineLarge.tabular())
            // Works in the interactive preview.
            Button({ grams += 60 }) { Text("+ 60 g") }
        }
    }
}
