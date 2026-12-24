package io.buszi.kitchenlab.feature.recipes.planned

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.component.EditResultSheet
import io.buszi.kitchenlab.core.ui.component.FinishSheet
import io.buszi.kitchenlab.core.ui.component.LastResultCard
import io.buszi.kitchenlab.core.ui.component.ResultCard
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.ProgressPill
import io.buszi.kitchenlab.feature.recipes.component.ShareIngredientsButton
import io.buszi.kitchenlab.feature.recipes.component.recipeIngredients
import io.buszi.kitchenlab.feature.recipes.component.recipeSteps
import io.buszi.kitchenlab.feature.recipes.component.sampleLastResult
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.format.sizeText
import io.buszi.kitchenlab.feature.recipes.planned.component.DeletePlannedDialog
import io.buszi.kitchenlab.feature.recipes.planned.model.PlannedRecipeUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.archived_delete
import io.buszi.kitchenlab.feature.recipes.resources.planned_delete
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish_message
import io.buszi.kitchenlab.feature.recipes.resources.planned_finish_title
import io.buszi.kitchenlab.feature.recipes.resources.planned_for
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import io.buszi.kitchenlab.feature.recipes.resources.recipe_clear_ticks
import io.buszi.kitchenlab.feature.recipes.resources.recipe_unreadable
import io.buszi.kitchenlab.feature.recipes.scaling.component.ScalingCard
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlannedRecipeContent(
    uiState: PlannedRecipeUiState,
    onEvent: (PlannedRecipeEvent) -> Unit,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFinishing by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    var isEditingResult by rememberSaveable { mutableStateOf(false) }
    val isArchived = uiState.archived != null
    val isReady = uiState is PlannedRecipeUiState.Ready
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onBack, Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
                actions = {
                    if (!isArchived) {
                        TextButton({ isFinishing = true }, Modifier.testTag("btn_finish_planned"), enabled = isReady) {
                            Text(stringResource(CoreRes.string.finish))
                        }
                    }
                    IconButton(
                        onClick = { isDeleting = true },
                        modifier = Modifier.testTag("btn_delete_planned"),
                        enabled = isReady || uiState is PlannedRecipeUiState.Unreadable,
                    ) {
                        Icon(painterResource(CoreRes.drawable.ic_delete), stringResource(if (isArchived) Res.string.archived_delete else Res.string.planned_delete))
                    }
                },
            )
        },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            when (uiState) {
                is PlannedRecipeUiState.Ready -> PlannedRecipeList(
                    state = uiState,
                    onEvent = onEvent,
                    onEditResult = { isEditingResult = true },
                    onOpenArchived = onOpenArchived,
                    bottomPadding = insets.calculateBottomPadding() + 32.dp,
                )
                is PlannedRecipeUiState.Unreadable -> Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = Spacing.screenHorizontal)) {
                    PlannedTitle(uiState.title)
                    uiState.archived?.let { ArchivedDetails(it, size = null, onEditResult = { isEditingResult = true }) }
                    Text(stringResource(Res.string.recipe_unreadable), style = MaterialTheme.typography.bodyLarge)
                }
                PlannedRecipeUiState.Loading, PlannedRecipeUiState.Closed -> Unit
            }
        }
    }
    FinishSheet(
        isOpen = isFinishing,
        title = stringResource(Res.string.planned_finish_title),
        message = stringResource(Res.string.planned_finish_message),
        onFinish = { result ->
            isFinishing = false
            onEvent(PlannedRecipeEvent.Finish(result))
        },
        onDismiss = { isFinishing = false },
    )
    uiState.archived?.let { archived ->
        EditResultSheet(
            isOpen = isEditingResult,
            result = archived.result,
            onSave = { result ->
                isEditingResult = false
                onEvent(PlannedRecipeEvent.SaveResult(result))
            },
            onDismiss = { isEditingResult = false },
        )
    }
    if (isDeleting) {
        DeletePlannedDialog(
            isArchived = isArchived,
            onConfirm = {
                isDeleting = false
                onEvent(PlannedRecipeEvent.Delete)
            },
            onDismiss = { isDeleting = false },
        )
    }
}

