package io.buszi.kitchenlab.feature.recipes.recipe

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.WontScaleLabel
import io.buszi.kitchenlab.feature.recipes.format.approximateText
import io.buszi.kitchenlab.feature.recipes.format.plainText
import io.buszi.kitchenlab.feature.recipes.recipe.component.ScalingCard
import io.buszi.kitchenlab.feature.recipes.recipe.component.StepItem
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import io.buszi.kitchenlab.feature.recipes.resources.recipe_clear_ticks
import io.buszi.kitchenlab.feature.recipes.resources.recipe_edit
import io.buszi.kitchenlab.feature.recipes.resources.recipe_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.recipe_steps
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeContent(
    uiState: RecipeUiState,
    onEvent: (RecipeEvent) -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    IconButton(onEdit, Modifier.testTag("btn_edit_recipe"), enabled = uiState is RecipeUiState.Ready) {
                        Icon(painterResource(CoreRes.drawable.ic_edit), stringResource(Res.string.recipe_edit))
                    }
                },
            )
        },
    ) { insets ->
        if (uiState !is RecipeUiState.Ready) return@Scaffold
        Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("recipe_content"),
                contentPadding = PaddingValues(
                    start = Spacing.screenHorizontal,
                    end = Spacing.screenHorizontal,
                    bottom = insets.calculateBottomPadding() + 32.dp,
                ),
            ) {
                item(key = "title") {
                    Text(
                        text = uiState.recipe.title,
                        modifier = Modifier.padding(bottom = 16.dp).semantics { heading() }.testTag("recipe_heading"),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
                item(key = "scaling") { ScalingCard(uiState, onEvent) }
                ingredients(uiState, onEvent)
                steps(uiState.recipe.stepSections)
            }
        }
    }
}

private fun LazyListScope.ingredients(state: RecipeUiState.Ready, onEvent: (RecipeEvent) -> Unit) {
    if (state.recipe.ingredients.isEmpty()) return
    item { IngredientsTitle(hasTicks = state.tickedIds.isNotEmpty(), onClearTicks = { onEvent(RecipeEvent.ClearTicks) }) }
    var index = 0
    for (section in state.recipe.ingredientSections) {
        section.title?.let { title -> item { SectionTitle(title) } }
        val first = index
        itemsIndexed(section.ingredients, key = { _, ingredient -> ingredient.id }) { offset, ingredient ->
            IngredientItem(state, ingredient, onEvent, testTag = "recipe_ingredient_${first + offset}")
        }
        index += section.ingredients.size
    }
}

@Composable
private fun IngredientsTitle(hasTicks: Boolean, onClearTicks: () -> Unit) {
    // As high as the button, so that the list doesn't jump when it shows.
    Row(Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = Spacing.minTouchTarget), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.recipe_ingredients),
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        if (hasTicks) {
            TextButton(onClearTicks, Modifier.testTag("btn_clear_ticks")) { Text(stringResource(Res.string.recipe_clear_ticks)) }
        }
    }
}

@Composable
private fun IngredientItem(state: RecipeUiState.Ready, ingredient: RecipeIngredient, onEvent: (RecipeEvent) -> Unit, testTag: String) {
    val quantity = ingredient.quantity
    IngredientRow(
        name = ingredient.name,
        amount = when (quantity) {
            is Quantity.Amount -> approximateText(state.displayAmount(ingredient, quantity))
            is Quantity.TextOnly -> quantity.text
        },
        checked = ingredient.id in state.tickedIds,
        onCheckedChange = { onEvent(RecipeEvent.TickIngredient(ingredient.id, it)) },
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

private fun LazyListScope.steps(sections: List<StepSection>) {
    if (sections.all { it.steps.isEmpty() }) return
    item { PartTitle(stringResource(Res.string.recipe_steps)) }
    var number = 1
    for (section in sections) {
        section.title?.let { title -> item { SectionTitle(title) } }
        val first = number
        itemsIndexed(section.steps) { offset, step -> StepItem(first + offset, step, Modifier.padding(vertical = 10.dp)) }
        number += section.steps.size
    }
}

@Composable
private fun PartTitle(text: String) {
    Text(text, Modifier.padding(top = 20.dp, bottom = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@PreviewLightDark
@Composable
private fun RecipePreview() {
    val recipe = Recipe(
        title = "Barley with squash",
        servings = 8.0,
        ingredientSections = listOf(
            IngredientSection(
                ingredients = listOf(
                    RecipeIngredient("1", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM)),
                    RecipeIngredient("2", "Garlic", Quantity.Amount(4.0, 5.0, RecipeUnit.CLOVE), recognize("about 20 g, sliced")),
                ),
            ),
            IngredientSection("To serve", listOf(RecipeIngredient("3", "Thyme", Quantity.TextOnly("a few sprigs")))),
        ),
        stepSections = listOf(StepSection(steps = listOf(RecipeStep("Stock", recognize("Bring 1.3 l of stock to a boil."))))),
        mainIngredientId = "1",
    )
    val state = RecipeUiState.Ready(
        recipe = recipe.scaled(1.6),
        factor = 1.6,
        isScaled = true,
        mainAmount = DisplayAmount(800.0, null, DisplayUnit.GRAM),
        servings = DisplayAmount(13.0, null, DisplayUnit.NONE, isApproximate = true),
        tickedIds = setOf("2"),
    )
    PreviewSurface { RecipeContent(state, {}, {}, {}) }
}
