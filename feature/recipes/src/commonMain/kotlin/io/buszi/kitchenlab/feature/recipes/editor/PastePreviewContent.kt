package io.buszi.kitchenlab.feature.recipes.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.ImportedLine
import io.buszi.kitchenlab.core.recipe.imported.ImportedRecipe
import io.buszi.kitchenlab.core.recipe.imported.RecipeTextReader
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.ic_star
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.PartTitle
import io.buszi.kitchenlab.feature.recipes.component.RecipeHeader
import io.buszi.kitchenlab.feature.recipes.component.SectionTitle
import io.buszi.kitchenlab.feature.recipes.component.StepItem
import io.buszi.kitchenlab.feature.recipes.component.TagLabels
import io.buszi.kitchenlab.feature.recipes.component.WontScaleLabel
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.editor.component.NewTagsCard
import io.buszi.kitchenlab.feature.recipes.editor.component.PasteError
import io.buszi.kitchenlab.feature.recipes.editor.component.ProblemsCard
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags
import io.buszi.kitchenlab.feature.recipes.format.amountText
import io.buszi.kitchenlab.feature.recipes.format.plainText
import io.buszi.kitchenlab.feature.recipes.format.problemsMessage
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_paste
import io.buszi.kitchenlab.feature.recipes.resources.ic_servings
import io.buszi.kitchenlab.feature.recipes.resources.ic_steps
import io.buszi.kitchenlab.feature.recipes.resources.paste_button
import io.buszi.kitchenlab.feature.recipes.resources.preview_close
import io.buszi.kitchenlab.feature.recipes.resources.preview_continue
import io.buszi.kitchenlab.feature.recipes.resources.preview_description
import io.buszi.kitchenlab.feature.recipes.resources.preview_main
import io.buszi.kitchenlab.feature.recipes.resources.preview_none
import io.buszi.kitchenlab.feature.recipes.resources.preview_servings
import io.buszi.kitchenlab.feature.recipes.resources.preview_title
import io.buszi.kitchenlab.feature.recipes.resources.recipe_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.recipe_steps
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Shows what was understood of a pasted recipe, before it goes to the editor.
 *
 * @param hasPasteFailed whether there was no recipe in what was pasted after this one.
 * @param leftOutTags the unknown ones that the user doesn't want.
 * @param onCopyProblems takes the message for Gemini.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PastePreviewContent(
    recipe: ImportedRecipe,
    tags: PastedTags,
    leftOutTags: Set<String>,
    hasPasteFailed: Boolean,
    onNewTagChange: (name: String, isChosen: Boolean) -> Unit,
    onCopyProblems: (String) -> Unit,
    onPaste: () -> Unit,
    onContinue: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = problemsMessage(recipe.problems)
    // A corrected recipe is shown from the top.
    val listState = rememberSaveable(recipe, saver = LazyListState.Saver) { LazyListState() }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.preview_title), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClose, IconButtonDefaults.shapes(), Modifier.testTag("btn_close_preview")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.preview_close))
                    }
                },
            )
        },
        bottomBar = { ContinueBar(onContinue) },
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("preview_content"),
                state = listState,
                contentPadding = PaddingValues(start = Spacing.screenHorizontal, top = 8.dp, end = Spacing.screenHorizontal, bottom = 24.dp),
            ) {
                if (recipe.problems.isNotEmpty()) {
                    item(key = "problems") { ProblemsCard(recipe.problems, onCopy = { onCopyProblems(message) }, Modifier.padding(bottom = 12.dp)) }
                }
                item(key = "paste") { PasteAgain(hasPasteFailed, onPaste) }
                item(key = "basics") { Basics(recipe, tags.known) }
                if (tags.unknown.isNotEmpty()) {
                    item(key = "new_tags") { NewTagsCard(tags.unknown, leftOutTags, onNewTagChange, Modifier.padding(top = 16.dp)) }
                }
                ingredients(recipe.ingredients)
                steps(recipe.steps)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContinueBar(onContinue: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(Modifier.fillMaxWidth().navigationBarsPadding(), contentAlignment = Alignment.Center) {
            Button(
                onClick = onContinue,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("btn_continue_in_editor"),
            ) {
                ButtonIcon(CoreRes.drawable.ic_edit)
                Text(stringResource(Res.string.preview_continue))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PasteAgain(hasFailed: Boolean, onPaste: () -> Unit) {
    Column {
        FilledTonalButton(onPaste, ButtonDefaults.shapes(), Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_paste_recipe")) {
            ButtonIcon(Res.drawable.ic_paste)
            Text(stringResource(Res.string.paste_button))
        }
        Unfold(hasFailed) { PasteError(Modifier.padding(top = 8.dp)) }
    }
}

@Composable
private fun Basics(recipe: ImportedRecipe, tags: List<RecipeTag>) {
    RecipeHeader(recipe.title.ifBlank { stringResource(Res.string.preview_none) }, tags.look(), Modifier.padding(top = 12.dp), titleTag = "preview_title") {
        if (recipe.description.isNotBlank()) {
            Text(recipe.description, Modifier.testTag("preview_description"), style = MaterialTheme.typography.bodyLarge)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicRow(Res.drawable.ic_servings, stringResource(Res.string.preview_servings), recipe.servings, "preview_servings")
            BasicRow(CoreRes.drawable.ic_star, stringResource(Res.string.preview_main), recipe.mainIngredient?.name.orEmpty(), "preview_main")
        }
        if (tags.isNotEmpty()) TagLabels(tags, "preview_tag")
    }
}

@Composable
private fun BasicRow(icon: DrawableResource, label: String, value: String, testTag: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value.ifBlank { stringResource(Res.string.preview_none) },
            modifier = Modifier.weight(1f).testTag(testTag),
            style = MaterialTheme.typography.titleMedium.tabular(),
            textAlign = TextAlign.End,
        )
    }
}

private fun LazyListScope.ingredients(lines: List<ImportedLine>) {
    if (lines.isEmpty()) return
    item { PartTitle(stringResource(Res.string.recipe_ingredients), icon = CoreRes.drawable.ic_basket) }
    var first = 0
    for (section in lines.sections()) {
        section.title?.let { title -> item { SectionTitle(title) } }
        val ingredients = section.lines.filterIsInstance<ImportedLine.Ingredient>()
        if (ingredients.isEmpty()) continue
        val start = first
        item {
            SegmentedList(Modifier.padding(top = 4.dp)) {
                ingredients.forEachIndexed { index, ingredient ->
                    key(index) { ListSegment(index, ingredients.size) { IngredientItem(ingredient, "preview_ingredient_${start + index}") } }
                }
            }
        }
        first += ingredients.size
    }
}

@Composable
private fun IngredientItem(ingredient: ImportedLine.Ingredient, testTag: String) {
    val quantity = ingredient.quantity
    IngredientRow(
        name = ingredient.name,
        amount = when (quantity) {
            is Quantity.Amount -> amountText(quantity.exact())
            is Quantity.TextOnly -> quantity.text
        },
        checked = false,
        onCheckedChange = null,
        modifier = Modifier.testTag(testTag),
        supportingText = plainText(ingredient.note).ifBlank { null },
        amountModifier = Modifier.testTag("${testTag}_amount"),
        label = if (quantity is Quantity.TextOnly) {
            { WontScaleLabel(Modifier.padding(top = 4.dp)) }
        } else {
            null
        },
        contentPadding = PaddingValues(horizontal = Spacing.cardPadding, vertical = 8.dp),
    )
}

private fun LazyListScope.steps(lines: List<ImportedLine>) {
    if (lines.isEmpty()) return
    item { PartTitle(stringResource(Res.string.recipe_steps), icon = Res.drawable.ic_steps) }
    var count = 0
    for (section in lines.sections()) {
        section.title?.let { title -> item { SectionTitle(title) } }
        for (step in section.lines.filterIsInstance<ImportedLine.Step>()) {
            val number = ++count
            item { StepItem(number, RecipeStep(step.title, step.text), Modifier.padding(vertical = 4.dp)) }
        }
    }
}

/** @property title null before the first heading. */
private class ImportedSection(val title: String?, val lines: List<ImportedLine>)

private fun List<ImportedLine>.sections(): List<ImportedSection> {
    val headings = indices.filter { this[it] is ImportedLine.Heading }
    val starts = listOf(-1) + headings
    return starts.mapIndexed { index, start ->
        ImportedSection((getOrNull(start) as? ImportedLine.Heading)?.title, subList(start + 1, starts.getOrElse(index + 1) { size }))
    }
}

private const val SAMPLE = """# Barley with squash
servings: 8
description: A creamy one-pot dish of barley and roasted squash.
## Ingredients
- Pearl barley | 500 g | rinsed | main
- Thyme | a few sprigs
## Steps
1. Stock | Bring {1.3 l} of stock to a boil in a 3 l pot."""

@PreviewLightDark
@Composable
private fun PastePreviewPreview() {
    val tags = PastedTags(sampleTags, listOf("Autumn"))
    PreviewSurface { PastePreviewContent(RecipeTextReader.read(SAMPLE)!!, tags, setOf("Autumn"), hasPasteFailed = false, { _, _ -> }, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun PastePreviewWithProblemsPreview() {
    val recipe = RecipeTextReader.read(SAMPLE.replace("servings: 8\n", "").replace("a few sprigs", "2 bunches"))!!
    PreviewSurface { PastePreviewContent(recipe, PastedTags(), emptySet(), hasPasteFailed = true, { _, _ -> }, {}, {}, {}, {}) }
}
