package io.buszi.kitchenlab.feature.recipes.recipe.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import io.buszi.kitchenlab.core.recipe.model.IngredientSection
import io.buszi.kitchenlab.core.recipe.model.Quantity
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.recipe.scaling.exact
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.format.approximateText
import io.buszi.kitchenlab.feature.recipes.recipe.RecipeEvent
import io.buszi.kitchenlab.feature.recipes.recipe.model.RecipeUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_factor
import io.buszi.kitchenlab.feature.recipes.resources.recipe_original
import io.buszi.kitchenlab.feature.recipes.resources.recipe_original_size
import io.buszi.kitchenlab.feature.recipes.resources.recipe_servings
import org.jetbrains.compose.resources.stringResource

/** Sets how much to make, by the main ingredient if there is one, or by servings. The two move together. */
@Composable
internal fun ScalingCard(state: RecipeUiState.Ready, onEvent: (RecipeEvent) -> Unit, modifier: Modifier = Modifier) {
    var typing by rememberSaveable { mutableStateOf<SizeKind?>(null) }
    val main = state.mainIngredient
    val servingsLabel = stringResource(Res.string.recipe_servings)

    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (main != null && state.mainAmount != null) {
                TactileStepperCard(
                    label = main.name,
                    value = approximateText(state.mainAmount),
                    onDecrease = { onEvent(RecipeEvent.StepMainAmount(isUp = false)) },
                    onIncrease = { onEvent(RecipeEvent.StepMainAmount(isUp = true)) },
                    testTag = "size_main",
                    modifier = Modifier.weight(1f),
                    onValueClick = { typing = SizeKind.MAIN_AMOUNT },
                )
            }
            TactileStepperCard(
                label = servingsLabel,
                value = approximateText(state.servings),
                onDecrease = { onEvent(RecipeEvent.StepServings(isUp = false)) },
                onIncrease = { onEvent(RecipeEvent.StepServings(isUp = true)) },
                testTag = "size_servings",
                modifier = Modifier.weight(1f),
                decreaseEnabled = state.recipe.servings > 1,
                onValueClick = { typing = SizeKind.SERVINGS },
            )
        }
        // Always there, so that the recipe below doesn't jump.
        Row(Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (state.isScaled) {
                    stringResource(Res.string.recipe_factor, rememberNumberFormat().format(state.factor, decimals = 2))
                } else {
                    stringResource(Res.string.recipe_original_size)
                },
                modifier = Modifier.weight(1f).testTag("recipe_factor"),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = if (state.isScaled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (state.isScaled) {
                TextButton({ onEvent(RecipeEvent.ShowOriginal) }, Modifier.testTag("btn_original_size")) {
                    Text(stringResource(Res.string.recipe_original))
                }
            }
        }
    }

    val amount = state.recipe.mainAmount
    when (typing) {
        // In grams or milliliters even if the card shows kilograms, so that typing 800 can't mean 800 kg.
        SizeKind.MAIN_AMOUNT -> if (main != null && amount != null) {
            SizeDialog(
                title = main.name,
                initial = amount.from,
                unit = amount.unit.baseUnit(),
                onSet = {
                    onEvent(RecipeEvent.SetMainAmount(it))
                    typing = null
                },
                onDismiss = { typing = null },
            )
        }
        SizeKind.SERVINGS -> SizeDialog(
            title = servingsLabel,
            initial = state.servings.from,
            unit = null,
            onSet = {
                onEvent(RecipeEvent.SetServings(it))
                typing = null
            },
            onDismiss = { typing = null },
        )
        null -> Unit
    }
}

private enum class SizeKind { MAIN_AMOUNT, SERVINGS }

private fun RecipeUnit.baseUnit(): DisplayUnit = Quantity.Amount(1.0, unit = this).exact().unit

@PreviewLightDark
@Composable
private fun ScalingCardPreview() {
    val barley = RecipeIngredient("1", "Pearl barley", Quantity.Amount(500.0, unit = RecipeUnit.GRAM))
    val recipe = Recipe("Barley", 8.0, listOf(IngredientSection(ingredients = listOf(barley))), mainIngredientId = "1")
    val scaled = RecipeUiState.Ready(recipe.scaled(1.6), 1.6, true, DisplayAmount(800.0, null, DisplayUnit.GRAM), DisplayAmount(13.0, null, DisplayUnit.NONE, true))
    val withoutMain = RecipeUiState.Ready(recipe.copy(mainIngredientId = null), 1.0, false, null, DisplayAmount(8.0, null, DisplayUnit.NONE))
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            ScalingCard(scaled, {})
            ScalingCard(withoutMain, {})
        }
    }
}
