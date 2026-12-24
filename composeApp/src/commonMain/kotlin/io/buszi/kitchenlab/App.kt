package io.buszi.kitchenlab

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.KitchenLabTheme
import io.buszi.kitchenlab.navigation.AppNavigation
import io.buszi.kitchenlab.navigation.OpenRequest
import kotlinx.coroutines.flow.Flow

/**
 * @param openRequests screens to open, each emitted once.
 * @param sharedTexts recipes shared from other apps, each emitted once.
 */
@Composable
fun App(openRequests: Flow<OpenRequest>, sharedTexts: Flow<String>) {
    KitchenLabTheme {
        Surface(Modifier.fillMaxSize().exposeTestTags()) {
            AppNavigation(openRequests, sharedTexts)
        }
    }
}
