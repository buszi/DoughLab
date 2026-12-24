package io.buszi.kitchenlab.feature.dough

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DoughHomeScreen(
    onOpen: (route: NavKey) -> Unit,
    viewModel: DoughHomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState = rememberTextFieldState()

    LaunchedEffect(LocalLocale.current) { viewModel.loadTexts() }
    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.collect(viewModel::onQueryChange)
    }

    DoughHomeContent(
        uiState = uiState,
        searchState = searchState,
        onCategorySelect = viewModel::onCategorySelect,
        onTabSelect = viewModel::onTabSelect,
        onOpen = onOpen,
    )
}
