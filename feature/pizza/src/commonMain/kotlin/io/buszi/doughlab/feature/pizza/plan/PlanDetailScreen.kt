package io.buszi.doughlab.feature.pizza.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.doughlab.core.ui.permission.rememberNotificationPermissionRequest
import io.buszi.doughlab.feature.pizza.assistant.AssistantSheet
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import io.buszi.doughlab.feature.pizza.plan.model.PlanTab
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun PlanDetailScreen(
    planId: String,
    initialTab: PlanTab,
    onBack: () -> Unit,
    viewModel: PlanDetailViewModel = koinViewModel { parametersOf(planId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentOnBack by rememberUpdatedState(onBack)

    var areNotificationsOff by rememberSaveable { mutableStateOf(false) }
    var isAskingAssistant by rememberSaveable { mutableStateOf(false) }
    // The timer also shows on Home, so it starts either way.
    val requestNotifications = rememberNotificationPermissionRequest { isGranted ->
        areNotificationsOff = !isGranted
        viewModel.onEvent(PlanDetailEvent.StartTimer)
    }

    LaunchedEffect(uiState) {
        if (uiState == PlanDetailUiState.Deleted) currentOnBack()
    }
    PlanDetailContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onStartTimer = requestNotifications,
        onAskAssistant = { isAskingAssistant = true }.takeIf { viewModel.canAskAssistant },
        onBack = onBack,
        initialTab = initialTab,
        areNotificationsOff = areNotificationsOff,
    )
    if (isAskingAssistant) AssistantSheet(planId, onDismiss = { isAskingAssistant = false })
}
