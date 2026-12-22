package io.buszi.doughlab.feature.pizza.plan.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.doughlab.core.ui.preview.PreviewSurface
import io.buszi.doughlab.core.ui.testing.exposeTestTags
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.delete_plan_message
import io.buszi.doughlab.feature.pizza.resources.delete_plan_title
import io.buszi.doughlab.feature.pizza.resources.dialog_cancel
import io.buszi.doughlab.feature.pizza.resources.dialog_delete
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DeletePlanDialog(planTitle: String, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(Res.string.delete_plan_title)) },
        text = { Text(stringResource(Res.string.delete_plan_message, planTitle)) },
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
    PreviewSurface { DeletePlanDialog("Friday Napoletana", {}, {}) }
}
