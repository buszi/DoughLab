package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_end
import io.buszi.kitchenlab.core.planner.resources.bake_end_message
import io.buszi.kitchenlab.core.planner.resources.bake_end_title
import io.buszi.kitchenlab.core.planner.resources.dialog_cancel
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EndBakingDialog(onEnd: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(Res.string.bake_end_title)) },
        text = { Text(stringResource(Res.string.bake_end_message)) },
        confirmButton = {
            TextButton(
                onClick = onEnd,
                modifier = Modifier.testTag("btn_confirm_end_baking"),
            ) {
                Text(stringResource(Res.string.bake_end))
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
private fun EndBakingDialogPreview() {
    PreviewSurface { EndBakingDialog({}, {}) }
}
