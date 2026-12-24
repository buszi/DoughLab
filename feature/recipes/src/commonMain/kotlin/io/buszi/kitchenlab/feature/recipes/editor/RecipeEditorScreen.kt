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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalClipboard
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.buszi.kitchenlab.core.ui.clipboard.readText
import io.buszi.kitchenlab.core.ui.clipboard.writeText
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.component.DiscardDialog
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorEffect
import io.buszi.kitchenlab.feature.recipes.format.builtInTagNames
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_removed
import io.buszi.kitchenlab.feature.recipes.resources.editor_undo
import io.buszi.kitchenlab.feature.recipes.resources.paste_done
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun RecipeEditorScreen(
    route: RecipeEditorRoute,
    onOpenShared: () -> Unit,
    onClose: () -> Unit,
    viewModel: RecipeEditorViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val numberFormat = rememberNumberFormat()
    val tagNames = builtInTagNames()
    val currentOnClose by rememberUpdatedState(onClose)
    val currentOnOpenShared by rememberUpdatedState(onOpenShared)
    val listState = rememberLazyListState()
    val snackbars = remember { SnackbarHostState() }
    val removedText by rememberUpdatedState(stringResource(Res.string.editor_removed))
    val pastedText by rememberUpdatedState(stringResource(Res.string.paste_done))
    val undoText by rememberUpdatedState(stringResource(Res.string.editor_undo))
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var isDiscarding by rememberSaveable { mutableStateOf(false) }

    suspend fun offerUndo(message: String, undo: RecipeEditorEvent) {
        snackbars.currentSnackbarData?.dismiss()
        val result = snackbars.showSnackbar(message, undoText, duration = SnackbarDuration.Long)
        if (result == SnackbarResult.ActionPerformed) viewModel.onEvent(undo)
    }

    LaunchedEffect(viewModel) { viewModel.load(numberFormat, tagNames) }
    val lifecycleOwner = LocalLifecycleOwner.current
    // Not one that was just closed and is still leaving the screen.
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.receiveShared() }
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                RecipeEditorEffect.Close -> currentOnClose()
                RecipeEditorEffect.OpenShared -> currentOnOpenShared()
                is RecipeEditorEffect.ShowProblem -> launch { listState.animateScrollToItem(viewModel.uiState.value.draft.itemIndexOf(effect.entryId)) }
                RecipeEditorEffect.OfferUndo -> launch { offerUndo(removedText, RecipeEditorEvent.UndoRemove) }
                RecipeEditorEffect.OfferUndoPaste -> launch { offerUndo(pastedText, RecipeEditorEvent.UndoPaste) }
            }
        }
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = uiState.preview != null || uiState.draft.hasChanges,
        onBackCompleted = { if (uiState.preview != null) viewModel.onEvent(RecipeEditorEvent.ClosePreview) else isDiscarding = true },
    )

    val onPaste: () -> Unit = { scope.launch { viewModel.onEvent(RecipeEditorEvent.Paste(clipboard.readText())) } }
    val preview = uiState.preview
    if (preview != null) {
        PastePreviewContent(
            recipe = preview,
            revision = uiState.revision,
            tags = uiState.previewTags,
            leftOutTags = uiState.draft.leftOutTags,
            hasPasteFailed = uiState.draft.hasPasteFailed,
            onNewTagChange = { name, isChosen -> viewModel.onEvent(RecipeEditorEvent.ChangeNewTag(name, isChosen)) },
            onCopyProblems = { scope.launch { clipboard.writeText(it) } },
            onPaste = onPaste,
            onContinue = { viewModel.onEvent(RecipeEditorEvent.ContinueInEditor(numberFormat)) },
            onClose = { viewModel.onEvent(RecipeEditorEvent.ClosePreview) },
        )
        return
    }
    uiState.changePrompt?.let { prompt ->
        ChangeWithGeminiContent(
            title = uiState.draft.title,
            hasPasteFailed = uiState.draft.hasPasteFailed,
            onCopy = { scope.launch { clipboard.writeText(prompt) } },
            onPaste = onPaste,
            onClose = onClose,
        )
        return
    }
    RecipeEditorContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onClose = { if (uiState.draft.hasChanges) isDiscarding = true else onClose() },
        onPaste = onPaste,
        listState = listState,
        snackbars = snackbars,
    )
    if (isDiscarding) DiscardDialog(onDiscard = onClose, onDismiss = { isDiscarding = false })
}
