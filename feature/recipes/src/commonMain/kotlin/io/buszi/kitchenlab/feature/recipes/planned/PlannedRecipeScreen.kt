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

/**
 * @param onOpenArchived receives the id of a finished planned recipe.
 * @param onOpenRecipe receives the id of the recipe it was copied from.
 * @param onPlannedAgain receives the id of a new copy, which should take the place of the archived one.
 */
@Composable
internal fun PlannedRecipeScreen(
    route: PlannedRecipeRoute,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onOpenRecipe: (recipeId: String) -> Unit,
    onPlannedAgain: (plannedRecipeId: String) -> Unit,
    onCook: () -> Unit,
    onBack: () -> Unit,
    viewModel: PlannedRecipeViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnPlannedAgain by rememberUpdatedState(onPlannedAgain)

    LaunchedEffect(uiState) {
        if (uiState == PlannedRecipeUiState.Closed) currentOnBack()
    }
    LaunchedEffect(viewModel) {
        viewModel.plannedIds.collect { currentOnPlannedAgain(it) }
    }
    PlannedRecipeContent(uiState, viewModel::onEvent, onOpenArchived, onOpenRecipe, onCook, onBack)
}
