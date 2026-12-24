package io.buszi.kitchenlab.feature.recipes.editor.component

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_paste
import io.buszi.kitchenlab.feature.recipes.resources.paste_button
import io.buszi.kitchenlab.feature.recipes.resources.paste_hint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Waits while the user copies a recipe in another app.
 *
 * @param hasFailed whether there was no recipe in what they last pasted.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PasteCard(hasFailed: Boolean, onPaste: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
        Column(Modifier.padding(Spacing.cardPadding)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ShapeIcon(painterResource(Res.drawable.ic_paste), colors.primary, colors.onPrimary, size = 56.dp)
                Text(stringResource(Res.string.paste_hint), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
            Unfold(hasFailed) { PasteError(Modifier.padding(top = 12.dp)) }
            Button(
                onClick = onPaste,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth().heightIn(min = 56.dp).testTag("btn_paste_recipe"),
            ) {
                ButtonIcon(Res.drawable.ic_paste)
                Text(stringResource(Res.string.paste_button))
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
