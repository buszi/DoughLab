package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import io.buszi.kitchenlab.core.ui.component.ShareListButton
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.share.listLine
import io.buszi.kitchenlab.feature.recipes.format.plainText
import io.buszi.kitchenlab.feature.recipes.scaling.ScaledRecipe
import io.buszi.kitchenlab.feature.recipes.scaling.inSize

/**
 * Shares the ingredients in the size shown. Section headings are left out, since they would become items to tick.
 *
 * @param tickedIds ingredients that are ready, which are left out too.
 */
@Composable
internal fun ShareIngredientsButton(scaled: ScaledRecipe, modifier: Modifier = Modifier, tickedIds: Set<String> = emptySet()) {
    val lines = scaled.recipe.ingredients
        .filterNot { it.id in tickedIds }
        .map { listLine(it.name, quantityText(scaled, it), plainText(it.note)) }
    ShareListButton(scaled.recipe.title, lines, modifier)
}

@PreviewLightDark
@Composable
private fun ShareIngredientsButtonPreview() {
    PreviewSurface { ShareIngredientsButton(sampleRecipe.inSize(ChosenSize(13.0))) }
}
