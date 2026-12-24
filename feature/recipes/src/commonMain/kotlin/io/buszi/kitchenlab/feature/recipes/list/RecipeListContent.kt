package io.buszi.kitchenlab.feature.recipes.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.archive
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.list.component.AddRecipeMenu
import io.buszi.kitchenlab.feature.recipes.list.component.EmptyRecipeTab
import io.buszi.kitchenlab.feature.recipes.list.component.PlannedRecipeCard
import io.buszi.kitchenlab.feature.recipes.list.component.RecipeCard
import io.buszi.kitchenlab.feature.recipes.list.component.RecipeTabs
import io.buszi.kitchenlab.feature.recipes.list.component.TagFilter
import io.buszi.kitchenlab.feature.recipes.list.model.PlannedRecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeCardUi
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListTab
import io.buszi.kitchenlab.feature.recipes.list.model.RecipeListUiState
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_tag
import io.buszi.kitchenlab.feature.recipes.resources.recipes_search_placeholder
import io.buszi.kitchenlab.feature.recipes.resources.tags_manage
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The search, tabs and tags stay in place, and only the chosen list scrolls. */
@Composable
internal fun RecipeListContent(
    uiState: RecipeListUiState,
    searchState: TextFieldState,
    onTabSelect: (RecipeListTab) -> Unit,
    onTagChange: (tagId: String, isChosen: Boolean) -> Unit,
    onTagsClear: () -> Unit,
    onOpen: (recipeId: String) -> Unit,
    onOpenPlanned: (plannedRecipeId: String) -> Unit,
    onAdd: (isFromClipboard: Boolean) -> Unit,
    onManageTags: () -> Unit,
    onOpenArchive: () -> Unit,
    onDuplicate: (RecipeCardUi) -> Unit,
    onDelete: (RecipeCardUi) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keeps how far each tab was scrolled.
    val tabStates = rememberSaveableStateHolder()

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            SearchAndTabs(uiState, searchState, onTabSelect, onManageTags, onOpenArchive)
            if (uiState.selectedTab == RecipeListTab.RECIPES && uiState.tags.isNotEmpty()) {
                TagFilter(
                    tags = uiState.tags,
                    chosenIds = uiState.chosenTagIds,
                    onChange = onTagChange,
                    onClear = onTagsClear,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)).padding(top = 8.dp),
                )
            }
            when {
                uiState.isLoading -> Unit
                uiState.countIn(uiState.selectedTab) == 0 -> EmptyRecipeTab(
                    uiState = uiState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
                )
                else -> tabStates.SaveableStateProvider(uiState.selectedTab.name) {
                    when (uiState.selectedTab) {
                        RecipeListTab.PLANNED -> PlannedGrid(uiState.planned, onOpenPlanned)
                        RecipeListTab.RECIPES -> RecipeGrid(uiState.recipes, onOpen, onDuplicate, onDelete)
                    }
                }
            }
        }
        if (!uiState.isLoading && uiState.selectedTab == RecipeListTab.RECIPES) AddRecipeButton(onAdd)
    }
}

@Composable
private fun SearchAndTabs(
    uiState: RecipeListUiState,
    searchState: TextFieldState,
    onTabSelect: (RecipeListTab) -> Unit,
    onManageTags: () -> Unit,
    onOpenArchive: () -> Unit,
) {
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.padding(start = Spacing.screenHorizontal, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            KitchenLabSearchBar(
                state = searchState,
                placeholder = stringResource(Res.string.recipes_search_placeholder),
                testTag = "recipe_search_bar",
                modifier = Modifier.weight(1f),
            )
            IconButton(onManageTags, Modifier.padding(start = 4.dp).size(Spacing.minTouchTarget).testTag("btn_manage_tags")) {
                Icon(painterResource(Res.drawable.ic_tag), stringResource(Res.string.tags_manage), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onOpenArchive, Modifier.size(Spacing.minTouchTarget).testTag("btn_open_recipe_archive")) {
                Icon(painterResource(CoreRes.drawable.ic_history), stringResource(CoreRes.string.archive), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (!uiState.isLoading) RecipeTabs(uiState.selectedTab, uiState::countIn, onTabSelect)
    }
}

@Composable
private fun AddRecipeButton(onAdd: (isFromClipboard: Boolean) -> Unit) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    AddRecipeMenu(
        isOpen = isOpen,
        onOpenChange = { isOpen = it },
        onCreateInEditor = {
            isOpen = false
            onAdd(false)
        },
        onCreateFromClipboard = {
            isOpen = false
            onAdd(true)
        },
    )
}

@Composable
private fun PlannedGrid(planned: List<PlannedRecipeCardUi>, onOpen: (plannedRecipeId: String) -> Unit) {
    CardGrid(firstId = planned.first().id, bottomPadding = 16.dp) {
        items(planned, key = { it.id }) {
            PlannedRecipeCard(it, onClick = { onOpen(it.id) }, Modifier.testTag("planned_recipe_card"))
        }
    }
}

@Composable
private fun RecipeGrid(
    recipes: List<RecipeCardUi>,
    onOpen: (recipeId: String) -> Unit,
    onDuplicate: (RecipeCardUi) -> Unit,
    onDelete: (RecipeCardUi) -> Unit,
) {
    // The last card can be scrolled above the floating button.
    CardGrid(firstId = recipes.first().id, bottomPadding = 96.dp) {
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

/** @param firstId of the first card. A new one can come there, where the grid wouldn't scroll by itself. */
@Composable
private fun CardGrid(firstId: String, bottomPadding: Dp, content: LazyGridScope.() -> Unit) {
    val gridState = rememberLazyGridState()
    var shownFirstId by rememberSaveable { mutableStateOf(firstId) }
    LaunchedEffect(firstId) {
        if (firstId != shownFirstId) gridState.scrollToItem(0)
        shownFirstId = firstId
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier.fillMaxSize(),
        state = gridState,
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .add(WindowInsets(left = Spacing.screenHorizontal, top = 16.dp, right = Spacing.screenHorizontal, bottom = bottomPadding))
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

private val previewState = RecipeListUiState(
    isLoading = false,
    planned = listOf(PlannedRecipeCardUi("1", "Barley with squash", Instant.parse("2026-12-26T18:00:00Z"), 3, 8)),
    recipes = listOf(
        RecipeCardUi("1", "Barley with squash", "pearl barley", DisplayAmount(500.0, null, DisplayUnit.GRAM), 8),
        RecipeCardUi("2", "Tomato soup", null, null, 4),
    ),
    hasPlanned = true,
    hasRecipes = true,
    tags = sampleTags,
    chosenTagIds = setOf("dinner"),
)

@PreviewLightDark
@Composable
private fun RecipesPreview() {
    PreviewSurface { RecipeListContent(previewState, rememberTextFieldState(), {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun PlannedPreview() {
    PreviewSurface { RecipeListContent(previewState.copy(selectedTab = RecipeListTab.PLANNED), rememberTextFieldState(), {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun NoRecipesPreview() {
    PreviewSurface { RecipeListContent(RecipeListUiState(isLoading = false), rememberTextFieldState(), {}, { _, _ -> }, {}, {}, {}, {}, {}, {}, {}, {}) }
}
