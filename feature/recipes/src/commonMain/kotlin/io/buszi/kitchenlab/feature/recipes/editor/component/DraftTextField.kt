package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * A text field with a state of its own, so that fast typing loses nothing. After it is first shown, [text] can be
 * changed only by typing.
 *
 * @param error what is wrong, or null.
 * @param icon shown in front of the text.
 */
@Composable
internal fun DraftTextField(
    text: String,
    onTextChange: (String) -> Unit,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    isSingleLine: Boolean = true,
    outputTransformation: OutputTransformation? = null,
    icon: DrawableResource? = null,
) {
    val state = remember { TextFieldState(text) }
    val currentOnTextChange by rememberUpdatedState(onTextChange)
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { currentOnTextChange(it) }
    }
    val supportingText = error ?: hint
    val isNumber = keyboardType != KeyboardType.Text
    OutlinedTextField(
        state = state,
        modifier = modifier.testTag(testTag),
        textStyle = MaterialTheme.typography.bodyLarge.let { if (isNumber) it.tabular() else it },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = icon?.let { { Icon(painterResource(it), contentDescription = null, tint = MaterialTheme.colorScheme.primary) } },
        supportingText = supportingText?.let { { Text(it) } },
        isError = error != null,
        outputTransformation = outputTransformation,
        keyboardOptions = KeyboardOptions(
            capitalization = if (isNumber) KeyboardCapitalization.None else KeyboardCapitalization.Sentences,
            keyboardType = keyboardType,
            imeAction = if (isSingleLine) ImeAction.Next else ImeAction.Default,
        ),
        lineLimits = if (isSingleLine) TextFieldLineLimits.SingleLine else TextFieldLineLimits.Default,
    )
}

@PreviewLightDark
@Composable
private fun DraftTextFieldPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DraftTextField("Barley with squash", {}, "Title", "a")
            DraftTextField("", {}, "Servings", "b", error = "Enter a whole number")
        }
    }
}
