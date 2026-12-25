package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/** The picture of a recipe or plan on top of its header card, as wide as the card, which clips its corners. Decorative. */
@Composable
fun HeaderPhoto(path: String, modifier: Modifier = Modifier) =
    PhotoImage(path, contentDescription = null, modifier.fillMaxWidth().aspectRatio(16f / 9).testTag("header_photo"))

@PreviewLightDark
@Composable
private fun HeaderPhotoPreview() {
    PreviewSurface {
        Surface(Modifier.padding(16.dp), MaterialTheme.shapes.extraLarge, MaterialTheme.colorScheme.primaryContainer) {
            Column {
                HeaderPhoto("")
                Text("Barley with squash", Modifier.padding(20.dp), style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
