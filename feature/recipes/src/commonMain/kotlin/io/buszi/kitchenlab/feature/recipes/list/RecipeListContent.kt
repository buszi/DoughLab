package io.buszi.kitchenlab.feature.recipes.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.list.component.RecipeCard
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_recipes
import io.buszi.kitchenlab.feature.recipes.resources.recipes_empty
import io.buszi.kitchenlab.feature.recipes.resources.recipes_empty_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_search_placeholder
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun RecipeListContent(uiState: RecipeListUiState, searchState: TextFieldState, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        KitchenLabSearchBar(
            state = searchState,
            placeholder = stringResource(Res.string.recipes_search_placeholder),
            testTag = "recipe_search_bar",
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                .padding(start = Spacing.screenHorizontal, top = 16.dp, end = Spacing.screenHorizontal),
        )
        when {
            uiState.isLoading -> Unit
            uiState.recipes.isEmpty() -> EmptyList(uiState.hasRecipes)
            else -> RecipeGrid(uiState.recipes)
        }
    }
}

@Composable
private fun EmptyList(hasRecipes: Boolean) {
    val modifier = Modifier
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
    if (hasRecipes) {
        EmptyState(
            icon = painterResource(CoreRes.drawable.ic_search),
            title = stringResource(Res.string.recipes_no_results),
            modifier = modifier.testTag("recipes_no_results"),
            hint = stringResource(Res.string.recipes_no_results_hint),
        )
    } else {
        EmptyState(
            icon = painterResource(Res.drawable.ic_recipes),
            title = stringResource(Res.string.recipes_empty),
            modifier = modifier.testTag("recipes_empty"),
            hint = stringResource(Res.string.recipes_empty_hint),
        )
    }
}

@Composable
private fun RecipeGrid(recipes: List<RecipeCardUi>) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .add(WindowInsets(left = Spacing.screenHorizontal, top = 16.dp, right = Spacing.screenHorizontal, bottom = 16.dp))
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(recipes, key = { it.id }) { RecipeCard(it, Modifier.testTag("recipe_card")) }
    }
}

@PreviewLightDark
@Composable
private fun RecipeListPreview() {
    val recipes = listOf(
        RecipeCardUi("1", "Barley with squash", "pearl barley", DisplayAmount(500.0, null, DisplayUnit.GRAM), 8),
        RecipeCardUi("2", "Tomato soup", null, null, 4),
    )
    PreviewSurface { RecipeListContent(RecipeListUiState(false, recipes, hasRecipes = true), rememberTextFieldState()) }
}

@PreviewLightDark
@Composable
private fun NoRecipesPreview() {
    PreviewSurface { RecipeListContent(RecipeListUiState(isLoading = false), rememberTextFieldState()) }
}

@PreviewLightDark
@Composable
private fun NoMatchesPreview() {
    PreviewSurface { RecipeListContent(RecipeListUiState(isLoading = false, hasRecipes = true), rememberTextFieldState("sushi")) }
}
