package io.buszi.doughlab.feature.pizza.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun PizzaCalculatorScreen(
    plannerId: String,
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: PizzaCalculatorViewModel = koinViewModel { parametersOf(plannerId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnPlanSaved by rememberUpdatedState(onPlanSaved)

    LaunchedEffect(viewModel) {
        viewModel.savedPlanIds.collect { currentOnPlanSaved(it) }
    }
    PizzaCalculatorContent(uiState, viewModel::onEvent, viewModel::savePlan, onBack)
}
