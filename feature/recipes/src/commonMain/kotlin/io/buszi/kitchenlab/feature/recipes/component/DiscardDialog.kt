package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_discard
import io.buszi.kitchenlab.feature.recipes.resources.editor_discard_message
import io.buszi.kitchenlab.feature.recipes.resources.editor_discard_title
import io.buszi.kitchenlab.feature.recipes.resources.editor_keep
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun DiscardDialog(onDiscard: () -> Unit, onDismiss: () -> Unit) {
    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_delete),
        title = stringResource(Res.string.editor_discard_title),
        confirmText = stringResource(Res.string.editor_discard),
        confirmTag = "btn_discard",
        onConfirm = onDiscard,
        onDismiss = onDismiss,
        isDestructive = true,
        dismissText = stringResource(Res.string.editor_keep),
        dismissTag = "btn_keep_editing",
    ) {
        Text(stringResource(Res.string.editor_discard_message))
    }
}

@PreviewLightDark
@Composable
private fun DiscardDialogPreview() {
    PreviewSurface { DiscardDialog({}, {}) }
}
