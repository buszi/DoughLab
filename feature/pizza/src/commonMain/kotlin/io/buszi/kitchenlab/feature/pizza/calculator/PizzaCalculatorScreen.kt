package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun PizzaCalculatorScreen(
    plannerId: String,
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: PizzaCalculatorViewModel = koinViewModel { parametersOf(plannerId) },
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        PizzaCalculatorContent(uiState, viewModel::onEvent, viewModel::update, viewModel::savePlan, onBack)
    }
}
