package io.buszi.kitchenlab.feature.recipes.planned

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.ui.archive.ArchivePhotos
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.EditResultSheet
import io.buszi.kitchenlab.core.ui.component.Fact
import io.buszi.kitchenlab.core.ui.component.FinishSheet
import io.buszi.kitchenlab.core.ui.component.LastResultCard
import io.buszi.kitchenlab.core.ui.component.ResultCard
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_finish
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.PlannedProgress
import io.buszi.kitchenlab.feature.recipes.component.RecipeHeader
import io.buszi.kitchenlab.feature.recipes.component.ShareIngredientsButton
import io.buszi.kitchenlab.feature.recipes.component.recipeIngredients
import io.buszi.kitchenlab.feature.recipes.component.recipeSteps
import io.buszi.kitchenlab.feature.recipes.component.sampleLastResult
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.format.sizeText
import io.buszi.kitchenlab.feature.recipes.look.RecipeTone
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.planned.component.DeletePlannedDialog
import io.buszi.kitchenlab.feature.recipes.planned.model.PlannedRecipeUiState
import io.buszi.kitchenlab.feature.recipes.planning.PlanningEvent
import io.buszi.kitchenlab.feature.recipes.planning.component.PlanSheet
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.archived_delete
import io.buszi.kitchenlab.feature.recipes.resources.cook_again
import io.buszi.kitchenlab.feature.recipes.resources.cooking_continue
import io.buszi.kitchenlab.feature.recipes.resources.cooking_start
import io.buszi.kitchenlab.feature.recipes.resources.ic_servings
import io.buszi.kitchenlab.feature.recipes.resources.ic_skillet
import io.buszi.kitchenlab.feature.recipes.resources.photo_of_recipe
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlannedRecipeContent(
    uiState: PlannedRecipeUiState,
    onEvent: (PlannedRecipeEvent) -> Unit,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onOpenRecipe: (recipeId: String) -> Unit,
    onCook: () -> Unit,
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
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
                actions = {
                    if (!isArchived) {
                        TextButton({ isFinishing = true }, ButtonDefaults.shapes(), Modifier.testTag("btn_finish_planned"), enabled = isReady) {
                            ButtonIcon(CoreRes.drawable.ic_finish)
                            Text(stringResource(CoreRes.string.finish))
                        }
                    }
                    IconButton(
                        onClick = { isDeleting = true },
                        shapes = IconButtonDefaults.shapes(),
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
                    onCook = onCook,
                    bottomPadding = insets.calculateBottomPadding() + 32.dp,
                )
                is PlannedRecipeUiState.Unreadable -> Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = insets.calculateBottomPadding() + 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    uiState.archived?.let { archived ->
                        ArchivePhotos(archived.photos, stringResource(Res.string.photo_of_recipe), onChange = { onEvent(PlannedRecipeEvent.ChangePhoto(it)) })
                    }
                    RecipeHeader(uiState.title, uiState.look) {
                        uiState.archived?.let { CookedOn(it) }
                        Text(stringResource(Res.string.recipe_unreadable), style = MaterialTheme.typography.bodyLarge)
                    }
                    uiState.archived?.let { ResultCard(it.result, onEdit = { isEditingResult = true }) }
                }
                PlannedRecipeUiState.Loading, PlannedRecipeUiState.Closed -> Unit
            }
        }
    }
    val ready = uiState as? PlannedRecipeUiState.Ready
    PlanSheet(
        plan = ready?.newPlan,
        onEvent = { onEvent(PlannedRecipeEvent.CookAgain(it)) },
        isAgain = true,
        onOpenRecipe = ready?.changedRecipeId?.let { recipeId ->
            {
                onEvent(PlannedRecipeEvent.CookAgain(PlanningEvent.DismissPlan))
                onOpenRecipe(recipeId)
            }
        },
    )
    FinishSheet(
        isOpen = isFinishing,
        title = stringResource(Res.string.planned_finish_title),
        message = stringResource(Res.string.planned_finish_message),
        onFinish = { result, photoIds ->
            isFinishing = false
            onEvent(PlannedRecipeEvent.Finish(result, photoIds))
        },
        onDismiss = { isFinishing = false },
    )
    uiState.archived?.let { archived ->
        EditResultSheet(
            isOpen = isEditingResult,
            archived = archived,
            onSave = { result, photoIds ->
                isEditingResult = false
                onEvent(PlannedRecipeEvent.SaveResult(result, photoIds))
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlannedRecipeList(
    state: PlannedRecipeUiState.Ready,
    onEvent: (PlannedRecipeEvent) -> Unit,
    onEditResult: () -> Unit,
    onOpenArchived: (plannedRecipeId: String) -> Unit,
    onCook: () -> Unit,
    bottomPadding: Dp,
) {
    val archived = state.archived
    LazyColumn(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("recipe_content"),
        contentPadding = PaddingValues(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = bottomPadding),
    ) {
        if (archived != null && archived.photos.all.isNotEmpty()) {
            item(key = "photos") {
                ArchivePhotos(
                    photos = archived.photos,
                    pictureText = stringResource(Res.string.photo_of_recipe),
                    onChange = { onEvent(PlannedRecipeEvent.ChangePhoto(it)) },
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
        }
        item(key = "header") {
            RecipeHeader(state.scaled.recipe.title, state.look, Modifier.padding(bottom = 12.dp), photoPath = state.photoPath) {
                if (archived != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CookedOn(archived)
                        Fact(sizeText(state.scaled), Res.drawable.ic_servings, testTag = "archived_size")
                    }
                    CookButton(
                        text = stringResource(Res.string.cook_again),
                        tone = state.look.tone,
                        onClick = { onEvent(PlannedRecipeEvent.CookAgain(PlanningEvent.StartPlanning)) },
                        testTag = "btn_cook_again",
                    )
                } else {
                    DateAndProgress(state)
                    if (state.scaled.recipe.stepSections.any { it.steps.isNotEmpty() }) {
                        val step = state.cookingStep
                        CookButton(
                            text = if (step == 0) stringResource(Res.string.cooking_start) else stringResource(Res.string.cooking_continue, step + 1),
                            tone = state.look.tone,
                            onClick = onCook,
                            testTag = "btn_cook",
                        )
                    }
                }
            }
        }
        if (archived != null) item(key = "result") { ResultCard(archived.result, onEditResult) }
        state.lastResult?.let { last ->
            item(key = "last_result") { LastResultCard(last, onClick = { onOpenArchived(last.id) }, Modifier.padding(bottom = 12.dp)) }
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
                    TextButton({ onEvent(PlannedRecipeEvent.ClearTicks) }, ButtonDefaults.shapes(), Modifier.alignByBaseline().testTag("btn_clear_ticks")) {
                        Text(stringResource(Res.string.recipe_clear_ticks))
                    }
                }
                if (archived == null) ShareIngredientsButton(state.scaled, Modifier.align(Alignment.Bottom), state.tickedIds)
            },
        )
        recipeSteps(state.scaled.recipe.stepSections)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CookButton(text: String, tone: RecipeTone, onClick: () -> Unit, testTag: String) {
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(testTag),
        colors = ButtonDefaults.buttonColors(containerColor = tone.colors.accent, contentColor = tone.colors.onAccent),
    ) {
        ButtonIcon(Res.drawable.ic_skillet)
        Text(text)
    }
}

@Composable
private fun CookedOn(archived: ArchivedUi) {
    Fact(rememberDateFormat().dayAndYear(archived.cookedAt), CoreRes.drawable.ic_event, testTag = "recipe_cooked_on")
}

@Composable
private fun DateAndProgress(state: PlannedRecipeUiState.Ready) {
    val dates = rememberDateFormat()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Fact(
            text = stringResource(Res.string.planned_for, dates.day(state.plannedFor), dates.time(state.plannedFor)),
            icon = CoreRes.drawable.ic_event,
            testTag = "planned_time",
        )
        PlannedProgress(state.tickedIds.size, state.scaled.recipe.ingredients.size, state.look.tone)
    }
}

@PreviewLightDark
@Composable
private fun PlannedRecipePreview() {
    val scaled = sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))
    PreviewSurface { PlannedRecipeContent(PlannedRecipeUiState.Ready(scaled, Instant.parse("2026-12-26T18:00:00Z"), setOf("2"), lastResult = sampleLastResult), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun ArchivedRecipePreview() {
    val scaled = sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))
    val cookedAt = Instant.parse("2026-12-26T18:00:00Z")
    PreviewSurface { PlannedRecipeContent(PlannedRecipeUiState.Ready(scaled, cookedAt, setOf("2"), ArchivedUi(cookedAt, CookingResult(4, "More sage"))), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun UnreadablePlannedRecipePreview() {
    PreviewSurface { PlannedRecipeContent(PlannedRecipeUiState.Unreadable("From a newer version"), {}, {}, {}, {}, {}) }
}
