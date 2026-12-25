package io.buszi.kitchenlab.core.planner.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
 * A saved plan, or one bake of it. When baking starts, the same screen goes on with the id of the bake.
 *
 * @param onOpenPlan receives the id of a saved plan, or of a bake in the archive.
 * @param onBakeStarted receives the id of the new bake, which should take the place of what is open here.
 */
@Composable
fun PlanDetailScreen(
    planId: String,
    initialTab: PlanTab,
    onBack: () -> Unit,
    onOpenPlan: (planId: String) -> Unit,
    onBakeStarted: (bakeId: String) -> Unit,
    viewModel: PlanDetailViewModel = koinViewModel(key = planId) { parametersOf(planId) },
) {
    val loadedState by viewModel.uiState.collectAsStateWithLifecycle()
    // While a plan turns into a bake, the plan stays until the bake is loaded.
    var lastState by remember { mutableStateOf<PlanDetailUiState>(PlanDetailUiState.Loading) }
    val isLoading = loadedState == PlanDetailUiState.Loading
    val uiState = if (isLoading) lastState else loadedState
    SideEffect { lastState = uiState }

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
        // What is still shown belongs to the plan, not to the bake.
        onEvent = { if (!isLoading) viewModel.onEvent(it) },
        onStartTimer = requestNotifications,
        onAskAssistant = { isAskingAssistant = true }.takeIf { viewModel.canAskAssistant },
        onOpenPlan = onOpenPlan,
        onBack = onBack,
        initialTab = initialTab,
        areNotificationsOff = areNotificationsOff,
    )
    AssistantSheet(isAskingAssistant, planId, onDismiss = { isAskingAssistant = false })
}
