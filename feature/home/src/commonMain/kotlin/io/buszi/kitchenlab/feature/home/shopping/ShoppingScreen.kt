package io.buszi.kitchenlab.feature.home.shopping

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ShoppingScreen(onBack: () -> Unit, viewModel: ShoppingViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(LocalLocale.current) { viewModel.loadTexts() }

    ShoppingContent(uiState, viewModel::onCheckedChange, onBack)
}
