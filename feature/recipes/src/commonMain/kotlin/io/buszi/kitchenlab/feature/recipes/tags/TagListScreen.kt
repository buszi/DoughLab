package io.buszi.kitchenlab.feature.recipes.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.buszi.kitchenlab.feature.recipes.format.builtInTagNames
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.tags_add
import io.buszi.kitchenlab.feature.recipes.tags.component.TagNameDialog
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TagListScreen(
    onOpen: (tagId: String) -> Unit,
    onOpenNew: (tagId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: TagListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnOpenNew by rememberUpdatedState(onOpenNew)
    val tagNames = builtInTagNames()
    var isAdding by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) { viewModel.addedIds.collect { currentOnOpenNew(it) } }
    TagListContent(uiState, onOpen, onAdd = { isAdding = true }, onBack)
    if (isAdding) {
        TagNameDialog(
            title = stringResource(Res.string.tags_add),
            initial = "",
            isTaken = { name -> uiState.tags.map { it.tag }.hasName(name, tagNames) },
            onSave = {
                isAdding = false
                viewModel.add(it, tagNames)
            },
            onDismiss = { isAdding = false },
        )
    }
}
