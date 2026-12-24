package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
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
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.component.TagChip
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_tag
import io.buszi.kitchenlab.feature.recipes.resources.preview_new_tags
import io.buszi.kitchenlab.feature.recipes.resources.preview_new_tags_hint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Lets the user choose which pasted tags that they don't have yet become their own. */
@Composable
internal fun NewTagsCard(names: List<String>, leftOut: Set<String>, onChange: (name: String, isChosen: Boolean) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("new_tags_card"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(Res.drawable.ic_tag), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(Res.string.preview_new_tags), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            }
            Text(stringResource(Res.string.preview_new_tags_hint), style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                names.forEachIndexed { index, name ->
                    TagChip(name, name !in leftOut, { onChange(name, it) }, Modifier.testTag("preview_new_tag_$index"), Res.drawable.ic_tag)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun NewTagsCardPreview() {
    PreviewSurface { NewTagsCard(listOf("For work", "Autumn"), setOf("Autumn"), { _, _ -> }, Modifier.padding(16.dp)) }
}
