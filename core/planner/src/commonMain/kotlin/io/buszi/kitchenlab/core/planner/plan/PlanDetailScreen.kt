package io.buszi.kitchenlab.core.planner.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.core.planner.assistant.AssistantSheet
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.ui.permission.rememberNotificationPermissionRequest
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * A saved plan, or one bake of it.
 *
 * @param onOpenBake receives the id of a bake in the archive.
 * @param onBakeStarted receives the id of the new bake, which should take the plan's place.
 */
@Composable
fun PlanDetailScreen(
    planId: String,
    initialTab: PlanTab,
    onBack: () -> Unit,
    onOpenBake: (bakeId: String) -> Unit,
    onBakeStarted: (bakeId: String) -> Unit,
    viewModel: PlanDetailViewModel = koinViewModel { parametersOf(planId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnBakeStarted by rememberUpdatedState(onBakeStarted)

    var areNotificationsOff by rememberSaveable { mutableStateOf(false) }
    var isAskingAssistant by rememberSaveable { mutableStateOf(false) }
    // The timer also shows on Home, so it starts either way.
    val requestNotifications = rememberNotificationPermissionRequest { isGranted ->
        areNotificationsOff = !isGranted
        viewModel.onEvent(PlanDetailEvent.StartTimer)
    }

    LaunchedEffect(uiState) {
        if (uiState == PlanDetailUiState.Closed) currentOnBack()
    }
    LaunchedEffect(viewModel) {
        viewModel.startedBakeIds.collect { currentOnBakeStarted(it) }
    }
    PlanDetailContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onStartTimer = requestNotifications,
        onAskAssistant = { isAskingAssistant = true }.takeIf { viewModel.canAskAssistant },
        onOpenBake = onOpenBake,
        onBack = onBack,
        initialTab = initialTab,
        areNotificationsOff = areNotificationsOff,
    )
    if (isAskingAssistant) AssistantSheet(planId, onDismiss = { isAskingAssistant = false })
}
