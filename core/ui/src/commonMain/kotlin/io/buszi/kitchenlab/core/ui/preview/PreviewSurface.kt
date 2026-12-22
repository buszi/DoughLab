package io.buszi.kitchenlab.core.ui.preview

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.ui.theme.KitchenLabTheme

/** Theme and background for `@Preview` functions. Follows the preview's light or dark mode. */
@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    KitchenLabTheme {
        Surface(content = content)
    }
}
