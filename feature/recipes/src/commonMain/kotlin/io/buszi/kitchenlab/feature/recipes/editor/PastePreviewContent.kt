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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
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
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.component.PartTitle
import io.buszi.kitchenlab.feature.recipes.component.SectionTitle
import io.buszi.kitchenlab.feature.recipes.component.StepItem
import io.buszi.kitchenlab.feature.recipes.component.TagLabels
import io.buszi.kitchenlab.feature.recipes.component.WontScaleLabel
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.editor.component.NewTagsCard
import io.buszi.kitchenlab.feature.recipes.editor.component.ProblemsCard
import io.buszi.kitchenlab.feature.recipes.editor.model.PastedTags
import io.buszi.kitchenlab.feature.recipes.format.amountText
import io.buszi.kitchenlab.feature.recipes.format.annotatedText
import io.buszi.kitchenlab.feature.recipes.format.plainText
import io.buszi.kitchenlab.feature.recipes.format.problemsMessage
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_paste
import io.buszi.kitchenlab.feature.recipes.resources.paste_button
import io.buszi.kitchenlab.feature.recipes.resources.paste_no_recipe
import io.buszi.kitchenlab.feature.recipes.resources.preview_close
import io.buszi.kitchenlab.feature.recipes.resources.preview_continue
import io.buszi.kitchenlab.feature.recipes.resources.preview_description
import io.buszi.kitchenlab.feature.recipes.resources.preview_main
import io.buszi.kitchenlab.feature.recipes.resources.preview_none
import io.buszi.kitchenlab.feature.recipes.resources.preview_servings
import io.buszi.kitchenlab.feature.recipes.resources.preview_title
import io.buszi.kitchenlab.feature.recipes.resources.preview_title_label
import io.buszi.kitchenlab.feature.recipes.resources.recipe_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.recipe_steps
import io.buszi.kitchenlab.feature.recipes.resources.recipe_tags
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
@OptIn(ExperimentalMaterial3Api::class)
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
                    IconButton(onClose, Modifier.testTag("btn_close_preview")) {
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

@Composable
private fun ContinueBar(onContinue: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(Modifier.fillMaxWidth().navigationBarsPadding(), contentAlignment = Alignment.Center) {
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .heightIn(min = Spacing.minTouchTarget)
                    .testTag("btn_continue_in_editor"),
            ) { Text(stringResource(Res.string.preview_continue)) }
        }
    }
}

@Composable
private fun PasteAgain(hasFailed: Boolean, onPaste: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onPaste, Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_paste_recipe")) {
            Icon(painterResource(Res.drawable.ic_paste), contentDescription = null)
            Text(stringResource(Res.string.paste_button), Modifier.padding(start = 8.dp))
        }
        if (hasFailed) {
            Text(
                text = stringResource(Res.string.paste_no_recipe),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("error_paste"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun Basics(recipe: ImportedRecipe, tags: List<RecipeTag>) {
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicRow(stringResource(Res.string.preview_title_label), recipe.title, "preview_title")
        BasicRow(stringResource(Res.string.preview_servings), recipe.servings, "preview_servings")
        BasicRow(stringResource(Res.string.preview_main), recipe.mainIngredient?.name.orEmpty(), "preview_main")
        if (recipe.description.isNotBlank()) {
            BasicLabel(stringResource(Res.string.preview_description))
            Text(recipe.description, Modifier.testTag("preview_description"), style = MaterialTheme.typography.bodyLarge)
        }
        if (tags.isNotEmpty()) {
            BasicLabel(stringResource(Res.string.recipe_tags))
            TagLabels(tags, "preview_tag")
        }
    }
}

@Composable
private fun BasicLabel(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun BasicRow(label: String, value: String, testTag: String) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        BasicLabel(label)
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
    item { PartTitle(stringResource(Res.string.recipe_ingredients)) }
    var index = 0
    for (line in lines) {
        when (line) {
            is ImportedLine.Heading -> item { SectionTitle(line.title) }
            is ImportedLine.Ingredient -> {
                val testTag = "preview_ingredient_${index++}"
                item { IngredientItem(line, testTag) }
            }
            is ImportedLine.Step -> Unit
        }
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
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

private fun LazyListScope.steps(lines: List<ImportedLine>) {
    if (lines.isEmpty()) return
    item { PartTitle(stringResource(Res.string.recipe_steps)) }
    var count = 0
    for (line in lines) {
        when (line) {
            is ImportedLine.Heading -> item { SectionTitle(line.title) }
            is ImportedLine.Step -> {
                val number = ++count
                item {
                    StepItem(
                        number = number,
                        step = RecipeStep(line.title, line.text),
                        modifier = Modifier.padding(vertical = 10.dp),
                        text = annotatedText(line.text, isBold = { it.scales }),
                    )
                }
            }
            is ImportedLine.Ingredient -> Unit
        }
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
