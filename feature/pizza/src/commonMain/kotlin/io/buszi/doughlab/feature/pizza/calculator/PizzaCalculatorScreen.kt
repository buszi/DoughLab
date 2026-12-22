package io.buszi.doughlab.feature.pizza.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun PizzaCalculatorScreen(
    plannerId: String,
    onBack: () -> Unit,
    viewModel: PizzaCalculatorViewModel = koinViewModel { parametersOf(plannerId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PizzaCalculatorContent(uiState, viewModel::onEvent, onBack)
}
