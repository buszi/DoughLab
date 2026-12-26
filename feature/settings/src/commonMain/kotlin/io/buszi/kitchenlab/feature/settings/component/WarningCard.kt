package io.buszi.kitchenlab.feature.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing

/** Says what is wrong and what to do about it. @param action a button below the text. */
@Composable
internal fun WarningCard(text: String, modifier: Modifier = Modifier, action: @Composable ColumnScope.() -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), MaterialTheme.shapes.large, colors.errorContainer, colors.onErrorContainer) {
        Column(Modifier.padding(Spacing.cardPadding)) {
            Text(text, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium)
            action()
        }
    }
}

@PreviewLightDark
@Composable
private fun WarningCardPreview() {
    PreviewSurface {
        Column {
            WarningCard("The server has stopped making copies.")
            WarningCard("The server can’t be reached.") { TextButton({}) { Text("Try again") } }
        }
    }
}
