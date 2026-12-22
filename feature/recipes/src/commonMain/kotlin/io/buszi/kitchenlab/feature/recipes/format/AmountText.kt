package io.buszi.kitchenlab.feature.recipes.format

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.format.rememberNumberFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.unit_grams
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.amount_range
import io.buszi.kitchenlab.feature.recipes.resources.unit_cloves
import io.buszi.kitchenlab.feature.recipes.resources.unit_cloves_fraction
import io.buszi.kitchenlab.feature.recipes.resources.unit_kilograms
import io.buszi.kitchenlab.feature.recipes.resources.unit_liters
import io.buszi.kitchenlab.feature.recipes.resources.unit_milliliters
import io.buszi.kitchenlab.feature.recipes.resources.unit_pieces
import io.buszi.kitchenlab.feature.recipes.resources.unit_tablespoons
import io.buszi.kitchenlab.feature.recipes.resources.unit_tablespoons_fraction
import io.buszi.kitchenlab.feature.recipes.resources.unit_teaspoons
import io.buszi.kitchenlab.feature.recipes.resources.unit_teaspoons_fraction
import kotlin.math.abs
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** "500 g", "1.4–1.6 l" or "5 cloves". Says nothing about whether it is approximate. */
@Composable
internal fun amountText(amount: DisplayAmount): String {
    val format = rememberNumberFormat()
    // Grams of a kilogram still matter.
    val decimals = if (amount.unit == DisplayUnit.KILOGRAM || amount.unit == DisplayUnit.LITER) 3 else 2
    val from = format.format(amount.from, decimals)
    val number = amount.to?.let { stringResource(Res.string.amount_range, from, format.format(it, decimals)) } ?: from
    // The noun follows the last number: "4–5 cloves".
    val count = amount.to ?: amount.from
    return when (amount.unit) {
        DisplayUnit.GRAM -> stringResource(CoreRes.string.unit_grams, number)
        DisplayUnit.KILOGRAM -> stringResource(Res.string.unit_kilograms, number)
        DisplayUnit.MILLILITER -> stringResource(Res.string.unit_milliliters, number)
        DisplayUnit.LITER -> stringResource(Res.string.unit_liters, number)
        DisplayUnit.PIECE -> stringResource(Res.string.unit_pieces, number)
        DisplayUnit.CLOVE -> countedText(count, number, Res.plurals.unit_cloves, Res.string.unit_cloves_fraction)
        DisplayUnit.TEASPOON -> countedText(count, number, Res.plurals.unit_teaspoons, Res.string.unit_teaspoons_fraction)
        DisplayUnit.TABLESPOON -> countedText(count, number, Res.plurals.unit_tablespoons, Res.string.unit_tablespoons_fraction)
        DisplayUnit.NONE -> number
    }
}

/** Plurals only know whole numbers, and in Polish fractions have a form of their own. */
@Composable
private fun countedText(count: Double, number: String, whole: PluralStringResource, fraction: StringResource): String {
    val rounded = count.roundToInt()
    return if (abs(count - rounded) < 0.005) pluralStringResource(whole, rounded, number) else stringResource(fraction, number)
}

@PreviewLightDark
@Composable
private fun AmountTextPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            Text(amountText(DisplayAmount(1.4, 1.6, DisplayUnit.LITER)))
            Text(amountText(DisplayAmount(1.0, null, DisplayUnit.CLOVE)))
            Text(amountText(DisplayAmount(4.0, 5.0, DisplayUnit.CLOVE)))
            Text(amountText(DisplayAmount(1.5, null, DisplayUnit.TABLESPOON)))
        }
    }
}
