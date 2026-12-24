package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_delete_message
import io.buszi.kitchenlab.core.planner.resources.bake_delete_title
import io.buszi.kitchenlab.core.planner.resources.delete_plan_message
import io.buszi.kitchenlab.core.planner.resources.delete_plan_title
import io.buszi.kitchenlab.core.planner.resources.dialog_cancel
import io.buszi.kitchenlab.core.planner.resources.dialog_delete
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import org.jetbrains.compose.resources.stringResource

/** @param isBake whether it is one bake of a plan, so that the user knows the plan itself stays. */
@Composable
internal fun DeletePlanDialog(planTitle: String, isBake: Boolean, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(if (isBake) Res.string.bake_delete_title else Res.string.delete_plan_title)) },
        text = { Text(if (isBake) stringResource(Res.string.bake_delete_message) else stringResource(Res.string.delete_plan_message, planTitle)) },
        confirmButton = {
            TextButton(
                onClick = onDelete,
                modifier = Modifier.testTag("btn_confirm_delete"),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(Res.string.dialog_delete))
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
private fun DeletePlanDialogPreview() {
    PreviewSurface { DeletePlanDialog("Friday Napoletana", isBake = false, {}, {}) }
}

@PreviewLightDark
@Composable
private fun DeleteBakeDialogPreview() {
    PreviewSurface { DeletePlanDialog("Friday Napoletana", isBake = true, {}, {}) }
}
