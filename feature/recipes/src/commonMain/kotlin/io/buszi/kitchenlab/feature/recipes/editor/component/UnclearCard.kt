package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.layout.Arrangement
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
import io.buszi.kitchenlab.core.ui.component.ShapeIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.feature.recipes.look.colors
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.ic_problem
import io.buszi.kitchenlab.feature.recipes.resources.paste_show_unclear
import io.buszi.kitchenlab.feature.recipes.resources.paste_unclear
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** Says how many pasted lines the user should still check, and leads to them one by one. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun UnclearCard(count: Int, onShow: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ShapeIcon(painterResource(Res.drawable.ic_problem), colors.tertiary, colors.onTertiary, size = 40.dp)
            Text(
                text = pluralStringResource(Res.plurals.paste_unclear, count, count),
                modifier = Modifier.weight(1f).testTag("unclear_count"),
                style = MaterialTheme.typography.titleSmall,
            )
            Button(
                onClick = onShow,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = Spacing.minTouchTarget).testTag("btn_show_unclear"),
                colors = ButtonDefaults.buttonColors(colors.tertiary, colors.onTertiary),
            ) {
                Text(stringResource(Res.string.paste_show_unclear))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun UnclearCardPreview() {
    PreviewSurface { UnclearCard(3, {}, Modifier.padding(16.dp)) }
}
