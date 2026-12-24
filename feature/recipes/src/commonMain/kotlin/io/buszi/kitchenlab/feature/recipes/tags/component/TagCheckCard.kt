package io.buszi.kitchenlab.feature.recipes.tags.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.ProgressWave
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.dialog_cancel
import io.buszi.kitchenlab.core.ui.resources.ic_sparkle
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.tag_check
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_names
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_partly
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_preparing
import io.buszi.kitchenlab.feature.recipes.resources.tag_check_progress
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * Starts a check of the recipes, or shows how far it has got.
 *
 * @param check null if none is running.
 * @param method of the last one, or null.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TagCheckCard(check: TagCheck?, method: TagCheckMethod?, onCheck: () -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
        Column(
            modifier = Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (check != null) CheckProgress(check, onCancel) else CheckAgain(method, onCheck)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CheckProgress(check: TagCheck, onCancel: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().testTag("tag_check_progress")) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ShapeIcon(painterResource(CoreRes.drawable.ic_sparkle), colors.tertiary, colors.onTertiary, size = 40.dp)
            Text(
                text = if (check.isPreparing) {
                    stringResource(Res.string.tag_check_preparing)
                } else {
                    stringResource(Res.string.tag_check_progress, check.likelihoods.size, check.recipeCount)
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.tabular(),
            )
            TextButton(
                onClick = onCancel,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_cancel_check"),
                colors = ButtonDefaults.textButtonColors(contentColor = colors.onTertiaryContainer),
            ) {
                Text(stringResource(CoreRes.string.dialog_cancel))
            }
        }
        ProgressWave(
            progress = if (check.isPreparing || check.recipeCount == 0) 0f else check.likelihoods.size.toFloat() / check.recipeCount,
            color = colors.tertiary,
            trackColor = colors.tertiary.copy(alpha = 0.24f),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CheckAgain(method: TagCheckMethod?, onCheck: () -> Unit) {
    val note = when (method) {
        TagCheckMethod.NAMES -> Res.string.tag_check_names
        TagCheckMethod.PARTLY_AI -> Res.string.tag_check_partly
        TagCheckMethod.AI, null -> null
    }
    if (note != null) Text(stringResource(note), Modifier.testTag("tag_check_note"), style = MaterialTheme.typography.bodyMedium)
    Button(
        onClick = onCheck,
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_check_recipes"),
        colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary),
    ) {
        ButtonIcon(CoreRes.drawable.ic_sparkle)
        Text(stringResource(Res.string.tag_check))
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
