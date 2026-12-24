package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.CountedTab
import io.buszi.kitchenlab.core.ui.component.CountedTabRow
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListTab
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.recipe_tab_planned
import io.buszi.kitchenlab.feature.recipes.resources.recipe_tab_recipes
import org.jetbrains.compose.resources.stringResource

/**
 * @param countIn the number shown next to the tab's name, or 0 for none.
 * @param position see [CountedTabRow].
 */
@Composable
internal fun RecipeTabs(
    selected: RecipeListTab,
    countIn: (RecipeListTab) -> Int,
    onSelect: (RecipeListTab) -> Unit,
    modifier: Modifier = Modifier,
    position: (() -> Float)? = null,
) {
    CountedTabRow(
        tabs = RecipeListTab.entries.map { CountedTab(stringResource(it.label), countIn(it), "recipe_tab_${it.name.lowercase()}") },
        selectedIndex = selected.ordinal,
        onSelect = { onSelect(RecipeListTab.entries[it]) },
        modifier = modifier,
        position = position,
    )
}

private val RecipeListTab.label
    get() = when (this) {
        RecipeListTab.PLANNED -> Res.string.recipe_tab_planned
        RecipeListTab.RECIPES -> Res.string.recipe_tab_recipes
    }

@PreviewLightDark
@Composable
private fun RecipeTabsPreview() {
    PreviewSurface { RecipeTabs(RecipeListTab.PLANNED, countIn = { if (it == RecipeListTab.PLANNED) 2 else 14 }, onSelect = {}) }
}
