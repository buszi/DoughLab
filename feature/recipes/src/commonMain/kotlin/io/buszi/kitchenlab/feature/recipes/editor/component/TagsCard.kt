package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_sparkle
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.TagChip
import io.buszi.kitchenlab.feature.recipes.editor.RecipeEditorEvent
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeDraft
import io.buszi.kitchenlab.feature.recipes.format.tagGroupName
import io.buszi.kitchenlab.feature.recipes.format.tagName
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.look.icon
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_tags_checking
import io.buszi.kitchenlab.feature.recipes.resources.editor_tags_names
import io.buszi.kitchenlab.feature.recipes.resources.editor_tags_none
import io.buszi.kitchenlab.feature.recipes.resources.editor_tags_none_fit
import io.buszi.kitchenlab.feature.recipes.resources.editor_tags_suggested
import io.buszi.kitchenlab.feature.recipes.resources.ic_expand
import io.buszi.kitchenlab.feature.recipes.resources.ic_tag
import io.buszi.kitchenlab.feature.recipes.resources.recipe_tags
import io.buszi.kitchenlab.feature.recipes.resources.tag_group_own
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Names the chosen tags, and shows all of them by group when it is open. Built-in tags are tagged `tag_<key>`, the user's
 * own `tag_own_<number>`, those that will be added with the recipe `tag_new_<number>` and suggestions `tag_suggested_<number>`.
 */
@Composable
internal fun TagsCard(draft: RecipeDraft, ownTags: List<RecipeTag.Own>, onEvent: (RecipeEditorEvent) -> Unit, modifier: Modifier = Modifier) {
    val isOpen = draft.openEntryId == RecipeDraft.TAGS_ID
    val colors = MaterialTheme.colorScheme
    val turn by animateFloatAsState(if (isOpen) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec())
    EditorCard(isOpen, modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEvent(RecipeEditorEvent.OpenEntry(RecipeDraft.TAGS_ID.takeIf { !isOpen })) }
                .testTag("tags_card")
                .heightIn(min = 60.dp)
                .padding(horizontal = Spacing.cardPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(Res.drawable.ic_tag), contentDescription = null, tint = colors.primary)
            Column(Modifier.weight(1f)) {
                Text(stringResource(Res.string.recipe_tags), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = chosenNames(draft, ownTags).ifEmpty { listOf(stringResource(Res.string.editor_tags_none)) }.joinToString(" · "),
                    modifier = Modifier.testTag("chosen_tags"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            Icon(painterResource(Res.drawable.ic_expand), contentDescription = null, Modifier.rotate(turn), tint = colors.onSurfaceVariant)
        }
        FoldingFields(!isOpen, isInstant = false) { TagSuggestions(draft, ownTags, onEvent) }
        FoldingFields(isOpen, isInstant = false) {
            Column(Modifier.padding(start = Spacing.cardPadding, end = Spacing.cardPadding, bottom = Spacing.cardPadding)) {
                TagGroups(draft, ownTags, onEvent)
            }
        }
    }
}

/** Not when the card is open, since it shows the same tags then. */
@Composable
private fun TagSuggestions(draft: RecipeDraft, ownTags: List<RecipeTag.Own>, onEvent: (RecipeEditorEvent) -> Unit) {
    val tags = (BuiltInTag.entries.map { RecipeTag.BuiltIn(it) } + ownTags).associateBy { it.id }
    val suggested = draft.suggestedTagIds.mapNotNull { tags[it] }
    if (!draft.isCheckingTags && draft.tagCheckMethod == null) return
    Column(Modifier.padding(start = Spacing.cardPadding, end = Spacing.cardPadding, bottom = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(CoreRes.drawable.ic_sparkle), contentDescription = null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.tertiary)
            Text(
                text = stringResource(
                    when {
                        draft.isCheckingTags -> Res.string.editor_tags_checking
                        suggested.isEmpty() -> Res.string.editor_tags_none_fit
                        else -> Res.string.editor_tags_suggested
                    },
                ),
                modifier = Modifier.testTag("tag_suggestions_title"),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        if (draft.tagCheckMethod != null && draft.tagCheckMethod != TagCheckMethod.AI) {
            Text(
                text = stringResource(Res.string.editor_tags_names),
                modifier = Modifier.testTag("tag_suggestions_note"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            suggested.forEachIndexed { index, tag ->
                TagChip(
                    name = tagName(tag),
                    isChosen = tag.id in draft.tagIds,
                    onChange = { onEvent(RecipeEditorEvent.ChangeTag(tag.id, it)) },
                    modifier = Modifier.testTag("tag_suggested_$index"),
                    icon = tag.icon,
                )
            }
        }
    }
}

@Composable
private fun chosenNames(draft: RecipeDraft, ownTags: List<RecipeTag.Own>): List<String> =
    (BuiltInTag.entries.map { RecipeTag.BuiltIn(it) } + ownTags).filter { it.id in draft.tagIds }.map { tagName(it) } + draft.chosenNewTags

@Composable
private fun ColumnScope.TagGroups(draft: RecipeDraft, ownTags: List<RecipeTag.Own>, onEvent: (RecipeEditorEvent) -> Unit) {
    @Composable
    fun Chip(tag: RecipeTag, testTag: String) =
        TagChip(tagName(tag), tag.id in draft.tagIds, { onEvent(RecipeEditorEvent.ChangeTag(tag.id, it)) }, Modifier.testTag(testTag), tag.icon)

    // The user's own first, since those are few and below the others they would be hard to find.
    if (ownTags.isNotEmpty() || draft.newTags.isNotEmpty()) {
        TagGroupChips(stringResource(Res.string.tag_group_own)) {
            ownTags.forEachIndexed { index, tag -> Chip(tag, "tag_own_$index") }
            draft.newTags.forEachIndexed { index, name ->
                TagChip(name, name !in draft.leftOutTags, { onEvent(RecipeEditorEvent.ChangeNewTag(name, it)) }, Modifier.testTag("tag_new_$index"))
            }
        }
    }
    for ((group, tags) in BuiltInTag.entries.groupBy { it.group }) {
        TagGroupChips(tagGroupName(group)) {
            for (tag in tags) Chip(RecipeTag.BuiltIn(tag), "tag_${tag.key}")
        }
    }
}

@Composable
private fun TagGroupChips(title: String, chips: @Composable () -> Unit) {
    Text(title, Modifier.padding(top = 12.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
}

@PreviewLightDark
@Composable
private fun TagsCardPreview() {
    val draft = RecipeDraft(tagIds = setOf("dinner", "one_pot", "own"), newTags = listOf("For work"))
    val own = listOf(RecipeTag.Own("own", "Grandma’s"))
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TagsCard(RecipeDraft(), emptyList(), {})
            TagsCard(draft, own, {})
            TagsCard(RecipeDraft(suggestedTagIds = setOf("own", "italian"), tagCheckMethod = TagCheckMethod.AI), own, {})
            TagsCard(RecipeDraft(isCheckingTags = true, suggestedTagIds = setOf("own"), tagCheckMethod = TagCheckMethod.AI), own, {})
            TagsCard(RecipeDraft(tagCheckMethod = TagCheckMethod.NAMES), own, {})
            TagsCard(draft.copy(openEntryId = RecipeDraft.TAGS_ID), own, {})
        }
    }
}
