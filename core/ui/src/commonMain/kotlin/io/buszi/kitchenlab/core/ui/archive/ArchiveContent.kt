package io.buszi.kitchenlab.core.ui.archive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.archive.component.ArchiveCard
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveItemUi
import io.buszi.kitchenlab.core.ui.archive.model.ArchiveUiState
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.navigation.growsInto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.archive
import io.buszi.kitchenlab.core.ui.resources.archive_back
import io.buszi.kitchenlab.core.ui.resources.archive_empty
import io.buszi.kitchenlab.core.ui.resources.archive_no_results
import io.buszi.kitchenlab.core.ui.resources.archive_no_results_hint
import io.buszi.kitchenlab.core.ui.resources.archive_search
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.core.ui.theme.Spacing
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The archive of either section: what was made, when, and how it turned out.
 *
 * @param emptyHint how something gets here.
 * @param routeOf what an item opens, so that its card grows into it, or null.
 * @param badge the photo or icon of an item.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArchiveContent(
    uiState: ArchiveUiState,
    searchState: TextFieldState,
    emptyHint: String,
    onOpen: (id: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    routeOf: (id: String) -> Any? = { null },
    badge: @Composable (ArchiveItemUi) -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.archive), maxLines = 1) },
                navigationIcon = {
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(Res.drawable.ic_arrow_back), stringResource(Res.string.archive_back))
                    }
                },
            )
        },
        // With the keyboard, so that the empty state stays above it.
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        if (uiState.isLoading) return@Scaffold
        val direction = LocalLayoutDirection.current
        val sides = PaddingValues(
            start = insets.calculateStartPadding(direction),
            top = insets.calculateTopPadding(),
            end = insets.calculateEndPadding(direction),
        )
        Box(Modifier.fillMaxSize().padding(sides), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 640.dp)) {
                if (uiState.items.isNotEmpty() || uiState.isFiltered) {
                    KitchenLabSearchBar(
                        state = searchState,
                        placeholder = stringResource(Res.string.archive_search),
                        testTag = "archive_search_bar",
                        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp),
                    )
                }
                if (uiState.items.isEmpty()) {
                    EmptyState(
                        icon = painterResource(if (uiState.isFiltered) Res.drawable.ic_search else Res.drawable.ic_history),
                        title = stringResource(if (uiState.isFiltered) Res.string.archive_no_results else Res.string.archive_empty),
                        modifier = Modifier
                            .padding(bottom = insets.calculateBottomPadding())
                            .testTag(if (uiState.isFiltered) "archive_no_results" else "archive_empty"),
                        hint = if (uiState.isFiltered) stringResource(Res.string.archive_no_results_hint) else emptyHint,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().testTag("archive_list"),
                        contentPadding = PaddingValues(
                            start = Spacing.screenHorizontal,
                            top = 8.dp,
                            end = Spacing.screenHorizontal,
                            bottom = insets.calculateBottomPadding() + 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(uiState.items, key = { it.id }) {
                            ArchiveCard(it, onClick = { onOpen(it.id) }, itemMotion().growsInto(routeOf(it.id)).testTag("archive_card")) { badge(it) }
                        }
                    }
                }
            }
        }
    }
}

private val previewItem = ArchiveItemUi("1", "Friday Napoletana", "4 balls · 65%", Instant.parse("2026-12-26T18:00:00Z"), CookingResult(4, "Less yeast next time"))

@PreviewLightDark
@Composable
private fun ArchivePreview() {
    val items = listOf(previewItem, previewItem.copy(id = "2", title = "Sunday teglia", summary = "2 pans · 80%", result = CookingResult()))
    PreviewSurface { ArchiveContent(ArchiveUiState(isLoading = false, items), rememberTextFieldState(), "", {}, {}) }
}

@PreviewLightDark
@Composable
private fun EmptyArchivePreview() {
    PreviewSurface { ArchiveContent(ArchiveUiState(isLoading = false), rememberTextFieldState(), "Bakes you finish will show up here.", {}, {}) }
}

@PreviewLightDark
@Composable
private fun NothingFoundPreview() {
    PreviewSurface { ArchiveContent(ArchiveUiState(isLoading = false, isFiltered = true), rememberTextFieldState("rye"), "", {}, {}) }
}
