package io.buszi.kitchenlab.feature.recipes.planned.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.archived_delete_message
import io.buszi.kitchenlab.feature.recipes.resources.archived_delete_title
import io.buszi.kitchenlab.feature.recipes.resources.dialog_cancel
import io.buszi.kitchenlab.feature.recipes.resources.recipe_delete
import io.buszi.kitchenlab.feature.recipes.resources.planned_delete_message
import io.buszi.kitchenlab.feature.recipes.resources.planned_delete_title
import org.jetbrains.compose.resources.stringResource

/** Asks before a recipe planned by mistake, or a finished one, is removed for good. */
@Composable
internal fun DeletePlannedDialog(isArchived: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(if (isArchived) Res.string.archived_delete_title else Res.string.planned_delete_title)) },
        text = { Text(stringResource(if (isArchived) Res.string.archived_delete_message else Res.string.planned_delete_message)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("btn_confirm_delete"),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(Res.string.recipe_delete))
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
private fun DeletePlannedDialogPreview() {
    PreviewSurface { DeletePlannedDialog(isArchived = false, {}, {}) }
}

@PreviewLightDark
@Composable
private fun DeleteArchivedDialogPreview() {
    PreviewSurface { DeletePlannedDialog(isArchived = true, {}, {}) }
}
