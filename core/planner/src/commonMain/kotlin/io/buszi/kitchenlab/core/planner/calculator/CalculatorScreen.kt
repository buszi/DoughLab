package io.buszi.kitchenlab.core.planner.calculator

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.core.math.dough.EditableDoughConfig

/** Connects a planner's [content] to its [viewModel]. */
@Composable
fun <C : EditableDoughConfig<C>> CalculatorScreen(
    viewModel: CalculatorViewModel<C>,
    onPlanSaved: (planId: String) -> Unit,
    content: @Composable (CalculatorUiState<C>) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnPlanSaved by rememberUpdatedState(onPlanSaved)

    LaunchedEffect(viewModel) {
        viewModel.savedPlanIds.collect { currentOnPlanSaved(it) }
    }
    content(uiState)
}
