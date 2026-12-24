package io.buszi.kitchenlab.navigation

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey

/**
 * Moves between screens. Each section has a back stack of its own, so it stays where it was while the other is open.
 *
 * @param backStacks one for each section, starting with its root.
 */
internal class AppNavigator(section: MutableState<AppSection>, private val backStacks: Map<AppSection, MutableList<NavKey>>) {

    var section: AppSection by section
        private set

    private val backStack get() = backStacks.getValue(section)

    val current: NavKey get() = backStack.last()

    val isAtRoot: Boolean get() = backStack.size == 1

    fun switchTo(section: AppSection) {
        this.section = section
    }

    /** Quick double taps must neither open a screen twice nor, in [goBack], remove the last one. */
    fun open(route: NavKey) {
        if (backStack.last() != route) backStack.add(route)
    }

    /**
     * Going back from a saved plan leads home, not to a calculator that would save it again. The same goes for a
     * bake and its plan.
     */
    fun replaceCurrent(route: NavKey) {
        backStack[backStack.lastIndex] = route
    }

    /** From the root of another section, back leads to the first one, and only from there out of the app. */
    fun goBack() {
        if (isAtRoot) section = AppSection.HOME else backStack.removeAt(backStack.lastIndex)
    }

    /** Opens a screen from outside the app, on top of nothing but the root of its section. */
    fun openFromRoot(section: AppSection, route: NavKey) {
        this.section = section
        while (!isAtRoot) backStack.removeAt(backStack.lastIndex)
        backStack.add(route)
    }

    /** Opens screens from outside the app, the last one on top. What was open stays below, such as a recipe being edited. */
    fun openOnTop(section: AppSection, routes: List<NavKey>) {
        if (current == routes.last()) return
        this.section = section
        if (current == routes.last()) return
        // A screen can be in a back stack only once.
        backStack.removeAll(routes)
        backStack.addAll(routes)
    }
}
