package io.buszi.doughlab

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.buszi.doughlab.core.ui.testing.exposeTestTags
import io.buszi.doughlab.core.ui.theme.DoughLabTheme
import io.buszi.doughlab.navigation.AppNavigation
import io.buszi.doughlab.navigation.PlanRequest
import kotlinx.coroutines.flow.Flow

/** @param planRequests saved plans to open, each emitted once. */
@Composable
fun App(planRequests: Flow<PlanRequest>) {
    DoughLabTheme {
        Surface(Modifier.fillMaxSize().exposeTestTags()) {
            AppNavigation(planRequests)
        }
    }
}
