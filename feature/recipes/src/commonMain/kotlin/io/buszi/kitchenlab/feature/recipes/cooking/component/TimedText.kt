package io.buszi.kitchenlab.feature.recipes.cooking.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.text.DurationRecognizer
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.timer_start_found
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Duration

/**
 * Text in which every time can be tapped. The buttons lie over the text, because links in it can't have test tags.
 *
 * @param testTag prefix for the `_text` tag and the `_time_<index>` tags.
 */
@Composable
internal fun TimedText(text: AnnotatedString, style: TextStyle, testTag: String, onTime: (Duration) -> Unit, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.tertiary
    val times = remember(text.text) { DurationRecognizer.recognize(text.text) }
    val marked = remember(text, color) {
        val builder = AnnotatedString.Builder(text)
        for (time in times) {
            builder.addStyle(SpanStyle(color, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline), time.range.first, time.range.last + 1)
        }
        builder.toAnnotatedString()
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Box(modifier) {
        Text(marked, Modifier.testTag("${testTag}_text"), style = style, onTextLayout = { layout = it })
        // The layout of the last text stays for a moment after the text has changed.
        val current = layout?.takeIf { it.layoutInput.text.text == text.text } ?: return@Box
        times.forEachIndexed { index, time ->
            val description = stringResource(Res.string.timer_start_found, text.text.substring(time.range))
            current.boundsByLine(time.range).forEachIndexed { line, bounds ->
                // A time broken into two lines is one button for tests and screen readers.
                val semantics = if (line == 0) Modifier.testTag("${testTag}_time_$index").semantics { contentDescription = description } else Modifier
                val size = with(LocalDensity.current) { bounds.size.toDpSize() }
                Box(
                    Modifier
                        .offset { IntOffset(bounds.left.roundToInt(), bounds.top.roundToInt()) }
                        .size(size)
                        .then(semantics)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Button) { onTime(time.duration) },
                )
            }
        }
    }
}

private fun TextLayoutResult.boundsByLine(range: IntRange): List<Rect> =
    (getLineForOffset(range.first)..getLineForOffset(range.last)).mapNotNull { line ->
        val first = maxOf(range.first, getLineStart(line))
        val last = minOf(range.last, getLineEnd(line, visibleEnd = true) - 1)
        if (first > last) return@mapNotNull null
        Rect(getBoundingBox(first).left, getLineTop(line), getBoundingBox(last).right, getLineBottom(line))
    }

@PreviewLightDark
@Composable
private fun TimedTextPreview() {
    PreviewSurface {
        TimedText(AnnotatedString("Fry for 5 min, then simmer for 20–25 min."), MaterialTheme.typography.bodyLarge, "step", {}, Modifier.padding(16.dp))
    }
}
