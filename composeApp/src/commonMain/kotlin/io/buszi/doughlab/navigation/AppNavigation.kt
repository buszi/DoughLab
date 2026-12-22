package io.buszi.doughlab.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.buszi.doughlab.feature.home.HomeRoute
import io.buszi.doughlab.feature.home.homeEntries
import io.buszi.doughlab.feature.home.homeRoutes
import io.buszi.doughlab.feature.pizza.pizzaEntries
import io.buszi.doughlab.feature.pizza.pizzaRoutes
import kotlinx.serialization.modules.plus

internal val appRoutes = homeRoutes + pizzaRoutes

private val savedStateConfiguration = SavedStateConfiguration { serializersModule = appRoutes }

/** Owns the back stack. For multiple panes, pass `sceneStrategies` here and add metadata to entries. */
@Composable
internal fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(savedStateConfiguration, HomeRoute)

    // Quick double taps must neither open a screen twice nor remove the last one.
    fun open(route: NavKey) {
        if (backStack.last() != route) backStack.add(route)
    }
    // Going back from a saved plan leads home, not to a calculator that would save it again.
    fun replaceCurrent(route: NavKey) {
        backStack[backStack.lastIndex] = route
    }
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = ::goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            homeEntries(onOpen = ::open)
            pizzaEntries(onBack = ::goBack, onPlanSaved = ::replaceCurrent)
        },
    )
}
