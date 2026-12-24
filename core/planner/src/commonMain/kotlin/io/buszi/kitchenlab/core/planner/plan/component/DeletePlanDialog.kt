package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import io.buszi.kitchenlab.core.planner.resources.dialog_delete
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** For a bake it says that the plan itself stays. */
@Composable
internal fun DeletePlanDialog(plan: PlanDetailUiState.Ready, onDelete: () -> Unit, onDismiss: () -> Unit) {
    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_delete),
        title = stringResource(if (plan.isBaking || plan.archived != null) Res.string.bake_delete_title else Res.string.delete_plan_title),
        confirmText = stringResource(Res.string.dialog_delete),
        confirmTag = "btn_confirm_delete",
        onConfirm = onDelete,
        onDismiss = onDismiss,
        isDestructive = true,
    ) {
        Text(
            when {
                plan.archived != null -> stringResource(Res.string.bake_archived_delete_message)
                plan.isBaking -> stringResource(Res.string.bake_delete_message)
                else -> stringResource(Res.string.delete_plan_message, plan.title)
            },
        )
    }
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
