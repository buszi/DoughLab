package io.buszi.kitchenlab.feature.recipes.format

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_cloves
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_grams
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_kilograms
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_liters
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_milliliters
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_none
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_pieces
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_tablespoons
import io.buszi.kitchenlab.feature.recipes.resources.unit_name_teaspoons
import org.jetbrains.compose.resources.stringResource

/** What a unit is called when choosing one. */
@Composable
internal fun unitName(unit: DisplayUnit): String = stringResource(
    when (unit) {
        DisplayUnit.GRAM -> Res.string.unit_name_grams
        DisplayUnit.KILOGRAM -> Res.string.unit_name_kilograms
        DisplayUnit.MILLILITER -> Res.string.unit_name_milliliters
        DisplayUnit.LITER -> Res.string.unit_name_liters
        DisplayUnit.PIECE -> Res.string.unit_name_pieces
        DisplayUnit.CLOVE -> Res.string.unit_name_cloves
        DisplayUnit.TEASPOON -> Res.string.unit_name_teaspoons
        DisplayUnit.TABLESPOON -> Res.string.unit_name_tablespoons
        DisplayUnit.NONE -> Res.string.unit_name_none
    },
)
