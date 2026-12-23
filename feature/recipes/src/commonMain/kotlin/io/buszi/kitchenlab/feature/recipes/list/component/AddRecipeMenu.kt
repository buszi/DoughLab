package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_paste
import io.buszi.kitchenlab.feature.recipes.resources.recipe_add
import io.buszi.kitchenlab.feature.recipes.resources.recipe_add_close
import io.buszi.kitchenlab.feature.recipes.resources.recipe_add_from_clipboard
import io.buszi.kitchenlab.feature.recipes.resources.recipe_add_in_editor
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** A `+` button that opens into the ways to add a recipe. Fills the screen, so that a tap anywhere else closes it. */
@Composable
internal fun AddRecipeMenu(
    isOpen: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onCreateInEditor: () -> Unit,
    onCreateFromClipboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = isOpen,
        onBackCompleted = { onOpenChange(false) },
    )
    Box(modifier.fillMaxSize()) {
        if (isOpen) Box(Modifier.fillMaxSize().pointerInput(onOpenChange) { detectTapGestures { onOpenChange(false) } })
        FloatingActionButtonMenu(
            expanded = isOpen,
            button = {
                ToggleFloatingActionButton(
                    checked = isOpen,
                    onCheckedChange = onOpenChange,
                    modifier = Modifier.semantics { traversalIndex = -1f }.testTag("btn_add_recipe"),
                    containerColor = ToggleFloatingActionButtonDefaults.containerColor(colors.primary, colors.primary),
                ) {
                    Icon(
                        painter = painterResource(if (checkedProgress > 0.5f) CoreRes.drawable.ic_close else CoreRes.drawable.ic_add),
                        contentDescription = stringResource(if (isOpen) Res.string.recipe_add_close else Res.string.recipe_add),
                        modifier = Modifier.animateIcon(
                            checkedProgress = { checkedProgress },
                            color = ToggleFloatingActionButtonDefaults.iconColor(colors.onPrimary, colors.onPrimary),
                        ),
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
        ) {
            FloatingActionButtonMenuItem(
                onClick = onCreateInEditor,
                text = { Text(stringResource(Res.string.recipe_add_in_editor)) },
                icon = { Icon(painterResource(CoreRes.drawable.ic_edit), contentDescription = null) },
                modifier = Modifier.testTag("menu_create_in_editor"),
            )
            FloatingActionButtonMenuItem(
                onClick = onCreateFromClipboard,
                text = { Text(stringResource(Res.string.recipe_add_from_clipboard)) },
                icon = { Icon(painterResource(Res.drawable.ic_paste), contentDescription = null) },
                modifier = Modifier.testTag("menu_create_from_clipboard"),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AddRecipeMenuPreview() {
    PreviewSurface { AddRecipeMenu(isOpen = false, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun OpenAddRecipeMenuPreview() {
    PreviewSurface { AddRecipeMenu(isOpen = true, {}, {}, {}) }
}
