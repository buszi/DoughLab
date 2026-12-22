package io.buszi.doughlab.feature.pizza.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.doughlab.feature.pizza.plan.model.PlanDetailUiState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun PlanDetailScreen(
    planId: String,
    onBack: () -> Unit,
    viewModel: PlanDetailViewModel = koinViewModel { parametersOf(planId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentOnBack by rememberUpdatedState(onBack)

    LaunchedEffect(uiState) {
        if (uiState == PlanDetailUiState.Deleted) currentOnBack()
    }
    PlanDetailContent(uiState, viewModel::onEvent, onBack)
}
