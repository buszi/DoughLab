package io.buszi.kitchenlab.feature.recipes.editor

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.editor.component.DiscardDialog
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorEffect
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_removed
import io.buszi.kitchenlab.feature.recipes.resources.editor_undo
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun RecipeEditorScreen(
    route: RecipeEditorRoute,
    onClose: () -> Unit,
    viewModel: RecipeEditorViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val numberFormat = rememberNumberFormat()
    val currentOnClose by rememberUpdatedState(onClose)
    val listState = rememberLazyListState()
    val snackbars = remember { SnackbarHostState() }
    val removedText by rememberUpdatedState(stringResource(Res.string.editor_removed))
    val undoText by rememberUpdatedState(stringResource(Res.string.editor_undo))
    var isDiscarding by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) { viewModel.load(numberFormat) }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RecipeEditorEffect.Close -> currentOnClose()
                is RecipeEditorEffect.ShowProblem -> launch { listState.animateScrollToItem(viewModel.uiState.value.draft.itemIndexOf(effect.entryId)) }
                RecipeEditorEffect.OfferUndo -> {
                    snackbars.currentSnackbarData?.dismiss()
                    launch {
                        val result = snackbars.showSnackbar(removedText, undoText, duration = SnackbarDuration.Long)
                        if (result == SnackbarResult.ActionPerformed) viewModel.onEvent(RecipeEditorEvent.UndoRemove)
                    }
                }
            }
        }
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = uiState.draft.hasChanges,
        onBackCompleted = { isDiscarding = true },
    )

    RecipeEditorContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onClose = { if (uiState.draft.hasChanges) isDiscarding = true else onClose() },
        listState = listState,
        snackbars = snackbars,
    )
    if (isDiscarding) DiscardDialog(onDiscard = onClose, onDismiss = { isDiscarding = false })
}
