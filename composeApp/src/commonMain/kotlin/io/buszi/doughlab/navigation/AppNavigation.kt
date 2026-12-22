package io.buszi.doughlab.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.buszi.doughlab.core.model.planner.PlannerRegistry
import io.buszi.doughlab.feature.focaccia.focacciaEntries
import io.buszi.doughlab.feature.focaccia.focacciaRoutes
import io.buszi.doughlab.feature.home.HomeRoute
import io.buszi.doughlab.feature.home.homeEntries
import io.buszi.doughlab.feature.home.homeRoutes
import io.buszi.doughlab.feature.pizza.pizzaEntries
import io.buszi.doughlab.feature.pizza.pizzaRoutes
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.modules.plus
import org.koin.compose.koinInject

internal val appRoutes = homeRoutes + pizzaRoutes + focacciaRoutes

private val savedStateConfiguration = SavedStateConfiguration { serializersModule = appRoutes }

/** Owns the back stack. For multiple panes, pass `sceneStrategies` here and add metadata to entries. */
@Composable
internal fun AppNavigation(
    planRequests: Flow<PlanRequest>,
    modifier: Modifier = Modifier,
    plannerRegistry: PlannerRegistry = koinInject(),
) {
    val backStack = rememberNavBackStack(savedStateConfiguration, HomeRoute)

    // Quick double taps must neither open a screen twice nor remove the last one.
    fun open(route: NavKey) {
        if (backStack.last() != route) backStack.add(route)
    }
    // Going back from a saved plan leads home, not to a calculator that would save it again. The same goes for a bake and its plan.
    fun replaceCurrent(route: NavKey) {
        backStack[backStack.lastIndex] = route
    }
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    LaunchedEffect(planRequests) {
        planRequests.collect { request ->
            val planner = plannerRegistry.planners.find { it.id == request.plannerId } ?: return@collect
            while (backStack.size > 1) goBack()
            backStack.add(planner.planRoute(request.planId, showTimeline = true))
        }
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
            pizzaEntries(onBack = ::goBack, onReplace = ::replaceCurrent)
            focacciaEntries(onBack = ::goBack, onReplace = ::replaceCurrent)
        },
    )
}
