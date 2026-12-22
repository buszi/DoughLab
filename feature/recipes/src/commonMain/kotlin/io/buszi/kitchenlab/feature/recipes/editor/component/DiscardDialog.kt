package io.buszi.kitchenlab.feature.recipes.editor.component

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
import io.buszi.kitchenlab.feature.recipes.resources.editor_discard
import io.buszi.kitchenlab.feature.recipes.resources.editor_discard_message
import io.buszi.kitchenlab.feature.recipes.resources.editor_discard_title
import io.buszi.kitchenlab.feature.recipes.resources.editor_keep
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DiscardDialog(onDiscard: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(Res.string.editor_discard_title)) },
        text = { Text(stringResource(Res.string.editor_discard_message)) },
        confirmButton = {
            TextButton(
                onClick = onDiscard,
                modifier = Modifier.testTag("btn_discard"),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(Res.string.editor_discard))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_keep_editing")) {
                Text(stringResource(Res.string.editor_keep))
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun DiscardDialogPreview() {
    PreviewSurface { DiscardDialog({}, {}) }
}
