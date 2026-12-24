package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.editor_wont_scale
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WontScaleLabel(modifier: Modifier = Modifier) {
    StatusLabel(
        text = stringResource(Res.string.editor_wont_scale),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = modifier.testTag("label_wont_scale"),
    )
}

@PreviewLightDark
@Composable
private fun WontScaleLabelPreview() {
    PreviewSurface { WontScaleLabel(Modifier.padding(16.dp)) }
}
