package io.buszi.kitchenlab.feature.recipes.planned.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.dialog_cancel
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish_message
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish_title
import org.jetbrains.compose.resources.stringResource

/** Asks before a planned recipe goes to the archive. */
@Composable
internal fun FinishDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(Res.string.planned_finish_title)) },
        text = { Text(stringResource(Res.string.planned_finish_message)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("btn_confirm_finish"),
            ) {
                Text(stringResource(Res.string.planned_finish))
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
private fun FinishDialogPreview() {
    PreviewSurface { FinishDialog({}, {}) }
}
