package io.buszi.kitchenlab.feature.settings.sync

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SyncScreen(onBack: () -> Unit, viewModel: SyncViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SyncContent(uiState, viewModel::onEvent, onBack)
}
