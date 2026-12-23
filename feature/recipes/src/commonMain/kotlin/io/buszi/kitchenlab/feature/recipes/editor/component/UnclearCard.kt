package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.paste_show_unclear
import io.buszi.kitchenlab.feature.recipes.resources.paste_unclear
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Says how many pasted lines the user should still check, and leads to them one by one. */
@Composable
internal fun UnclearCard(count: Int, onShow: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    ) {
        Row(Modifier.padding(start = Spacing.cardPadding, top = 8.dp, end = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pluralStringResource(Res.plurals.paste_unclear, count, count),
                modifier = Modifier.weight(1f).testTag("unclear_count"),
                style = MaterialTheme.typography.bodyLarge,
            )
            TextButton(onShow, Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_show_unclear")) {
                Text(stringResource(Res.string.paste_show_unclear), color = MaterialTheme.colorScheme.onTertiaryContainer)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UnclearCardPreview() {
    PreviewSurface { UnclearCard(3, {}, Modifier.padding(16.dp)) }
}
