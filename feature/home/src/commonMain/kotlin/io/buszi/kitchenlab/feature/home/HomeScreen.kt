package io.buszi.kitchenlab.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HomeScreen(
    onOpen: (route: NavKey) -> Unit,
    onOpenDough: () -> Unit,
    onOpenRecipes: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSync: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(LocalLocale.current) { viewModel.loadTexts() }

    HomeContent(uiState, onOpen, onOpenDough, onOpenRecipes, onOpenSettings, onOpenSync, onUpdateClick = viewModel::onUpdateClick)
}
