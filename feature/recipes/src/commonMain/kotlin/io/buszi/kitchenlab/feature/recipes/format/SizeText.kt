package io.buszi.kitchenlab.feature.recipes.format

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.recipe.model.RecipeUnit
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.amount_about
import io.buszi.kitchenlab.feature.recipes.resources.servings
import io.buszi.kitchenlab.feature.recipes.resources.servings_fraction
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlin.math.abs
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The size something was made in: "Pearl barley 800 g · about 13 servings". */
@Composable
internal fun sizeText(scaled: ScaledRecipe): String {
    val main = scaled.mainIngredient?.let { main -> scaled.mainAmount?.let { "${main.name} ${approximateText(it)}" } }
    return listOfNotNull(main, servingsText(scaled.servings)).joinToString(" · ")
}

@Composable
private fun servingsText(servings: DisplayAmount): String {
    val whole = servings.from.roundToInt()
    val text = if (abs(servings.from - whole) < 0.005) {
        pluralStringResource(Res.plurals.servings, whole, whole)
    } else {
        stringResource(Res.string.servings_fraction, rememberNumberFormat().format(servings.from, decimals = 2))
    }
    return if (servings.isApproximate) stringResource(Res.string.amount_about, text) else text
}

@PreviewLightDark
@Composable
private fun SizeTextPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            Text(sizeText(sampleRecipe.inSize(ChosenSize())))
            Text(sizeText(sampleRecipe.inSize(ChosenSize(800.0, "1", RecipeUnit.GRAM))))
            Text(sizeText(sampleRecipe.inSize(ChosenSize(2.5))))
        }
    }
}
