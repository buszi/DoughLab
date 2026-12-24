package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ScalableText
import io.buszi.kitchenlab.core.recipe.model.TextPart
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.recipe.text.retyped
import io.buszi.kitchenlab.core.recipe.text.withScaling
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_amounts_hint
import io.buszi.kitchenlab.feature.recipes.resources.editor_wont_scale
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * A text whose amounts are highlighted if they scale. Under it, each amount can be tapped to turn that off or on.
 *
 * @param testTag tag of the text field; the amounts are tagged `<testTag>_amount_<number>`, counting from 0.
 */
@Composable
internal fun ScalingTextField(
    value: ScalableText,
    onValueChange: (ScalableText) -> Unit,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    val current by rememberUpdatedState(value)
    val highlight by rememberUpdatedState(
        SpanStyle(background = MaterialTheme.colorScheme.primaryContainer, color = MaterialTheme.colorScheme.onPrimaryContainer),
    )
    val amounts = value.parts.withIndex().filter { it.value is TextPart.Measured }

    Column(modifier) {
        DraftTextField(
            text = value.written,
            onTextChange = { onValueChange(current.retyped(it)) },
            label = label,
            testTag = testTag,
            modifier = Modifier.fillMaxWidth(),
            error = error,
            isSingleLine = false,
            outputTransformation = remember { AmountHighlighter({ current }, { highlight }) },
        )
        Unfold(amounts.isNotEmpty()) {
            Column {
                Text(
                    text = stringResource(Res.string.editor_amounts_hint),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    amounts.forEachIndexed { number, (partIndex, part) ->
                        part as TextPart.Measured
                        FilterChip(
                            selected = part.scales,
                            onClick = { onValueChange(current.withScaling(partIndex, !part.scales)) },
                            label = {
                                val amount = part.written.orEmpty()
                                Text(
                                    text = if (part.scales) amount else "$amount · ${stringResource(Res.string.editor_wont_scale)}",
                                    style = MaterialTheme.typography.labelLarge.tabular(),
                                )
                            },
                            modifier = Modifier.testTag("${testTag}_amount_$number"),
                            shape = PillShape,
                            leadingIcon = if (part.scales) {
                                { Icon(painterResource(CoreRes.drawable.ic_check), contentDescription = null) }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Marks the amounts that scale, unless the field already has a newer text than [currentValue]. Keep one for as long as
 * the field is shown: another one would interrupt the keyboard, and lose letters that are typed fast.
 */
private class AmountHighlighter(private val currentValue: () -> ScalableText, private val style: () -> SpanStyle) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val value = currentValue()
        if (asCharSequence().toString() != value.written) return
        var start = 0
        for (part in value.parts) {
            val length = when (part) {
                is TextPart.Plain -> part.text.length
                is TextPart.Measured -> part.written.orEmpty().length
            }
            if (part is TextPart.Measured && part.scales) addStyle(style(), start, start + length)
            start += length
        }
    }
}

@PreviewLightDark
@Composable
private fun ScalingTextFieldPreview() {
    PreviewSurface {
        ScalingTextField(recognize("Bring 1.3 l of stock to a boil in a 3 l pot.").withScaling(3, false), {}, "What to do", "a", Modifier.padding(16.dp))
    }
}
