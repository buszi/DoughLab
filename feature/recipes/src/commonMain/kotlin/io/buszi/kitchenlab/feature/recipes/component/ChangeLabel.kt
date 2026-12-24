package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.ic_remove
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.change_added
import io.buszi.kitchenlab.feature.recipes.resources.change_before
import io.buszi.kitchenlab.feature.recipes.resources.change_changed
import io.buszi.kitchenlab.feature.recipes.resources.change_removed
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

internal enum class ChangeMark { ADDED, CHANGED, REMOVED }

/**
 * Says what happened to a line of a changed recipe.
 *
 * @param before what is different now, or null if there is nothing to compare.
 */
@Composable
internal fun ChangeLabel(mark: ChangeMark, testTag: String, modifier: Modifier = Modifier, before: String? = null) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (mark) {
            ChangeMark.ADDED -> StatusLabel(stringResource(Res.string.change_added), colors.secondaryContainer, colors.onSecondaryContainer, Modifier.testTag(testTag), CoreRes.drawable.ic_add)
            ChangeMark.CHANGED -> StatusLabel(stringResource(Res.string.change_changed), colors.tertiaryContainer, colors.onTertiaryContainer, Modifier.testTag(testTag), CoreRes.drawable.ic_edit)
            ChangeMark.REMOVED -> StatusLabel(stringResource(Res.string.change_removed), colors.errorContainer, colors.onErrorContainer, Modifier.testTag(testTag), CoreRes.drawable.ic_remove)
        }
        before?.let { BeforeText(it, "${testTag}_before") }
    }
}

@Composable
internal fun BeforeText(before: String, testTag: String, modifier: Modifier = Modifier) {
    Text(stringResource(Res.string.change_before, before), modifier.testTag(testTag), style = MaterialTheme.typography.bodyMedium.tabular())
}

@PreviewLightDark
@Composable
private fun ChangeLabelPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChangeLabel(ChangeMark.ADDED, "a")
            ChangeLabel(ChangeMark.CHANGED, "b", before = "2 tbsp")
            ChangeLabel(ChangeMark.REMOVED, "c")
        }
    }
}
