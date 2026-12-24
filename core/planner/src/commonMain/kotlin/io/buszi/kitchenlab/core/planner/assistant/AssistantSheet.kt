package io.buszi.kitchenlab.core.planner.assistant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun AssistantSheet(
    isOpen: Boolean,
    planId: String,
    onDismiss: () -> Unit,
    viewModel: AssistantViewModel = koinViewModel(key = "assistant-$planId") { parametersOf(planId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    KitchenLabSheet(isOpen, onDismiss) {
        AssistantSheetContent(uiState, viewModel::ask, viewModel::onConfirm)
    }
}
