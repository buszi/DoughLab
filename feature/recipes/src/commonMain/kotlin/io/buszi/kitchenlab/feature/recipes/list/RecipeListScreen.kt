package io.buszi.kitchenlab.feature.recipes.list

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.feature.recipes.format.builtInTagNames
import io.buszi.kitchenlab.feature.recipes.list.component.DeleteRecipeDialog
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_copy_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun RecipeListScreen(
    onOpen: (recipeId: String) -> Unit,
    onOpenPlanned: (plannedRecipeId: String) -> Unit,
    onAdd: (isFromClipboard: Boolean) -> Unit,
    onManageTags: () -> Unit,
    onOpenArchive: () -> Unit,
    viewModel: RecipeListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState = rememberTextFieldState()
    var deletedId by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val tagNames = builtInTagNames()
    LaunchedEffect(tagNames) { viewModel.onTagNamesChange(tagNames) }
    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.collect(viewModel::onQueryChange)
    }

    RecipeListContent(
        uiState = uiState,
        searchState = searchState,
        onTabSelect = viewModel::onTabSelect,
        onTagChange = viewModel::onTagChange,
        onTagsClear = viewModel::onTagsClear,
        onOpen = onOpen,
        onOpenPlanned = onOpenPlanned,
        onAdd = onAdd,
        onManageTags = onManageTags,
        onOpenArchive = onOpenArchive,
        onDuplicate = { recipe -> scope.launch { viewModel.duplicate(recipe.id, getString(Res.string.recipe_copy_title, recipe.title)) } },
        onDelete = { deletedId = it.id },
    )
    uiState.recipes.find { it.id == deletedId }?.let { recipe ->
        DeleteRecipeDialog(
            recipeTitle = recipe.title,
            onDelete = {
                viewModel.delete(recipe.id)
                deletedId = null
            },
            onDismiss = { deletedId = null },
        )
    }
}
