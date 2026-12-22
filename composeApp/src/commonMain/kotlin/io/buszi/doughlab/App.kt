package io.buszi.doughlab

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.buszi.doughlab.catalog.ComponentCatalog
import io.buszi.doughlab.core.ui.testing.exposeTestTags
import io.buszi.doughlab.core.ui.theme.DoughLabTheme

@Composable
fun App() {
    DoughLabTheme {
        Box(Modifier.exposeTestTags()) {
            ComponentCatalog()
        }
    }
}
