package io.buszi.kitchenlab.feature.recipes.scaling.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.format.unitName
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.dialog_cancel
import io.buszi.kitchenlab.feature.recipes.resources.editor_servings_wrong
import io.buszi.kitchenlab.feature.recipes.resources.recipe_set
import io.buszi.kitchenlab.feature.recipes.resources.recipe_size_wrong
import org.jetbrains.compose.resources.stringResource

/**
 * Lets the user type how much to make.
 *
 * @param unit what the number is in, or null for servings, which must be a whole number.
 */
@Composable
internal fun SizeDialog(title: String, initial: Double, unit: DisplayUnit?, onSet: (Double) -> Unit, onDismiss: () -> Unit) {
    val text = rememberNumberFormat().formatInput(initial, decimals = 2)
    // Selected, so that typing replaces it.
    val state = rememberTextFieldState(text, TextRange(0, text.length))
    val typed = state.text.toString()
    val value = (if (unit == null) typed.trim().toIntOrNull()?.toDouble() else AmountRecognizer.readNumber(typed, unit))
        ?.takeIf { it > 0 && it.isFinite() }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(title) },
        text = {
            OutlinedTextField(
                state = state,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester).testTag("input_size"),
                textStyle = MaterialTheme.typography.bodyLarge.tabular(),
                suffix = unit?.takeIf { it != DisplayUnit.NONE }?.let { { Text(unitName(it)) } },
                supportingText = if (value == null) {
                    { Text(stringResource(if (unit == null) Res.string.editor_servings_wrong else Res.string.recipe_size_wrong)) }
                } else {
                    null
                },
                isError = value == null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (unit == null) KeyboardType.Number else KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { value?.let(onSet) },
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        },
        confirmButton = {
            TextButton(onClick = { value?.let(onSet) }, modifier = Modifier.testTag("btn_set_size"), enabled = value != null) {
                Text(stringResource(Res.string.recipe_set))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel")) {
                Text(stringResource(Res.string.dialog_cancel))
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun SizeDialogPreview() {
    PreviewSurface { SizeDialog("Pearl barley", 800.0, DisplayUnit.GRAM, {}, {}) }
}
