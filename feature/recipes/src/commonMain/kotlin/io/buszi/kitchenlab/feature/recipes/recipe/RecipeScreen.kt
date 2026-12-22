package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun RecipeScreen(
    route: RecipeRoute,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    viewModel: RecipeViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)

    LaunchedEffect(uiState) {
        if (uiState == RecipeUiState.Missing) currentOnBack()
    }
    RecipeContent(uiState, viewModel::onEvent, onEdit, onBack)
}
