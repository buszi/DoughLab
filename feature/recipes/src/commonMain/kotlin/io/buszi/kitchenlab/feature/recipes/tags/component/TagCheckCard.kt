package io.buszi.kitchenlab.feature.recipes.tags.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ai.tagging.TagCheck
import io.buszi.kitchenlab.core.ai.tagging.TagCheckMethod
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.dialog_cancel
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.tag_check
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_names
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_partly
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_preparing
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_progress
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Starts a check of the recipes, or shows how far it has got.
 *
 * @param check null if none is running.
 * @param method of the last one, or null.
 */
@Composable
internal fun TagCheckCard(check: TagCheck?, method: TagCheckMethod?, onCheck: () -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    if (check != null) {
        Column(modifier.fillMaxWidth().testTag("tag_check_progress")) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text(
                    text = if (check.isPreparing) {
                        stringResource(Res.string.tag_check_preparing)
                    } else {
                        stringResource(Res.string.tag_check_progress, check.likelihoods.size, check.recipeCount)
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                )
                TextButton(onCancel, Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_cancel_check")) {
                    Text(stringResource(CoreRes.string.dialog_cancel))
                }
            }
            if (check.isPreparing) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            } else {
                LinearProgressIndicator({ check.likelihoods.size.toFloat() / check.recipeCount }, Modifier.fillMaxWidth())
            }
        }
        return
    }
    Column(modifier) {
        val note = when (method) {
            TagCheckMethod.NAMES -> Res.string.tag_check_names
            TagCheckMethod.PARTLY_AI -> Res.string.tag_check_partly
            TagCheckMethod.AI, null -> null
        }
        if (note != null) {
            Text(
                text = stringResource(note),
                modifier = Modifier.testTag("tag_check_note"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onCheck, Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_check_recipes")) {
            Text(stringResource(Res.string.tag_check))
        }
    }
}

@PreviewLightDark
@Composable
private fun TagCheckCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TagCheckCard(TagCheck(8, isPreparing = true), null, {}, {})
            TagCheckCard(TagCheck(8, mapOf("1" to 1f, "2" to 0f)), null, {}, {})
            TagCheckCard(null, TagCheckMethod.NAMES, {}, {})
            TagCheckCard(null, null, {}, {})
        }
    }
}
