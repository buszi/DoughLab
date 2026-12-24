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
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.previewArchivedBake
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_archived_delete_message
import io.buszi.kitchenlab.core.planner.resources.bake_delete_message
import io.buszi.kitchenlab.core.planner.resources.bake_delete_title
import io.buszi.kitchenlab.core.planner.resources.delete_plan_message
import io.buszi.kitchenlab.core.planner.resources.delete_plan_title
import io.buszi.kitchenlab.core.planner.resources.dialog_cancel
import io.buszi.kitchenlab.core.planner.resources.dialog_delete
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import org.jetbrains.compose.resources.stringResource

/** For a bake it says that the plan itself stays. */
@Composable
internal fun DeletePlanDialog(plan: PlanDetailUiState.Ready, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        title = { Text(stringResource(if (plan.isBaking || plan.archived != null) Res.string.bake_delete_title else Res.string.delete_plan_title)) },
        text = {
            Text(
                when {
                    plan.archived != null -> stringResource(Res.string.bake_archived_delete_message)
                    plan.isBaking -> stringResource(Res.string.bake_delete_message)
                    else -> stringResource(Res.string.delete_plan_message, plan.title)
                },
            )
        },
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
    PreviewSurface { DeletePlanDialog(previewPlan(PreviewDoughConfig(), isBaking = false), {}, {}) }
}

@PreviewLightDark
@Composable
private fun DeleteBakeDialogPreview() {
    PreviewSurface { DeletePlanDialog(previewPlan(PreviewDoughConfig()), {}, {}) }
}

@PreviewLightDark
@Composable
private fun DeleteArchivedBakeDialogPreview() {
    PreviewSurface { DeletePlanDialog(previewArchivedBake, {}, {}) }
}
