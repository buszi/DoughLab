package io.buszi.kitchenlab.feature.recipes.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.PartTitle
import io.buszi.kitchenlab.feature.recipes.editor.component.DraftTextField
import io.buszi.kitchenlab.feature.recipes.editor.component.EntryCard
import io.buszi.kitchenlab.feature.recipes.editor.component.HeadingFields
import io.buszi.kitchenlab.feature.recipes.editor.component.IngredientFields
import io.buszi.kitchenlab.feature.recipes.editor.component.PasteCard
import io.buszi.kitchenlab.feature.recipes.editor.component.ReorderState
import io.buszi.kitchenlab.feature.recipes.editor.component.StepFields
import io.buszi.kitchenlab.feature.recipes.editor.component.TagsCard
import io.buszi.kitchenlab.feature.recipes.editor.component.UnclearCard
import io.buszi.kitchenlab.feature.recipes.editor.component.dragHandle
import io.buszi.kitchenlab.feature.recipes.editor.component.rememberReorderState
import io.buszi.kitchenlab.feature.recipes.editor.component.reorderable
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftEntry
import io.buszi.kitchenlab.feature.recipes.editor.model.DraftProblems
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeEditorUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_add_ingredient
import io.buszi.kitchenlab.feature.recipes.resources.editor_add_section
import io.buszi.kitchenlab.feature.recipes.resources.editor_add_step
import io.buszi.kitchenlab.feature.recipes.resources.editor_close
import io.buszi.kitchenlab.feature.recipes.resources.editor_description
import io.buszi.kitchenlab.feature.recipes.resources.editor_description_hint
import io.buszi.kitchenlab.feature.recipes.resources.editor_edit
import io.buszi.kitchenlab.feature.recipes.resources.editor_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.editor_new
import io.buszi.kitchenlab.feature.recipes.resources.editor_save
import io.buszi.kitchenlab.feature.recipes.resources.editor_servings
import io.buszi.kitchenlab.feature.recipes.resources.editor_servings_wrong
import io.buszi.kitchenlab.feature.recipes.resources.editor_steps
import io.buszi.kitchenlab.feature.recipes.resources.editor_title
import io.buszi.kitchenlab.feature.recipes.resources.editor_title_missing
import io.buszi.kitchenlab.feature.recipes.resources.ic_meal
import io.buszi.kitchenlab.feature.recipes.resources.ic_servings
import io.buszi.kitchenlab.feature.recipes.resources.ic_steps
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun RecipeEditorContent(
    uiState: RecipeEditorUiState,
    onEvent: (RecipeEditorEvent) -> Unit,
    onClose: () -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    snackbars: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (uiState.isNew) Res.string.editor_new else Res.string.editor_edit), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClose, IconButtonDefaults.shapes(), Modifier.testTag("btn_close_editor")) {
                        Icon(painterResource(CoreRes.drawable.ic_close), stringResource(Res.string.editor_close))
                    }
                },
                actions = {
                    Button(
                        onClick = { onEvent(RecipeEditorEvent.Save) },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.padding(end = 12.dp).testTag("btn_save_recipe"),
                        enabled = uiState.draft.isLoaded,
                    ) {
                        Text(stringResource(Res.string.editor_save))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbars, Modifier.imePadding()) },
    ) { insets ->
        if (!uiState.draft.isLoaded) return@Scaffold
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets).imePadding(), contentAlignment = Alignment.TopCenter) {
            EditorList(uiState, onEvent, onPaste, listState)
        }
    }
}

