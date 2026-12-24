package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeStep
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.model.StepSection
import io.buszi.kitchenlab.core.recipe.text.AmountRecognizer.recognize
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.component.LazyListSegment
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.PartTitle
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.format.approximateText
import io.buszi.kitchenlab.feature.recipes.format.plainText
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_steps
import io.buszi.kitchenlab.feature.recipes.resources.recipe_ingredients
import io.buszi.kitchenlab.feature.recipes.resources.recipe_steps
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * @param tickedIds null if there is nothing to tick, as in a recipe that isn't planned.
 * @param titleAction shown next to the heading.
 */
internal fun LazyListScope.recipeIngredients(
    scaled: ScaledRecipe,
    tickedIds: Set<String>? = null,
    onTick: (ingredientId: String, isTicked: Boolean) -> Unit = { _, _ -> },
    titleAction: @Composable RowScope.() -> Unit = {},
) {
    if (scaled.recipe.ingredients.isEmpty()) return
    item {
        // Leaves space for a button on the title's baseline, so that the list doesn't jump when one shows.
        Row(Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget + 12.dp)) {
            PartTitle(stringResource(Res.string.recipe_ingredients), Modifier.weight(1f).alignByBaseline(), CoreRes.drawable.ic_basket)
            titleAction()
        }
    }
    var index = 0
    for (section in scaled.recipe.ingredientSections) {
        section.title?.let { title -> item { SectionTitle(title) } }
        val first = index
        if (section.ingredients.isNotEmpty()) {
            item { IngredientList(scaled, section.ingredients, first, tickedIds, onTick, Modifier.padding(top = 4.dp)) }
        }
        index += section.ingredients.size
    }
}

/**
 * All ingredients without the heading and nothing to tick, for a sheet. Each row is an item of its own, because the rows
 * of a [SegmentedList] slip out of place while a sheet scrolls.
 */
internal fun LazyListScope.sheetIngredients(scaled: ScaledRecipe) {
    var index = 0
    for (section in scaled.recipe.ingredientSections) {
        section.title?.let { title -> item { SectionTitle(title, Modifier.padding(bottom = 4.dp)) } }
        val first = index
        itemsIndexed(section.ingredients, key = { offset, _ -> "ingredient_${first + offset}" }) { offset, ingredient ->
            LazyListSegment(offset, section.ingredients.size) {
                IngredientItem(scaled, ingredient, isTicked = null, onTick = {}, testTag = "recipe_ingredient_${first + offset}")
            }
        }
        index += section.ingredients.size
    }
}

/** @param first number of the first one in the whole recipe, from 0 on. */
@Composable
private fun IngredientList(
    scaled: ScaledRecipe,
    ingredients: List<RecipeIngredient>,
    first: Int,
    tickedIds: Set<String>?,
    onTick: (ingredientId: String, isTicked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedList(modifier) {
        ingredients.forEachIndexed { offset, ingredient ->
            val isTicked = tickedIds?.let { ingredient.id in it }
            key(ingredient.id) {
                ListSegment(offset, ingredients.size, isDone = isTicked == true) {
                    IngredientItem(scaled, ingredient, isTicked, onTick = { onTick(ingredient.id, it) }, testTag = "recipe_ingredient_${first + offset}")
                }
            }
        }
    }
}

@Composable
private fun IngredientItem(
    scaled: ScaledRecipe,
    ingredient: RecipeIngredient,
    isTicked: Boolean?,
    onTick: (Boolean) -> Unit,
    testTag: String,
) {
    IngredientRow(
        name = ingredient.name,
        amount = quantityText(scaled, ingredient),
        checked = isTicked == true,
        onCheckedChange = onTick.takeIf { isTicked != null },
        modifier = Modifier.testTag(testTag),
        supportingText = plainText(ingredient.note).ifBlank { null },
        amountModifier = Modifier.testTag("${testTag}_amount"),
        label = if (ingredient.quantity is Quantity.TextOnly) {
            { WontScaleLabel(Modifier.padding(top = 4.dp)) }
        } else {
            null
        },
        contentPadding = PaddingValues(horizontal = Spacing.cardPadding, vertical = 8.dp),
    )
}

/** "500 g", "about 13" or "a few sprigs". */
@Composable
internal fun quantityText(scaled: ScaledRecipe, ingredient: RecipeIngredient): String = when (val quantity = ingredient.quantity) {
    is Quantity.Amount -> approximateText(scaled.displayAmount(ingredient, quantity))
    is Quantity.TextOnly -> quantity.text
}

internal fun LazyListScope.recipeSteps(sections: List<StepSection>) {
    if (sections.all { it.steps.isEmpty() }) return
    item { PartTitle(stringResource(Res.string.recipe_steps), icon = Res.drawable.ic_steps) }
    var number = 1
    for (section in sections) {
        section.title?.let { title -> item { SectionTitle(title) } }
        val first = number
        itemsIndexed(section.steps) { offset, step -> StepItem(first + offset, step, Modifier.padding(vertical = 4.dp)) }
        number += section.steps.size
    }
}

/** For previews. */
internal val sampleRecipe = Recipe(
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
    description = "A creamy one-pot dish of barley and roasted squash.",
)

/** For previews. */
internal val sampleLastResult = LastResultUi("1", Instant.parse("2026-12-19T18:00:00Z"), CookingResult(4, "More sage"))

@PreviewLightDark
@Composable
private fun RecipeListsPreview() {
    PreviewSurface {
        LazyColumn {
            recipeIngredients(sampleRecipe.inSize(ChosenSize(13.0)), tickedIds = setOf("2"))
            recipeSteps(sampleRecipe.stepSections)
        }
    }
}
