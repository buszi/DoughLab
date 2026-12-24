package io.buszi.kitchenlab.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.feature.focaccia.focacciaEntries
import io.buszi.kitchenlab.feature.focaccia.focacciaRoutes
import io.buszi.kitchenlab.feature.home.homeEntries
import io.buszi.kitchenlab.feature.home.homeRoutes
import io.buszi.kitchenlab.feature.pizza.pizzaEntries
import io.buszi.kitchenlab.feature.pizza.pizzaRoutes
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.SharedRecipeInbox
import io.buszi.kitchenlab.feature.recipes.recipesEntries
import io.buszi.kitchenlab.feature.recipes.recipesRoutes
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.modules.plus
import org.koin.compose.koinInject

internal val appRoutes = homeRoutes + pizzaRoutes + focacciaRoutes + recipesRoutes

private val savedStateConfiguration = SavedStateConfiguration { serializersModule = appRoutes }

/** Owns the back stacks. For multiple panes, pass `sceneStrategies` here and add metadata to entries. */
@Composable
internal fun AppNavigation(
    planRequests: Flow<PlanRequest>,
    sharedTexts: Flow<String>,
    modifier: Modifier = Modifier,
    plannerRegistry: PlannerRegistry = koinInject(),
    sharedRecipes: SharedRecipeInbox = koinInject(),
) {
    val section = rememberSaveable { mutableStateOf(AppSection.DOUGH) }
    val backStacks = AppSection.entries.associateWith { rememberNavBackStack(savedStateConfiguration, it.root) }
    val navigator = remember { AppNavigator(section, backStacks) }

    LaunchedEffect(planRequests) {
        planRequests.collect { request ->
            val planner = plannerRegistry.planners.find { it.id == request.plannerId } ?: return@collect
            navigator.openFromRoot(AppSection.DOUGH, planner.planRoute(request.planId, showTimeline = true))
        }
    }

    LaunchedEffect(sharedTexts) {
        sharedTexts.collect { text ->
            sharedRecipes.put(text)
            navigator.switchTo(AppSection.RECIPES)
            // An open editor takes it, or asks for another one if it is in use.
            if (navigator.current !is RecipeEditorRoute) navigator.open(RecipeEditorRoute.forShared())
        }
    }

    val entryProvider = entryProvider {
        homeEntries(onOpen = navigator::open, onBack = navigator::goBack)
        pizzaEntries(onOpen = navigator::open, onBack = navigator::goBack, onReplace = navigator::replaceCurrent)
        focacciaEntries(onOpen = navigator::open, onBack = navigator::goBack, onReplace = navigator::replaceCurrent)
        recipesEntries(onOpen = navigator::open, onBack = navigator::goBack, onReplace = navigator::replaceCurrent)
    }
    // Both stacks stay remembered, so that a section which isn't shown keeps the state of its screens.
    val entries = backStacks.mapValues { (_, backStack) ->
        rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider,
        )
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            AnimatedVisibility(navigator.isAtRoot, enter = expandVertically(), exit = shrinkVertically()) {
                SectionBar(navigator.section, onSelect = navigator::switchTo)
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        NavDisplay(
            // The first section is always below the other, because back leads to it.
            entries = setOf(AppSection.DOUGH, navigator.section).flatMap { entries.getValue(it) },
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            onBack = navigator::goBack,
        )
    }
}
