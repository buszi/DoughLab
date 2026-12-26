package io.buszi.kitchenlab.feature.settings.trash.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.trash_delete
import io.buszi.kitchenlab.feature.settings.resources.trash_delete_message
import io.buszi.kitchenlab.feature.settings.resources.trash_delete_title
import io.buszi.kitchenlab.feature.settings.resources.trash_empty
import io.buszi.kitchenlab.feature.settings.resources.trash_empty_confirm_title
import io.buszi.kitchenlab.feature.settings.resources.trash_empty_message
import io.buszi.kitchenlab.feature.settings.resources.trash_server_note
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param name of the item, or null to empty the whole trash. */
@Composable
internal fun DeleteForGoodDialog(name: String?, hasServer: Boolean, onDelete: () -> Unit, onDismiss: () -> Unit) {
    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_delete),
        title = stringResource(if (name == null) Res.string.trash_empty_confirm_title else Res.string.trash_delete_title),
        confirmText = stringResource(if (name == null) Res.string.trash_empty else Res.string.trash_delete),
        confirmTag = "btn_confirm_delete_for_good",
        onConfirm = onDelete,
        onDismiss = onDismiss,
        isDestructive = true,
    ) {
        val message = if (name == null) stringResource(Res.string.trash_empty_message) else stringResource(Res.string.trash_delete_message, name)
        Text(if (hasServer) "$message ${stringResource(Res.string.trash_server_note)}" else message)
    }
}

@PreviewLightDark
@Composable
private fun DeleteForGoodPreview() {
    PreviewSurface { DeleteForGoodDialog("Barley with squash", hasServer = true, {}, {}) }
}

@PreviewLightDark
@Composable
private fun EmptyTrashPreview() {
    PreviewSurface { DeleteForGoodDialog(null, hasServer = false, {}, {}) }
}
