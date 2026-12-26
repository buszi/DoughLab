package io.buszi.kitchenlab.feature.settings.trash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TrashScreen(onBack: () -> Unit, viewModel: TrashViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TrashContent(uiState, viewModel::onEvent, onBack)
}
