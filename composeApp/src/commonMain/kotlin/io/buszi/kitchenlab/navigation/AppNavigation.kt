package io.buszi.kitchenlab.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.feature.focaccia.focacciaEntries
import io.buszi.kitchenlab.feature.focaccia.focacciaRoutes
import io.buszi.kitchenlab.feature.dough.doughEntries
import io.buszi.kitchenlab.feature.dough.doughRoutes
import io.buszi.kitchenlab.feature.home.homeEntries
import io.buszi.kitchenlab.feature.home.homeRoutes
import io.buszi.kitchenlab.feature.pizza.pizzaEntries
import io.buszi.kitchenlab.feature.pizza.pizzaRoutes
import io.buszi.kitchenlab.feature.recipes.CookingRoute
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.RecipeEditorRoute
import io.buszi.kitchenlab.feature.recipes.SharedRecipeInbox
import io.buszi.kitchenlab.feature.recipes.recipesEntries
import io.buszi.kitchenlab.feature.recipes.recipesRoutes
import io.buszi.kitchenlab.feature.settings.SettingsRoute
import io.buszi.kitchenlab.feature.settings.SyncRoute
import io.buszi.kitchenlab.feature.settings.settingsEntries
import io.buszi.kitchenlab.feature.settings.settingsRoutes
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.modules.plus
import org.koin.compose.koinInject

internal val appRoutes = homeRoutes + doughRoutes + pizzaRoutes + focacciaRoutes + recipesRoutes + settingsRoutes

private val savedStateConfiguration = SavedStateConfiguration { serializersModule = appRoutes }

/**
 * Owns the back stacks and how screens follow each other. For multiple panes, pass `sceneStrategies` here and add metadata to entries.
 */
@Composable
internal fun AppNavigation(
    openRequests: Flow<OpenRequest>,
    sharedTexts: Flow<String>,
    modifier: Modifier = Modifier,
    plannerRegistry: PlannerRegistry = koinInject(),
    sharedRecipes: SharedRecipeInbox = koinInject(),
) {
    val section = rememberSaveable { mutableStateOf(AppSection.HOME) }
    val backStacks = AppSection.entries.associateWith { rememberNavBackStack(savedStateConfiguration, it.root) }
    val navigator = remember { AppNavigator(section, backStacks) }

    LaunchedEffect(openRequests) {
        openRequests.collect { request ->
            when (request) {
                is OpenRequest.Plan -> {
                    val planner = plannerRegistry.planners.find { it.id == request.plannerId } ?: return@collect
                    navigator.openFromRoot(AppSection.DOUGH, planner.planRoute(request.planId, showTimeline = true))
                }
                is OpenRequest.Cooking -> {
                    val id = request.plannedRecipeId
                    navigator.openOnTop(AppSection.RECIPES, listOf(PlannedRecipeRoute(id), CookingRoute(id)))
                }
            }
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

    val screens = entryProvider {
        homeEntries(
            onOpen = navigator::open,
            onOpenDough = { navigator.switchTo(AppSection.DOUGH) },
            onOpenRecipes = { navigator.switchTo(AppSection.RECIPES) },
            onOpenSettings = { navigator.open(SettingsRoute) },
            onOpenSync = { navigator.open(SyncRoute) },
            onBack = navigator::goBack,
        )
        doughEntries(onOpen = navigator::open, onBack = navigator::goBack)
        pizzaEntries(onOpen = navigator::open, onBack = navigator::goBack, onReplace = navigator::replaceCurrent)
        focacciaEntries(onOpen = navigator::open, onBack = navigator::goBack, onReplace = navigator::replaceCurrent)
        recipesEntries(onOpen = navigator::open, onBack = navigator::goBack, onReplace = navigator::replaceCurrent)
        settingsEntries(onOpen = navigator::open, onBack = navigator::goBack)
    }
    val motion = MaterialTheme.motionScheme
    val barInsets = ShortNavigationBarDefaults.windowInsets.asPaddingValues()
    var barHeight by remember { mutableStateOf(BAR_HEIGHT + barInsets.calculateBottomPadding()) }
    val density = LocalDensity.current
    val screenMotion = remember { ScreenMotion() }

    Box(modifier) {
        SharedTransitionLayout {
            // All stacks stay remembered, so that a section which isn't shown keeps the state of its screens.
            val entries = backStacks.mapValues { (section, backStack) ->
                rememberDecoratedNavEntries(
                    backStack = backStack,
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = { route ->
                        val screen = screens(route)
                        // The same plan can be open in two sections, and each needs a state and view models of its own.
                        NavEntry(route, "${section.name}/${screen.contentKey}", screen.metadata + section.asMetadata()) {
                            AppScreen(route, this@SharedTransitionLayout, screenMotion, bottomPadding = if (route == section.root) barHeight else 0.dp) { screen.Content() }
                        }
                    },
                )
            }
            NavDisplay(
                // The first section is always below another, because back leads to it.
                entries = setOf(AppSection.HOME, navigator.section).flatMap { entries.getValue(it) },
                onBack = navigator::goBack,
                transitionSpec = {
                    screenMotion.start(isGoingBack = false)
                    screenTransition(motion, isForward = true)
                },
                popTransitionSpec = {
                    screenMotion.start(isGoingBack = true)
                    screenTransition(motion, isForward = false)
                },
                predictivePopTransitionSpec = {
                    screenMotion.start(isGoingBack = true, isFollowingFinger = true)
                    draggedBackTransition()
                },
            )
        }
        // Above the screens, so that hiding it doesn't lay them out again in the middle of a transition.
        AnimatedVisibility(
            visible = navigator.isAtRoot,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(motion.defaultEffectsSpec()) { it },
            exit = slideOutVertically(motion.defaultEffectsSpec()) { it },
        ) {
            SectionBar(
                selected = navigator.section,
                onSelect = navigator::switchTo,
                modifier = Modifier.onSizeChanged { barHeight = with(density) { it.height.toDp() } },
            )
        }
    }
}

/** Until the bar is measured. It is higher only with very large text. */
private val BAR_HEIGHT = 64.dp
