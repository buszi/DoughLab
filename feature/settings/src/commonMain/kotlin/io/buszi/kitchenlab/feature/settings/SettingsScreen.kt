package io.buszi.kitchenlab.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun SettingsScreen(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val sync by viewModel.sync.collectAsStateWithLifecycle()
    SettingsContent(sync, viewModel.versionName, onOpen, onBack)
}
