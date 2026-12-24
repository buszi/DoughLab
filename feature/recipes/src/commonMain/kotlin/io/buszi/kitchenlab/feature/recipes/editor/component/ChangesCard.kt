package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.imported.ImportedLine
import io.buszi.kitchenlab.core.recipe.imported.RecipeChanges
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.editor.model.RecipeRevision
import io.buszi.kitchenlab.feature.recipes.format.tagName
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.changes_added
import io.buszi.kitchenlab.feature.recipes.resources.changes_changed
import io.buszi.kitchenlab.feature.recipes.resources.changes_description
import io.buszi.kitchenlab.feature.recipes.resources.changes_none
import io.buszi.kitchenlab.feature.recipes.resources.changes_none_hint
import io.buszi.kitchenlab.feature.recipes.resources.changes_order
import io.buszi.kitchenlab.feature.recipes.resources.changes_removed
import io.buszi.kitchenlab.feature.recipes.resources.changes_tags_added
import io.buszi.kitchenlab.feature.recipes.resources.changes_tags_removed
import io.buszi.kitchenlab.feature.recipes.resources.changes_title
import io.buszi.kitchenlab.feature.recipes.resources.editor_title
import io.buszi.kitchenlab.feature.recipes.resources.preview_main
import io.buszi.kitchenlab.feature.recipes.resources.preview_servings
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Sums up what is different in a recipe changed by Gemini. The lines below it are marked one by one. */
@Composable
internal fun ChangesCard(revision: RecipeRevision, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().testTag("changes_card"),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(painterResource(CoreRes.drawable.ic_edit), colors.secondary, colors.onSecondary)
                Text(
                    text = stringResource(if (revision.isEmpty) Res.string.changes_none else Res.string.changes_title),
                    modifier = Modifier.weight(1f).semantics { heading() }.testTag("changes_title"),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for ((testTag, text) in summary(revision)) Text(text, Modifier.testTag(testTag), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** Test tags with what to say. */
@Composable
private fun summary(revision: RecipeRevision): List<Pair<String, String>> {
    val changes = revision.changes
    if (revision.isEmpty) return listOf("changes_none" to stringResource(Res.string.changes_none_hint))
    val basics = listOfNotNull(
        changes.oldTitle?.let { stringResource(Res.string.editor_title) },
        changes.oldServings?.let { stringResource(Res.string.preview_servings) },
        changes.oldDescription?.let { stringResource(Res.string.changes_description) },
        changes.oldMainIngredient?.let { stringResource(Res.string.preview_main) },
    )
    return buildList {
        if (basics.isNotEmpty()) add("changes_basics" to basics.joinToString())
        if (changes.changedLines.isNotEmpty()) add("changes_changed" to stringResource(Res.string.changes_changed, changes.changedLines.size))
        if (changes.addedLines.isNotEmpty()) add("changes_added" to stringResource(Res.string.changes_added, changes.addedLines.size))
        if (changes.removedCount > 0) add("changes_removed" to stringResource(Res.string.changes_removed, changes.removedCount))
        if (changes.isRearranged) add("changes_order" to stringResource(Res.string.changes_order))
        if (revision.addedTags.isNotEmpty()) add("changes_tags_added" to stringResource(Res.string.changes_tags_added, names(revision.addedTags)))
        if (revision.removedTags.isNotEmpty()) add("changes_tags_removed" to stringResource(Res.string.changes_tags_removed, names(revision.removedTags)))
    }
}

@Composable
private fun names(tags: List<RecipeTag>): String = tags.map { tagName(it) }.joinToString()

@PreviewLightDark
@Composable
private fun ChangesCardPreview() {
    val changes = RecipeChanges(oldTitle = "Barley with squash", addedLines = setOf(5, 6), changedLines = mapOf(7 to ImportedLine.Heading(1, "")), isRearranged = true)
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ChangesCard(RecipeRevision(changes, listOf(RecipeTag.BuiltIn(BuiltInTag.CHICKEN)), listOf(RecipeTag.BuiltIn(BuiltInTag.VEGETARIAN))))
            ChangesCard(RecipeRevision(RecipeChanges()))
        }
    }
}
