package io.buszi.kitchenlab.feature.recipes.tags

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.LazyListSegment
import io.buszi.kitchenlab.core.ui.component.itemMotion
import io.buszi.kitchenlab.core.ui.navigation.growsInto
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_arrow_back
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.TagRoute
import io.buszi.kitchenlab.feature.recipes.component.PartTitle
import io.buszi.kitchenlab.feature.recipes.component.sampleTags
import io.buszi.kitchenlab.feature.recipes.format.tagGroupName
import io.buszi.kitchenlab.feature.recipes.format.tagName
import io.buszi.kitchenlab.feature.recipes.look.icon
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_tag
import io.buszi.kitchenlab.feature.recipes.resources.recipe_back
import io.buszi.kitchenlab.feature.recipes.resources.recipe_tags
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_own
import io.buszi.kitchenlab.feature.recipes.resources.tag_recipes
import io.buszi.kitchenlab.feature.recipes.resources.tags_add
import io.buszi.kitchenlab.feature.recipes.resources.tags_own_empty
import io.buszi.kitchenlab.feature.recipes.tags.model.TagListUiState
import io.buszi.kitchenlab.feature.recipes.tags.model.TagUsage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The user's own tags come first. Rows are tagged `tag_row_<key>` or `tag_row_own_<number>`. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TagListContent(uiState: TagListUiState, onOpen: (tagId: String) -> Unit, onAdd: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.recipe_tags), maxLines = 1) },
                navigationIcon = {
                    IconButton(onBack, IconButtonDefaults.shapes(), Modifier.testTag("btn_back")) {
                        Icon(painterResource(CoreRes.drawable.ic_arrow_back), stringResource(Res.string.recipe_back))
                    }
                },
            )
        },
    ) { insets ->
        if (uiState.isLoading) return@Scaffold
        Box(Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("tag_list"),
                contentPadding = PaddingValues(
                    start = Spacing.screenHorizontal,
                    end = Spacing.screenHorizontal,
                    bottom = insets.calculateBottomPadding() + 32.dp,
                ),
            ) {
                ownTags(uiState.tags.filter { it.tag is RecipeTag.Own }, onOpen, onAdd)
                val builtIn = uiState.tags.filter { it.tag is RecipeTag.BuiltIn }.groupBy { (it.tag as RecipeTag.BuiltIn).tag.group }
                for ((group, tags) in builtIn) {
                    item(key = group.name) { PartTitle(tagGroupName(group)) }
                    itemsIndexed(tags, key = { _, usage -> usage.tag.id }) { index, usage -> TagRow(usage, index, tags.size, "tag_row_${usage.tag.id}", onOpen) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun LazyListScope.ownTags(tags: List<TagUsage>, onOpen: (tagId: String) -> Unit, onAdd: () -> Unit) {
    item(key = "own") {
        Column {
            PartTitle(stringResource(Res.string.tag_group_own))
            if (tags.isEmpty()) {
                Text(
                    text = stringResource(Res.string.tags_own_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    itemsIndexed(tags, key = { _, usage -> usage.tag.id }) { index, usage -> TagRow(usage, index, tags.size, "tag_row_own_$index", onOpen) }
    item(key = "add") {
        FilledTonalButton(onAdd, ButtonDefaults.shapes(), itemMotion().padding(top = 8.dp).heightIn(min = Spacing.minTouchTarget).testTag("btn_add_tag")) {
            ButtonIcon(CoreRes.drawable.ic_add)
            Text(stringResource(Res.string.tags_add))
        }
    }
}

@Composable
private fun LazyItemScope.TagRow(usage: TagUsage, index: Int, count: Int, testTag: String, onOpen: (tagId: String) -> Unit) {
    LazyListSegment(index, count, Modifier.growsInto(TagRoute(usage.tag.id)).testTag(testTag), onClick = { onOpen(usage.tag.id) }) {
        Row(
            modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = Spacing.cardPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(usage.tag.icon ?: Res.drawable.ic_tag), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(tagName(usage.tag), Modifier.weight(1f).testTag("${testTag}_name"), style = MaterialTheme.typography.titleMedium)
            if (usage.recipeCount > 0) {
                Text(
                    text = pluralStringResource(Res.plurals.tag_recipes, usage.recipeCount, usage.recipeCount),
                    modifier = Modifier.testTag("${testTag}_count"),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TagListPreview() {
    PreviewSurface { TagListContent(TagListUiState(isLoading = false, sampleTags.mapIndexed { index, tag -> TagUsage(tag, index) }), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun NoOwnTagsPreview() {
    val tags = BuiltInTag.entries.map { TagUsage(RecipeTag.BuiltIn(it), 0) }
    PreviewSurface { TagListContent(TagListUiState(isLoading = false, tags), {}, {}, {}) }
}
