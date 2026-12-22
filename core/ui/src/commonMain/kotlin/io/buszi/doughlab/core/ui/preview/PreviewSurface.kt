package io.buszi.doughlab.core.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import io.buszi.doughlab.core.ui.theme.DoughLabTheme

/** Theme and background for `@Preview` functions. Follows the preview's light or dark mode. */
@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    DoughLabTheme {
        Surface(content = content)
    }
}
