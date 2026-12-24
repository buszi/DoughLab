package io.buszi.kitchenlab.core.ui.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.dialog_cancel
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * What every dialog looks like: an icon, a title and two buttons.
 *
 * @param canConfirm false while what was typed can't be used.
 * @param isDestructive warns with its colour that something will be gone for good.
 * @param content a text or an input.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KitchenLabDialog(
    icon: Painter,
    title: String,
    confirmText: String,
    confirmTag: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    canConfirm: Boolean = true,
    isDestructive: Boolean = false,
    dismissText: String = stringResource(Res.string.dialog_cancel),
    dismissTag: String = "btn_cancel",
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.exposeTestTags(),
        // On the default, a darker one, the text of the second button has too little contrast.
        containerColor = colors.surfaceContainerLow,
        icon = {
            ShapeIcon(
                icon = icon,
                color = if (isDestructive) colors.errorContainer else colors.primaryContainer,
                tint = if (isDestructive) colors.onErrorContainer else colors.onPrimaryContainer,
            )
        },
        title = { Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
        text = content,
        confirmButton = {
            Button(
                onClick = onConfirm,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.testTag(confirmTag),
                enabled = canConfirm,
                colors = if (isDestructive) ButtonDefaults.buttonColors(colors.error, colors.onError) else ButtonDefaults.buttonColors(),
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onDismiss, ButtonDefaults.shapes(), Modifier.testTag(dismissTag)) { Text(dismissText) }
        },
    )
}

@PreviewLightDark
@Composable
private fun DeleteDialogPreview() {
    PreviewSurface {
        KitchenLabDialog(painterResource(Res.drawable.ic_delete), "Delete this plan?", "Delete", "a", {}, {}, isDestructive = true) {
            Text("“Friday Napoletana” will be gone for good.")
        }
    }
}

@PreviewLightDark
@Composable
private fun InputDialogPreview() {
    PreviewSurface {
        KitchenLabDialog(painterResource(Res.drawable.ic_edit), "Name", "Save", "a", {}, {}, canConfirm = false) { Text("An input") }
    }
}
