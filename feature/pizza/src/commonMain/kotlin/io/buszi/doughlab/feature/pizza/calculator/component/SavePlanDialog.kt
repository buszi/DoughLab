package io.buszi.doughlab.feature.pizza.calculator.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.testing.exposeTestTags
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.dialog_cancel
import io.buszi.doughlab.feature.pizza.resources.dialog_save
import io.buszi.doughlab.feature.pizza.resources.plan_name
import io.buszi.doughlab.feature.pizza.resources.save_plan
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SavePlanDialog(onSave: (title: String) -> Unit, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(Res.string.save_plan)) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth().testTag("input_plan_title"),
                label = { Text(stringResource(Res.string.plan_name)) },
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (title.isNotBlank()) onSave(title) }),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title) },
                modifier = Modifier.testTag("btn_confirm_save"),
                enabled = title.isNotBlank(),
            ) {
                Text(stringResource(Res.string.dialog_save))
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
private fun SavePlanDialogPreview() {
    PreviewSurface { SavePlanDialog({}, {}) }
}
