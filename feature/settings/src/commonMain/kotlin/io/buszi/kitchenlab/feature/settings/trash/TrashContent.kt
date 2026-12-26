package io.buszi.kitchenlab.feature.settings.trash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.sync.trash.TrashProblem
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.LazyListSegment
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.settings.SettingsScaffold
import io.buszi.kitchenlab.feature.settings.component.WarningCard
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.settings_trash
import io.buszi.kitchenlab.feature.settings.resources.trash_empty
import io.buszi.kitchenlab.feature.settings.resources.trash_empty_title
import io.buszi.kitchenlab.feature.settings.resources.trash_intro
import io.buszi.kitchenlab.feature.settings.resources.trash_partial
import io.buszi.kitchenlab.feature.settings.resources.trash_retry
import io.buszi.kitchenlab.feature.settings.sync.component.failureText
import io.buszi.kitchenlab.feature.settings.trash.component.DeleteForGoodDialog
import io.buszi.kitchenlab.feature.settings.trash.component.TrashItemIcon
import io.buszi.kitchenlab.feature.settings.trash.component.TrashItemSheet
import io.buszi.kitchenlab.feature.settings.trash.component.deletedText
import io.buszi.kitchenlab.feature.settings.trash.component.nameOf
import io.buszi.kitchenlab.feature.settings.trash.component.problemText
import io.buszi.kitchenlab.feature.settings.trash.model.TrashItemUi
import io.buszi.kitchenlab.feature.settings.trash.model.TrashUiState
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** What was deleted, with a sheet to bring an item back or delete it for good. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TrashContent(uiState: TrashUiState, onEvent: (TrashEvent) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }
    var isEmptying by rememberSaveable { mutableStateOf(false) }

    SettingsScaffold(
        title = stringResource(Res.string.settings_trash),
        onBack = onBack,
        modifier = modifier,
        actions = {
            if (uiState.items.isNotEmpty()) {
                TextButton({ isEmptying = true }, ButtonDefaults.shapes(), Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_empty_trash"), enabled = !uiState.isWorking) {
                    Text(stringResource(Res.string.trash_empty))
                }
            }
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()), contentAlignment = Alignment.TopCenter) {
            if (uiState.items.isEmpty() && !uiState.isLoading && uiState.failure == null && uiState.problem == null) {
                EmptyState(painterResource(CoreRes.drawable.ic_delete), stringResource(Res.string.trash_empty_title), Modifier.testTag("trash_empty"), stringResource(Res.string.trash_intro))
            } else {
                TrashList(uiState, onOpen = { openId = it }, onRetry = { onEvent(TrashEvent.Retry) }, bottomPadding = PaddingValues(bottom = insets.calculateBottomPadding()))
            }
            if (uiState.isLoading || uiState.isWorking) LinearWavyProgressIndicator(Modifier.fillMaxWidth().testTag("trash_progress"))
        }
    }

    KitchenLabSheet(uiState.items.find { it.id == openId }, onDismiss = { openId = null }) { item ->
        TrashItemSheet(
            item = item,
            onBringBack = {
                openId = null
                onEvent(TrashEvent.BringBack(item.id))
            },
            onDelete = {
                openId = null
                deletingId = item.id
            },
        )
    }
    uiState.items.find { it.id == deletingId }?.let { item ->
        DeleteForGoodDialog(
            name = nameOf(item),
            hasServer = uiState.hasServer,
            onDelete = {
                deletingId = null
                onEvent(TrashEvent.DeleteForGood(item.id))
            },
            onDismiss = { deletingId = null },
        )
    }
    if (isEmptying) {
        DeleteForGoodDialog(
            name = null,
            hasServer = uiState.hasServer,
            onDelete = {
                isEmptying = false
                onEvent(TrashEvent.Empty)
            },
            onDismiss = { isEmptying = false },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TrashList(uiState: TrashUiState, onOpen: (id: String) -> Unit, onRetry: () -> Unit, bottomPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("trash_list"),
        contentPadding = PaddingValues(Spacing.screenHorizontal, 16.dp, Spacing.screenHorizontal, bottomPadding.calculateBottomPadding() + 16.dp),
    ) {
        item(key = "intro") {
            Text(stringResource(Res.string.trash_intro), itemMotion().padding(bottom = 16.dp), MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        }
        uiState.problem?.let { problem ->
            item(key = "problem") { WarningCard(problemText(problem), itemMotion().padding(bottom = 16.dp).testTag("trash_problem")) }
        }
        uiState.failure?.let { failure ->
            item(key = "failure") {
                WarningCard(stringResource(Res.string.trash_partial, failureText(failure)), itemMotion().padding(bottom = 16.dp).testTag("trash_failure")) {
                    TextButton(
                        onClick = onRetry,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.align(Alignment.End).heightIn(min = Spacing.minTouchTarget).testTag("btn_trash_retry"),
                        enabled = !uiState.isWorking,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer),
                    ) {
                        Text(stringResource(Res.string.trash_retry))
                    }
                }
            }
        }
        itemsIndexed(uiState.items, key = { _, item -> item.id }) { index, item ->
            LazyListSegment(index, uiState.items.size, Modifier.testTag("trash_item"), onClick = { if (!uiState.isWorking) onOpen(item.id) }) {
                Row(Modifier.padding(Spacing.cardPadding), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    TrashItemIcon(item)
                    Column(Modifier.weight(1f)) {
                        Text(nameOf(item), Modifier.testTag("trash_item_name"), style = MaterialTheme.typography.titleMedium)
                        Text(deletedText(item), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium.tabular())
                    }
                }
            }
        }
    }
}

private val previewTime = Instant.parse("2026-12-25T18:00:00Z")
private val previewItems = listOf(
    TrashItemUi("1", ItemType.RECIPE, "Barley with squash", previewTime),
    TrashItemUi("2", ItemType.BAKE, "Friday Napoletana", previewTime, photoCount = 2),
    TrashItemUi("3", ItemType.PHOTO, null, previewTime),
    TrashItemUi("4", ItemType.TAG, "For work", previewTime),
)

@PreviewLightDark
@Composable
private fun TrashPreview() {
    PreviewSurface { TrashContent(TrashUiState(previewItems, isLoading = false), {}, {}) }
}

@PreviewLightDark
@Composable
private fun TrashOfflinePreview() {
    PreviewSurface { TrashContent(TrashUiState(previewItems, isLoading = false, failure = SyncFailure.UNREACHABLE, problem = TrashProblem.NameTaken), {}, {}) }
}

@PreviewLightDark
@Composable
private fun TrashEmptyPreview() {
    PreviewSurface { TrashContent(TrashUiState(isLoading = false), {}, {}) }
}
