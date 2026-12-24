package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.dialog_save
import io.buszi.kitchenlab.core.planner.resources.plan_name
import io.buszi.kitchenlab.core.planner.resources.save_plan
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_bookmark
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun SavePlanDialog(onSave: (title: String) -> Unit, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }

    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_bookmark),
        title = stringResource(Res.string.save_plan),
        confirmText = stringResource(Res.string.dialog_save),
        confirmTag = "btn_confirm_save",
        onConfirm = { onSave(title) },
        onDismiss = onDismiss,
        canConfirm = title.isNotBlank(),
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth().testTag("input_plan_title"),
            label = { Text(stringResource(Res.string.plan_name)) },
            keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (title.isNotBlank()) onSave(title) }),
            singleLine = true,
        )
    }
}

@PreviewLightDark
@Composable
private fun SavePlanDialogPreview() {
    PreviewSurface { SavePlanDialog({}, {}) }
}
