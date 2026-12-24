package io.buszi.kitchenlab.feature.recipes.cooking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.core.ui.permission.rememberNotificationPermissionRequest
import io.buszi.kitchenlab.feature.recipes.CookingRoute
import io.buszi.kitchenlab.feature.recipes.cooking.model.CookingUiState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** @param onFinished called when the planned recipe was finished or deleted, so there is nothing to go back to. */
@Composable
internal fun CookingScreen(
    route: CookingRoute,
    onFinished: () -> Unit,
    onBack: () -> Unit,
    viewModel: CookingViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(uiState) {
        if (uiState == CookingUiState.Closed) currentOnFinished()
    }
    // The timer starts and rings either way, but without notifications it can be stopped only here.
    val requestNotifications = rememberNotificationPermissionRequest {}
    CookingContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onStartTimer = {
            viewModel.onEvent(it)
            requestNotifications()
        },
        onBack = onBack,
    )
}
