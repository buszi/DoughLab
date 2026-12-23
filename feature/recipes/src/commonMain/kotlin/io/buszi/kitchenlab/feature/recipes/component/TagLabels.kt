package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.database.repository.RecipeTag
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.feature.recipes.format.tagName

/**
 * The tags of a recipe, only for reading.
 *
 * @param testTag built-in tags are tagged `<testTag>_<key>` and the user's own `<testTag>_own_<number>`, counting from 0.
 */
@Composable
internal fun TagLabels(tags: List<RecipeTag>, testTag: String, modifier: Modifier = Modifier) {
    val (builtIn, own) = tags.partition { it is RecipeTag.BuiltIn }
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (tag in builtIn) TagLabel(tagName(tag), "${testTag}_${tag.id}")
        own.forEachIndexed { index, tag -> TagLabel(tagName(tag), "${testTag}_own_$index") }
    }
}

@Composable
private fun TagLabel(name: String, testTag: String) {
    Text(
        text = name,
        modifier = Modifier
            .testTag(testTag)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, PillShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** For previews. */
internal val sampleTags = listOf(RecipeTag.BuiltIn(BuiltInTag.DINNER), RecipeTag.BuiltIn(BuiltInTag.RICE_AND_GROATS), RecipeTag.Own("1", "For work"))

@PreviewLightDark
@Composable
private fun TagLabelsPreview() {
    PreviewSurface { TagLabels(sampleTags, "a", Modifier.padding(16.dp)) }
}
