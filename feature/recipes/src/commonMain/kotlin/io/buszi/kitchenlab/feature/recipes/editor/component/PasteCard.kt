package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_paste
import io.buszi.kitchenlab.feature.recipes.resources.paste_button
import io.buszi.kitchenlab.feature.recipes.resources.paste_hint
import io.buszi.kitchenlab.feature.recipes.resources.paste_no_recipe
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Waits while the user copies a recipe in another app.
 *
 * @param hasFailed whether there was no recipe in what they last pasted.
 */
@Composable
internal fun PasteCard(hasFailed: Boolean, onPaste: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(Res.string.paste_hint), style = MaterialTheme.typography.bodyLarge)
            if (hasFailed) {
                Text(
                    text = stringResource(Res.string.paste_no_recipe),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("error_paste"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(onPaste, Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_paste_recipe")) {
                Icon(painterResource(Res.drawable.ic_paste), contentDescription = null)
                Text(stringResource(Res.string.paste_button), Modifier.padding(start = 8.dp))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PasteCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PasteCard(hasFailed = false, {})
            PasteCard(hasFailed = true, {})
        }
    }
}
