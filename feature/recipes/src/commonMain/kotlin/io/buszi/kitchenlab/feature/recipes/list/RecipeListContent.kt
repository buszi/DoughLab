package io.buszi.kitchenlab.feature.recipes.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.recipe.scaling.DisplayAmount
import io.buszi.kitchenlab.core.recipe.scaling.DisplayUnit
import io.buszi.kitchenlab.core.ui.component.KitchenLabSearchBar
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.component.rememberTabPagerState
import io.buszi.kitchenlab.core.ui.navigation.growsInto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.archive
import io.buszi.kitchenlab.core.ui.resources.ic_history
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.RecipeRoute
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
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_tag
import io.buszi.kitchenlab.feature.recipes.resources.recipe_tab_recipes
import io.buszi.kitchenlab.feature.recipes.resources.recipes_search_placeholder
import io.buszi.kitchenlab.feature.recipes.resources.tags_manage
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The search and tabs stay in place, and only the chosen list scrolls. The lists can be swiped sideways. */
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
    val tabs = rememberTabPagerState(uiState.selectedTab.ordinal, RecipeListTab.entries.size, onSelect = { onTabSelect(RecipeListTab.entries[it]) })
    val sides = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TitleAndSearch(searchState, onManageTags, onOpenArchive)
            if (!uiState.isLoading) {
                RecipeTabs(
                    selected = RecipeListTab.entries[tabs.selectedIndex],
                    countIn = uiState::countIn,
                    onSelect = { tabs.select(it.ordinal) },
                    modifier = sides,
                    position = { tabs.position },
                )
                HorizontalPager(tabs.pagerState, Modifier.fillMaxSize(), key = { RecipeListTab.entries[it].name }) { index ->
                    val tab = RecipeListTab.entries[index]
                    Column(Modifier.fillMaxSize()) {
                        if (tab == RecipeListTab.RECIPES && uiState.tags.isNotEmpty()) {
                            TagFilter(uiState.tags, uiState.chosenTagIds, onTagChange, onTagsClear, sides.padding(top = 8.dp))
                        }
                        when {
                            uiState.countIn(tab) == 0 -> EmptyRecipeTab(tab, uiState, sides.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)))
                            tab == RecipeListTab.PLANNED -> PlannedGrid(uiState.planned, onOpenPlanned)
                            else -> RecipeGrid(uiState.recipes, onOpen, onDuplicate, onDelete)
                        }
                    }
                }
            }
        }
        AddRecipeButton(isShown = !uiState.isLoading && tabs.selectedIndex == RecipeListTab.RECIPES.ordinal, onAdd)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TitleAndSearch(searchState: TextFieldState, onManageTags: () -> Unit, onOpenArchive: () -> Unit) {
    Column(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
            .padding(top = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // A low window, such as a phone on its side, needs the space for the list.
        if (LocalWindowInfo.current.containerDpSize.height >= 480.dp) {
            Text(
                text = stringResource(Res.string.recipe_tab_recipes),
                modifier = Modifier.padding(horizontal = Spacing.screenHorizontal).semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
        }
        Row(Modifier.padding(start = Spacing.screenHorizontal, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            KitchenLabSearchBar(
                state = searchState,
                placeholder = stringResource(Res.string.recipes_search_placeholder),
                testTag = "recipe_search_bar",
                modifier = Modifier.weight(1f),
            )
            IconButton(onManageTags, IconButtonDefaults.shapes(), Modifier.padding(start = 4.dp).size(Spacing.minTouchTarget).testTag("btn_manage_tags")) {
                Icon(painterResource(Res.drawable.ic_tag), stringResource(Res.string.tags_manage), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onOpenArchive, IconButtonDefaults.shapes(), Modifier.size(Spacing.minTouchTarget).testTag("btn_open_recipe_archive")) {
                Icon(painterResource(CoreRes.drawable.ic_history), stringResource(CoreRes.string.archive), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Grows out of its corner when the user turns to the recipes, and shrinks back into it. */
@Composable
private fun AddRecipeButton(isShown: Boolean, onAdd: (isFromClipboard: Boolean) -> Unit) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    if (!isShown) isOpen = false
    val motion = MaterialTheme.motionScheme
    val corner = TransformOrigin(if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else 0f, 1f)
    AnimatedVisibility(
        visible = isShown,
        enter = scaleIn(motion.defaultSpatialSpec(), transformOrigin = corner) + fadeIn(motion.defaultEffectsSpec()),
        exit = scaleOut(motion.fastEffectsSpec(), transformOrigin = corner) + fadeOut(motion.fastEffectsSpec()),
    ) {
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
}

@Composable
private fun PlannedGrid(planned: List<PlannedRecipeCardUi>, onOpen: (plannedRecipeId: String) -> Unit) {
    CardGrid(firstId = planned.first().id, bottomPadding = 16.dp) {
        items(planned, key = { it.id }) {
            PlannedRecipeCard(it, onClick = { onOpen(it.id) }, itemMotion().growsInto(PlannedRecipeRoute(it.id)).testTag("planned_recipe_card"))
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
                modifier = itemMotion().growsInto(RecipeRoute(recipe.id)).testTag("recipe_card"),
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
    planned = listOf(PlannedRecipeCardUi("1", "Barley with squash", Instant.parse("2026-12-26T18:00:00Z"), 3, 8, BuiltInTag.RICE_AND_GROATS.look!!)),
    recipes = listOf(
        RecipeCardUi("1", "Barley with squash", "pearl barley", DisplayAmount(500.0, null, DisplayUnit.GRAM), 8, BuiltInTag.RICE_AND_GROATS.look!!),
        RecipeCardUi("2", "Tomato soup", null, null, 4, BuiltInTag.SOUP.look!!),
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
