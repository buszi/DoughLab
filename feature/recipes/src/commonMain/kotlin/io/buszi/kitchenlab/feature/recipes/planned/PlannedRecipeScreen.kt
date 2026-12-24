package io.buszi.kitchenlab.feature.recipes.planned

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.planned.model.PlannedRecipeUiState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** @param onOpenArchived receives the id of a finished planned recipe. */
@Composable
internal fun PlannedRecipeScreen(
    route: PlannedRecipeRoute,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onCook: () -> Unit,
    onBack: () -> Unit,
    viewModel: PlannedRecipeViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)

    LaunchedEffect(uiState) {
        if (uiState == PlannedRecipeUiState.Closed) currentOnBack()
    }
    PlannedRecipeContent(uiState, viewModel::onEvent, onOpenArchived, onCook, onBack)
}
