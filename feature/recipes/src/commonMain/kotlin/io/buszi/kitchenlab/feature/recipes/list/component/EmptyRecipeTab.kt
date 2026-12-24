package io.buszi.kitchenlab.feature.recipes.list.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_event
import io.buszi.kitchenlab.core.ui.resources.ic_recipes
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListTab
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.planned_empty
import io.buszi.kitchenlab.feature.recipes.resources.planned_empty_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_empty
import io.buszi.kitchenlab.feature.recipes.resources.recipes_empty_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results_tags_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_results_in_other_tab
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Explains why [tab] has nothing in it. */
@Composable
internal fun EmptyRecipeTab(tab: RecipeListTab, uiState: RecipeListUiState, modifier: Modifier = Modifier) {
    val isPlannedTab = tab == RecipeListTab.PLANNED
    when {
        // Planned recipes have no tags, so they aren't an answer to the chosen ones.
        !isPlannedTab && uiState.chosenTagIds.isNotEmpty() -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_search),
            title = stringResource(Res.string.recipes_no_results),
            modifier = modifier.testTag("recipes_no_results_tags"),
            hint = stringResource(Res.string.recipes_no_results_tags_hint),
        )
        if (isPlannedTab) uiState.hasPlanned else uiState.hasRecipes -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_search),
            title = stringResource(Res.string.recipes_no_results),
            modifier = modifier.testTag(if (uiState.hasMatchesOutside(tab)) "recipes_results_in_other_tab" else "recipes_no_results"),
            hint = stringResource(
                if (uiState.hasMatchesOutside(tab)) Res.string.recipes_results_in_other_tab else Res.string.recipes_no_results_hint,
            ),
        )
        isPlannedTab -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_event),
            title = stringResource(Res.string.planned_empty),
            modifier = modifier.testTag("planned_empty"),
            hint = stringResource(Res.string.planned_empty_hint),
        )
        else -> EmptyState(
            icon = painterResource(CoreRes.drawable.ic_recipes),
            title = stringResource(Res.string.recipes_empty),
            modifier = modifier.testTag("recipes_empty"),
            hint = stringResource(Res.string.recipes_empty_hint),
        )
    }
}

@PreviewLightDark
@Composable
private fun NothingPlannedPreview() {
    PreviewSurface { EmptyRecipeTab(RecipeListTab.PLANNED, RecipeListUiState()) }
}

@PreviewLightDark
@Composable
private fun NoRecipesPreview() {
    PreviewSurface { EmptyRecipeTab(RecipeListTab.RECIPES, RecipeListUiState()) }
}

@PreviewLightDark
@Composable
private fun NoMatchesPreview() {
    PreviewSurface { EmptyRecipeTab(RecipeListTab.RECIPES, RecipeListUiState(hasRecipes = true)) }
}

@PreviewLightDark
@Composable
private fun NoMatchesWithTagsPreview() {
    PreviewSurface { EmptyRecipeTab(RecipeListTab.RECIPES, RecipeListUiState(hasRecipes = true, chosenTagIds = setOf("dinner"))) }
}
