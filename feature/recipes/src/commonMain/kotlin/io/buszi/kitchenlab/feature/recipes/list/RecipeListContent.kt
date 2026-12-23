package io.buszi.kitchenlab.feature.recipes.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.component.EmptyState
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_search
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.list.component.AddRecipeMenu
import io.buszi.kitchenlab.feature.recipes.list.component.PlannedRecipeCard
import io.buszi.kitchenlab.feature.recipes.list.component.RecipeCard
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_recipes
import io.buszi.kitchenlab.feature.recipes.resources.recipes_empty
import io.buszi.kitchenlab.feature.recipes.resources.recipes_empty_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results
import io.buszi.kitchenlab.feature.recipes.resources.recipes_no_results_hint
import io.buszi.kitchenlab.feature.recipes.resources.recipes_search_placeholder
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun RecipeListContent(
    uiState: RecipeListUiState,
    searchState: TextFieldState,
    onOpen: (recipeId: String) -> Unit,
    onOpenPlanned: (plannedRecipeId: String) -> Unit,
    onAdd: (isFromClipboard: Boolean) -> Unit,
    onDuplicate: (RecipeCardUi) -> Unit,
    onDelete: (RecipeCardUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isAdding by rememberSaveable { mutableStateOf(false) }
    Box(modifier.fillMaxSize()) {
        ListWithSearch(uiState, searchState, onOpen, onOpenPlanned, onDuplicate, onDelete)
        AddRecipeMenu(
            isOpen = isAdding,
            onOpenChange = { isAdding = it },
            onCreateInEditor = {
                isAdding = false
                onAdd(false)
            },
            onCreateFromClipboard = {
                isAdding = false
                onAdd(true)
            },
        )
    }
}

@Composable
private fun ListWithSearch(
    uiState: RecipeListUiState,
    searchState: TextFieldState,
    onOpen: (recipeId: String) -> Unit,
    onOpenPlanned: (plannedRecipeId: String) -> Unit,
    onDuplicate: (RecipeCardUi) -> Unit,
    onDelete: (RecipeCardUi) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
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
            uiState.planned.isEmpty() && uiState.recipes.isEmpty() -> EmptyList(uiState.hasRecipes)
            else -> RecipeGrid(uiState.planned, uiState.recipes, onOpen, onOpenPlanned, onDuplicate, onDelete)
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
private fun RecipeGrid(
    planned: List<PlannedRecipeCardUi>,
    recipes: List<RecipeCardUi>,
    onOpen: (recipeId: String) -> Unit,
    onOpenPlanned: (plannedRecipeId: String) -> Unit,
    onDuplicate: (RecipeCardUi) -> Unit,
    onDelete: (RecipeCardUi) -> Unit,
) {
    val gridState = rememberLazyGridState()
    // A recipe that was just saved comes first, where the grid wouldn't scroll by itself.
    val firstRecipeId = recipes.firstOrNull()?.id
    var firstId by rememberSaveable { mutableStateOf(firstRecipeId) }
    LaunchedEffect(firstRecipeId) {
        if (firstRecipeId != firstId) gridState.scrollToItem(0)
        firstId = firstRecipeId
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier.fillMaxSize(),
        state = gridState,
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .add(WindowInsets(left = Spacing.screenHorizontal, top = 16.dp, right = Spacing.screenHorizontal, bottom = 96.dp))
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(planned, key = { "planned_${it.id}" }, span = { GridItemSpan(maxLineSpan) }) {
            PlannedRecipeCard(it, onClick = { onOpenPlanned(it.id) }, Modifier.testTag("planned_recipe_card"))
        }
        items(recipes, key = { it.id }) { recipe ->
            RecipeCard(
                recipe = recipe,
                onClick = { onOpen(recipe.id) },
                onDuplicate = { onDuplicate(recipe) },
                onDelete = { onDelete(recipe) },
                modifier = Modifier.testTag("recipe_card"),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun RecipeListPreview() {
    val recipes = listOf(
        RecipeCardUi("1", "Barley with squash", "pearl barley", DisplayAmount(500.0, null, DisplayUnit.GRAM), 8),
        RecipeCardUi("2", "Tomato soup", null, null, 4),
    )
    val planned = listOf(PlannedRecipeCardUi("1", "Barley with squash", Instant.parse("2026-12-26T18:00:00Z"), 3, 8))
    PreviewSurface { RecipeListContent(RecipeListUiState(false, planned, recipes, hasRecipes = true), rememberTextFieldState(), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun NoRecipesPreview() {
    PreviewSurface { RecipeListContent(RecipeListUiState(isLoading = false), rememberTextFieldState(), {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun NoMatchesPreview() {
    PreviewSurface { RecipeListContent(RecipeListUiState(isLoading = false, hasRecipes = true), rememberTextFieldState("sushi"), {}, {}, {}, {}, {}) }
}
