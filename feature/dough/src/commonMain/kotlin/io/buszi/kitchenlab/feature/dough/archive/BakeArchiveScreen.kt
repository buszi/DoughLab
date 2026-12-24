package io.buszi.kitchenlab.feature.dough.archive

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.ui.archive.ArchiveContent
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.theme.colors
import io.buszi.kitchenlab.core.ui.theme.shape
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.bake_archive_empty_hint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun BakeArchiveScreen(
    onOpen: (route: NavKey) -> Unit,
    onBack: () -> Unit,
    viewModel: BakeArchiveViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState = rememberTextFieldState()
    val locale = LocalLocale.current

    LaunchedEffect(locale) { viewModel.onLanguageChange(locale.toLanguageTag()) }
    LaunchedEffect(searchState) {
        snapshotFlow { searchState.text.toString() }.collect(viewModel::onQueryChange)
    }

    ArchiveContent(
        uiState = uiState,
        searchState = searchState,
        emptyHint = stringResource(Res.string.bake_archive_empty_hint),
        onOpen = { bakeId -> viewModel.routeOf(bakeId)?.let(onOpen) },
        onBack = onBack,
        routeOf = viewModel::routeOf,
        badge = { bake ->
            viewModel.plannerOf(bake.id)?.let { planner ->
                val colors = planner.category.colors
                ShapeIcon(painterResource(planner.iconRes), colors.container, colors.onContainer, size = 56.dp, shape = planner.category.shape, photoPath = bake.photoPath)
            }
        },
    )
}
