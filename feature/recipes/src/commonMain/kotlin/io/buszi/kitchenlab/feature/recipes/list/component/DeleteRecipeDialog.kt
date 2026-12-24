package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_delete
import io.buszi.kitchenlab.feature.recipes.resources.recipe_delete_message
import io.buszi.kitchenlab.feature.recipes.resources.recipe_delete_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun DeleteRecipeDialog(recipeTitle: String, onDelete: () -> Unit, onDismiss: () -> Unit) {
    KitchenLabDialog(
        icon = painterResource(CoreRes.drawable.ic_delete),
        title = stringResource(Res.string.recipe_delete_title),
        confirmText = stringResource(Res.string.recipe_delete),
        confirmTag = "btn_confirm_delete",
        onConfirm = onDelete,
        onDismiss = onDismiss,
        isDestructive = true,
    ) {
        Text(stringResource(Res.string.recipe_delete_message, recipeTitle))
    }
}

@PreviewLightDark
@Composable
private fun DeleteRecipeDialogPreview() {
    PreviewSurface { DeleteRecipeDialog("Barley with squash", {}, {}) }
}
