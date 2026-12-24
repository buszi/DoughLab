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

/**
 * @param onPlanned receives the id of the new copy, which should take the recipe's place.
 * @param onOpenArchived receives the id of a finished planned recipe.
 */
@Composable
internal fun RecipeScreen(
    route: RecipeRoute,
    onEdit: () -> Unit,
    onChangeWithGemini: () -> Unit,
    onPlanned: (plannedRecipeId: String) -> Unit,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: RecipeViewModel = koinViewModel { parametersOf(route) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnPlanned by rememberUpdatedState(onPlanned)

    LaunchedEffect(uiState) {
        if (uiState == RecipeUiState.Missing) currentOnBack()
    }
    LaunchedEffect(viewModel) {
        viewModel.plannedIds.collect { currentOnPlanned(it) }
    }
    RecipeContent(uiState, viewModel::onEvent, onEdit, onChangeWithGemini, onOpenArchived, onBack)
}
