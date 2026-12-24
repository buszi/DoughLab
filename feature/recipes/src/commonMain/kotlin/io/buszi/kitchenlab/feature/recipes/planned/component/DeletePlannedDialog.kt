package io.buszi.kitchenlab.feature.recipes.planned.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.archived_delete_message
import io.buszi.kitchenlab.feature.recipes.resources.archived_delete_title
import io.buszi.kitchenlab.feature.recipes.resources.planned_delete_message
import io.buszi.kitchenlab.feature.recipes.resources.planned_delete_title
import io.buszi.kitchenlab.feature.recipes.resources.recipe_delete
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Asks before a recipe planned by mistake, or a finished one, is removed for good. */
@Composable
internal fun DeletePlannedDialog(isArchived: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_delete),
        title = stringResource(if (isArchived) Res.string.archived_delete_title else Res.string.planned_delete_title),
        confirmText = stringResource(Res.string.recipe_delete),
        confirmTag = "btn_confirm_delete",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isDestructive = true,
    ) {
        Text(stringResource(if (isArchived) Res.string.archived_delete_message else Res.string.planned_delete_message))
    }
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
