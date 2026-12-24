package io.buszi.kitchenlab.feature.recipes.cooking.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.SheetTitle
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.ingredientSections
import io.buszi.kitchenlab.feature.recipes.component.sampleRecipe
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_ingredients
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** All ingredients with their amounts. They have no ticks, because a ticked one is dimmed, and here its amount is looked up. */
@Composable
internal fun IngredientsSheet(isOpen: Boolean, scaled: ScaledRecipe, onDismiss: () -> Unit) {
    KitchenLabSheet(isOpen, onDismiss) { IngredientsSheetContent(scaled) }
}

@Composable
private fun IngredientsSheetContent(scaled: ScaledRecipe) {
    LazyColumn(
        modifier = Modifier.testTag("cooking_ingredients"),
        contentPadding = PaddingValues(start = Spacing.screenHorizontal, end = Spacing.screenHorizontal, bottom = 16.dp),
    ) {
        item { SheetTitle(painterResource(CoreRes.drawable.ic_basket), stringResource(Res.string.recipe_ingredients), Modifier.padding(bottom = 8.dp)) }
        ingredientSections(scaled)
    }
}

@PreviewLightDark
@Composable
private fun IngredientsSheetPreview() {
    PreviewSurface { IngredientsSheetContent(sampleRecipe.inSize(ChosenSize(13.0))) }
}