@Composable
private fun PlannedRecipeList(
    state: PlannedRecipeUiState.Ready,
    onEvent: (PlannedRecipeEvent) -> Unit,
    onEditResult: () -> Unit,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    bottomPadding: Dp,
) {
    val archived = state.archived
    LazyColumn(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("recipe_content"),
        contentPadding = PaddingValues(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = bottomPadding),
    ) {
        item(key = "title") {
            PlannedTitle(state.scaled.recipe.title)
            if (archived != null) ArchivedDetails(archived, sizeText(state.scaled), onEditResult) else DateAndProgress(state)
        }
        state.lastResult?.let { last ->
            item(key = "last_result") { LastResultCard(last, onClick = { onOpenArchived(last.id) }, Modifier.padding(bottom = 16.dp)) }
        }
        if (archived == null) {
            item(key = "scaling") { ScalingCard(state.scaled, onEvent = { onEvent(PlannedRecipeEvent.ChangeSize(it)) }) }
        }
        recipeIngredients(
            scaled = state.scaled,
            tickedIds = state.tickedIds.takeIf { archived == null },
            onTick = { id, isTicked -> onEvent(PlannedRecipeEvent.TickIngredient(id, isTicked)) },
            titleAction = {
                if (archived == null && state.tickedIds.isNotEmpty()) {
                    TextButton({ onEvent(PlannedRecipeEvent.ClearTicks) }, Modifier.alignByBaseline().testTag("btn_clear_ticks")) {
                        Text(stringResource(Res.string.recipe_clear_ticks))
                    }
                }
                if (archived == null) ShareIngredientsButton(state.scaled, Modifier.align(Alignment.Bottom), state.tickedIds)
            },
        )
        recipeSteps(state.scaled.recipe.stepSections)
    }
}

@Composable
private fun PlannedTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(bottom = 4.dp).semantics { heading() }.testTag("recipe_heading"),
        style = MaterialTheme.typography.headlineMedium,
    )
}

/** @param size null if the recipe can't be read. */
@Composable
private fun ArchivedDetails(archived: ArchivedUi, size: String?, onEditResult: () -> Unit) {
    Column(Modifier.padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = rememberDateFormat().dayAndYear(archived.cookedAt),
            modifier = Modifier.testTag("recipe_cooked_on"),
            style = MaterialTheme.typography.titleMedium.tabular(),
        )
        if (size != null) {
            Text(
                text = size,
                modifier = Modifier.testTag("archived_size"),
                style = MaterialTheme.typography.bodyLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ResultCard(archived.result, onEditResult, Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun DateAndProgress(state: PlannedRecipeUiState.Ready) {
    val dates = rememberDateFormat()
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.planned_for, dates.day(state.plannedFor), dates.time(state.plannedFor)),
            modifier = Modifier.weight(1f).testTag("planned_time"),
            style = MaterialTheme.typography.labelLarge.tabular(),
        )
        ProgressPill(state.tickedIds.size, state.scaled.recipe.ingredients.size)
    }
}

@PreviewLightDark
@Composable
private fun PlannedRecipePreview() {
    val scaled = sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))
    PreviewSurface { PlannedRecipeContent(PlannedRecipeUiState.Ready(scaled, Instant.parse("2026-12-26T18:00:00Z"), setOf("2"), lastResult = sampleLastResult), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun ArchivedRecipePreview() {
    val scaled = sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))
    val cookedAt = Instant.parse("2026-12-26T18:00:00Z")
    PreviewSurface { PlannedRecipeContent(PlannedRecipeUiState.Ready(scaled, cookedAt, setOf("2"), ArchivedUi(cookedAt, CookingResult(4, "More sage"))), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun UnreadablePlannedRecipePreview() {
    PreviewSurface { PlannedRecipeContent(PlannedRecipeUiState.Unreadable("From a newer version"), {}, {}, {}) }
}
