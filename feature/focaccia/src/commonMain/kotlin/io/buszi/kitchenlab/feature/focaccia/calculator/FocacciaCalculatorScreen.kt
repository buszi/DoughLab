package io.buszi.kitchenlab.feature.focaccia.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun FocacciaCalculatorScreen(
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: FocacciaCalculatorViewModel = koinViewModel(),
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        FocacciaCalculatorContent(uiState, viewModel::onEvent, viewModel::update, viewModel::savePlan, onBack)
    }
}