@Composable
private fun EditorList(
    uiState: RecipeEditorUiState,
    onEditorEvent: (RecipeEditorEvent) -> Unit,
    onPaste: () -> Unit,
    listState: LazyListState,
) {
    val draft = uiState.draft
    val reorderState = rememberReorderState(listState) { id, targetId -> onEditorEvent(RecipeEditorEvent.MoveEntryTo(id, targetId)) }
    val onEvent = { event: RecipeEditorEvent ->
        when (event) {
            is RecipeEditorEvent.MoveEntry, is RecipeEditorEvent.RemoveEntry -> reorderState.slidesItems = true
            is RecipeEditorEvent.OpenEntry, RecipeEditorEvent.AddIngredient, RecipeEditorEvent.AddIngredientHeading,
            RecipeEditorEvent.AddStep, RecipeEditorEvent.AddStepHeading,
            -> reorderState.slidesItems = false
            else -> Unit
        }
        onEditorEvent(event)
    }
    LazyColumn(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("editor_list"),
        state = listState,
        contentPadding = PaddingValues(start = Spacing.screenHorizontal, top = 8.dp, end = Spacing.screenHorizontal, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // [itemIndexOf] depends on the order of these.
        item(key = "basics") { BasicFields(draft, uiState.problems, onEvent, onPaste) }
        item(key = "tags") { TagsCard(draft, uiState.ownTags, onEvent) }
        item(key = "ingredients_title") { PartTitle(stringResource(Res.string.editor_ingredients), icon = CoreRes.drawable.ic_basket) }
        entries(draft.ingredients, "ingredient", uiState, reorderState, onEvent)
        item(key = "ingredients_add") {
            AddButtons(
                label = stringResource(Res.string.editor_add_ingredient),
                testTag = "ingredient",
                onAdd = { onEvent(RecipeEditorEvent.AddIngredient) },
                onAddSection = { onEvent(RecipeEditorEvent.AddIngredientHeading) },
            )
        }
        item(key = "steps_title") { PartTitle(stringResource(Res.string.editor_steps), icon = Res.drawable.ic_steps) }
        entries(draft.steps, "step", uiState, reorderState, onEvent)
        item(key = "steps_add") {
            AddButtons(
                label = stringResource(Res.string.editor_add_step),
                testTag = "step",
                onAdd = { onEvent(RecipeEditorEvent.AddStep) },
                onAddSection = { onEvent(RecipeEditorEvent.AddStepHeading) },
            )
        }
    }
}

/** The place in the list of an entry, or of the title and servings if [entryId] is null. */
internal fun RecipeDraft.itemIndexOf(entryId: String?): Int {
    val ingredient = ingredients.indexOfFirst { it.id == entryId }
    val step = steps.indexOfFirst { it.id == entryId }
    return when {
        ingredient >= 0 -> 3 + ingredient
        step >= 0 -> 3 + ingredients.size + 2 + step
        else -> 0
    }
}

@Composable
private fun BasicFields(draft: RecipeDraft, problems: DraftProblems, onEvent: (RecipeEditorEvent) -> Unit, onPaste: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (draft.isWaitingForPaste) PasteCard(draft.hasPasteFailed, onPaste)
        if (draft.unclearIds.isNotEmpty()) UnclearCard(draft.unclearIds.size, onShow = { onEvent(RecipeEditorEvent.ShowUnclear) })
        // A field keeps its own text, so pasting and undoing it need new fields.
        key(draft.isWaitingForPaste) {
            Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DraftTextField(
                        text = draft.title,
                        onTextChange = { onEvent(RecipeEditorEvent.ChangeTitle(it)) },
                        label = stringResource(Res.string.editor_title),
                        testTag = "input_recipe_title",
                        modifier = Modifier.fillMaxWidth(),
                        error = stringResource(Res.string.editor_title_missing).takeIf { problems.hasNoTitle },
                        icon = Res.drawable.ic_meal,
                    )
                    DraftTextField(
                        text = draft.servings,
                        onTextChange = { onEvent(RecipeEditorEvent.ChangeServings(it)) },
                        label = stringResource(Res.string.editor_servings),
                        testTag = "input_servings",
                        modifier = Modifier.fillMaxWidth(),
                        error = stringResource(Res.string.editor_servings_wrong).takeIf { problems.hasWrongServings },
                        keyboardType = KeyboardType.Number,
                        icon = Res.drawable.ic_servings,
                    )
                    DraftTextField(
                        text = draft.description,
                        onTextChange = { onEvent(RecipeEditorEvent.ChangeDescription(it)) },
                        label = stringResource(Res.string.editor_description),
                        testTag = "input_description",
                        modifier = Modifier.fillMaxWidth(),
                        hint = stringResource(Res.string.editor_description_hint),
                        isSingleLine = false,
                        icon = CoreRes.drawable.ic_edit,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddButtons(label: String, testTag: String, onAdd: () -> Unit, onAddSection: () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(onAdd, ButtonDefaults.shapes(), Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_add_$testTag")) {
            ButtonIcon(CoreRes.drawable.ic_add)
            Text(label)
        }
        TextButton(onAddSection, ButtonDefaults.shapes(), Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_add_${testTag}_section")) {
            Text(stringResource(Res.string.editor_add_section))
        }
    }
}

/** @param type content type and test tag, which also keeps ingredients from being dragged among steps. */
private fun LazyListScope.entries(
    entries: List<DraftEntry>,
    type: String,
    uiState: RecipeEditorUiState,
    reorderState: ReorderState,
    onEvent: (RecipeEditorEvent) -> Unit,
) {
    itemsIndexed(entries, key = { _, entry -> entry.id }, contentType = { _, _ -> type }) { index, entry ->
        val isOpen = entry.id == uiState.draft.openEntryId
        val problems = uiState.problems.entries[entry.id].orEmpty()
        EntryCard(
            entry = entry,
            isOpen = isOpen,
            isMain = entry.id == uiState.draft.validMainIngredientId,
            hasProblems = problems.isNotEmpty(),
            isUnclear = entry.id in uiState.draft.unclearIds,
            onToggle = { onEvent(RecipeEditorEvent.OpenEntry(entry.id.takeIf { !isOpen })) },
            onMove = { onEvent(RecipeEditorEvent.MoveEntry(entry.id, isDown = it)) },
            onRemove = { onEvent(RecipeEditorEvent.RemoveEntry(entry.id)) },
            testTag = "${type}_$index",
            isDragging = reorderState.heldId != null,
            stepNumber = (entry as? DraftEntry.Step)?.let { entries.take(index + 1).count { it is DraftEntry.Step } },
            modifier = reorderable(reorderState, entry.id),
            dragModifier = Modifier.dragHandle(
                state = reorderState,
                id = entry.id,
                onStart = {
                    onEvent(RecipeEditorEvent.OpenEntry(null))
                    reorderState.slidesItems = true
                },
            ),
        ) {
            val onChange = { changed: DraftEntry -> onEvent(RecipeEditorEvent.ChangeEntry(changed)) }
            when (entry) {
                is DraftEntry.Heading -> HeadingFields(entry, onChange)
                is DraftEntry.Step -> StepFields(entry, problems, onChange)
                is DraftEntry.Ingredient -> IngredientFields(
                    ingredient = entry,
                    isMain = entry.id == uiState.draft.mainIngredientId,
                    problems = problems,
                    onChange = onChange,
                    onMainChange = { onEvent(RecipeEditorEvent.SetMain(entry.id, it)) },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun RecipeEditorPreview() {
    val draft = RecipeDraft(
        isLoaded = true,
        title = "Barley with squash",
        servings = "8",
        ingredients = listOf(
            DraftEntry.Ingredient("1", "Pearl barley", from = "500"),
            DraftEntry.Ingredient("2", "Thyme", isTextOnly = true, words = "a few sprigs"),
        ),
        steps = listOf(DraftEntry.Step("3", "Stock", recognize("Bring 1.3 l of stock to a boil."))),
        mainIngredientId = "1",
        description = "A creamy one-pot dish of barley and roasted squash.",
        tagIds = setOf("dinner", "rice_and_groats"),
    )
    PreviewSurface { RecipeEditorContent(RecipeEditorUiState(isNew = false, draft), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun NewRecipePreview() {
    PreviewSurface { RecipeEditorContent(RecipeEditorUiState(isNew = true, RecipeDraft(isLoaded = true), DraftProblems(hasNoTitle = true)), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun WaitingForPastePreview() {
    PreviewSurface { RecipeEditorContent(RecipeEditorUiState(isNew = true, RecipeDraft(isLoaded = true, isWaitingForPaste = true)), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun PastedRecipePreview() {
    val draft = RecipeDraft(
        isLoaded = true,
        title = "Barley with squash",
        servings = "8",
        ingredients = listOf(DraftEntry.Ingredient("1", "Pearl barley", from = "500"), DraftEntry.Ingredient("2", "Oil", isTextOnly = true, words = "2 glugs")),
        unclearIds = setOf("2"),
    )
    PreviewSurface { RecipeEditorContent(RecipeEditorUiState(isNew = true, draft), {}, {}, {}) }
}
