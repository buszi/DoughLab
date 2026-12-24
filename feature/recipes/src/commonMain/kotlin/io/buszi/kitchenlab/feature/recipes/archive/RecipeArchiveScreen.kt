package io.buszi.kitchenlab.feature.recipes.archive

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.core.ui.archive.ArchiveContent
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveItemUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveUiState
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.archive.model.FinishedRecipeUi
import io.buszi.kitchenlab.feature.recipes.format.sizeText
import io.buszi.kitchenlab.feature.recipes.look.RecipeShape
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_archive_empty_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipe_unreadable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun RecipeArchiveScreen(
    onOpen: (plannedRecipeId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: RecipeArchiveViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState = rememberTextFieldState()

    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.collect(viewModel::onQueryChange)
    }

    ArchiveContent(
        uiState = ArchiveUiState(uiState.isLoading, uiState.recipes.map { key(it.id) { archiveItem(it) } }, uiState.isFiltered),
        searchState = searchState,
        emptyHint = stringResource(Res.string.recipe_archive_empty_hint),
        onOpen = onOpen,
        onBack = onBack,
        routeOf = ::PlannedRecipeRoute,
        badge = { item ->
            uiState.recipes.find { it.id == item.id }?.look?.let { look ->
                ShapeIcon(painterResource(look.icon), look.tone.colors.container, look.tone.colors.onContainer, size = 56.dp, shape = RecipeShape, photoPath = item.photoPath)
            }
        },
    )
}

@Composable
private fun archiveItem(recipe: FinishedRecipeUi) = ArchiveItemUi(
    id = recipe.id,
    title = recipe.title,
    summary = recipe.scaled?.let { sizeText(it) } ?: stringResource(Res.string.recipe_unreadable),
    cookedAt = recipe.cookedAt,
    result = recipe.result,
    photoPath = recipe.photoPath,
)
