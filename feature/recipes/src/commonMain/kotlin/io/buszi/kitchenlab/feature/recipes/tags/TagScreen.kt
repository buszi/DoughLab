package io.buszi.kitchenlab.feature.recipes.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.buszi.kitchenlab.feature.recipes.TagRoute
import io.buszi.kitchenlab.feature.recipes.component.DiscardDialog
import io.buszi.kitchenlab.feature.recipes.format.builtInTagNames
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUiState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun TagScreen(route: TagRoute, onBack: () -> Unit, viewModel: TagViewModel = koinViewModel { parametersOf(route) }) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)
    var isDiscarding by rememberSaveable { mutableStateOf(false) }
    val hasChanges = (uiState as? TagUiState.Ready)?.hasChanges == true
    val tagNames = builtInTagNames()

    LaunchedEffect(viewModel) { viewModel.load(tagNames) }
    LaunchedEffect(uiState) { if (uiState == TagUiState.Missing) currentOnBack() }
    LaunchedEffect(viewModel) { viewModel.saves.collect { currentOnBack() } }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = hasChanges,
        onBackCompleted = { isDiscarding = true },
    )
    TagContent(uiState, viewModel::onEvent, onBack = { if (hasChanges) isDiscarding = true else onBack() })
    if (isDiscarding) DiscardDialog(onDiscard = onBack, onDismiss = { isDiscarding = false })
}
