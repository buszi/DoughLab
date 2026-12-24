package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_copy
import io.buszi.kitchenlab.feature.recipes.resources.ic_more
import io.buszi.kitchenlab.feature.recipes.resources.recipe_delete
import io.buszi.kitchenlab.feature.recipes.resources.recipe_duplicate
import io.buszi.kitchenlab.feature.recipes.resources.recipe_menu
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param onDuplicate null if the recipe can't be read. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun RecipeMenu(recipeTitle: String, onDuplicate: (() -> Unit)?, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var isOpen by remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton({ isOpen = true }, IconButtonDefaults.shapes(), Modifier.size(Spacing.minTouchTarget).testTag("recipe_menu")) {
            Icon(
                painter = painterResource(Res.drawable.ic_more),
                contentDescription = stringResource(Res.string.recipe_menu, recipeTitle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }, modifier = Modifier.exposeTestTags()) {
            if (onDuplicate != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(Res.string.recipe_duplicate)) },
                    onClick = {
                        isOpen = false
                        onDuplicate()
                    },
                    modifier = Modifier.testTag("menu_duplicate"),
                    leadingIcon = { Icon(painterResource(Res.drawable.ic_copy), contentDescription = null) },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.recipe_delete)) },
                onClick = {
                    isOpen = false
                    onDelete()
                },
                modifier = Modifier.testTag("menu_delete"),
                leadingIcon = { Icon(painterResource(CoreRes.drawable.ic_delete), contentDescription = null) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RecipeMenuPreview() {
    PreviewSurface { RecipeMenu("Barley with squash", {}, {}) }
}
