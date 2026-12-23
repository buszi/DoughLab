package io.buszi.kitchenlab.feature.recipes.tags.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.dialog_cancel
import io.buszi.kitchenlab.feature.recipes.resources.editor_save
import io.buszi.kitchenlab.feature.recipes.resources.tag_name
import io.buszi.kitchenlab.feature.recipes.resources.tag_name_taken
import org.jetbrains.compose.resources.stringResource

/**
 * Asks for the name of a new tag, or another one for [initial].
 *
 * @param isTaken whether another tag has the name.
 */
@Composable
internal fun TagNameDialog(title: String, initial: String, isTaken: (String) -> Boolean, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTextFieldState(initial, TextRange(0, initial.length))
    val name = state.text.toString()
    val hasError = name.isNotBlank() && isTaken(name)
    val canSave = name.isNotBlank() && !hasError
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(title) },
        text = {
            OutlinedTextField(
                state = state,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("input_tag_name"),
                label = { Text(stringResource(Res.string.tag_name)) },
                supportingText = if (hasError) {
                    { Text(stringResource(Res.string.tag_name_taken), Modifier.testTag("error_tag_name")) }
                } else {
                    null
                },
                isError = hasError,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                onKeyboardAction = { if (canSave) onSave(name) },
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }, modifier = Modifier.testTag("btn_save_tag_name"), enabled = canSave) {
                Text(stringResource(Res.string.editor_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel")) { Text(stringResource(Res.string.dialog_cancel)) }
        },
    )
}

@PreviewLightDark
@Composable
private fun TagNameDialogPreview() {
    PreviewSurface { TagNameDialog("Add tag", "For work", { false }, {}, {}) }
}

@PreviewLightDark
@Composable
private fun TakenTagNameDialogPreview() {
    PreviewSurface { TagNameDialog("Add tag", "Soup", { true }, {}, {}) }
}
