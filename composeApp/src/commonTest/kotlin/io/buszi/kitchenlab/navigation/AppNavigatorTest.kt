package io.buszi.kitchenlab.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppNavigatorTest {

    private data class Screen(val name: String) : NavKey

    private val stacks = AppSection.entries.associateWith { mutableListOf(it.root) }
    private val navigator = AppNavigator(mutableStateOf(AppSection.DOUGH), stacks)

    private fun stack(section: AppSection): List<NavKey> = stacks.getValue(section)

    @Test
    fun eachSectionKeepsItsPlace() {
        navigator.open(Screen("calculator"))
        navigator.switchTo(AppSection.RECIPES)
        assertTrue(navigator.isAtRoot)
        navigator.open(Screen("recipe"))
        navigator.switchTo(AppSection.DOUGH)

        assertFalse(navigator.isAtRoot)
        assertEquals(listOf(AppSection.DOUGH.root, Screen("calculator")), stack(AppSection.DOUGH))
        assertEquals(listOf(AppSection.RECIPES.root, Screen("recipe")), stack(AppSection.RECIPES))
    }

    @Test
    fun backLeavesTheSectionOnlyFromItsRoot() {
        navigator.switchTo(AppSection.RECIPES)
        navigator.open(Screen("recipe"))
        navigator.goBack()
        assertEquals(AppSection.RECIPES, navigator.section)
        navigator.goBack()
        assertEquals(AppSection.HOME, navigator.section)
        navigator.goBack()
        assertEquals(listOf(AppSection.HOME.root), stack(AppSection.HOME))
    }

    @Test
    fun doubleTapsOpenAScreenOnce() {
        repeat(2) { navigator.open(Screen("calculator")) }
        navigator.replaceCurrent(Screen("plan"))
        assertEquals(listOf(AppSection.DOUGH.root, Screen("plan")), stack(AppSection.DOUGH))
    }

    @Test
    fun openingOnTopKeepsWhatWasOpen() {
        val cooking = listOf(Screen("planned"), Screen("cooking"))
        navigator.switchTo(AppSection.RECIPES)
        cooking.forEach(navigator::open)
        navigator.open(Screen("editor"))
        navigator.switchTo(AppSection.HOME)

        repeat(2) { navigator.openOnTop(AppSection.RECIPES, cooking) }
        assertEquals(AppSection.RECIPES, navigator.section)
        assertEquals(listOf(AppSection.RECIPES.root, Screen("editor")) + cooking, stack(AppSection.RECIPES))
    }

    @Test
    fun openingOnTopStaysWhereTheScreenIsAlreadyShown() {
        navigator.open(Screen("cooking"))
        navigator.openOnTop(AppSection.RECIPES, listOf(Screen("planned"), Screen("cooking")))
        assertEquals(AppSection.DOUGH, navigator.section)
    }

    @Test
    fun openingFromOutsideSwitchesTheSection() {
        navigator.open(Screen("calculator"))
        navigator.switchTo(AppSection.RECIPES)
        navigator.open(Screen("recipe"))
        navigator.openFromRoot(AppSection.DOUGH, Screen("plan"))

        assertEquals(AppSection.DOUGH, navigator.section)
        assertEquals(listOf(AppSection.DOUGH.root, Screen("plan")), stack(AppSection.DOUGH))
        assertEquals(listOf(AppSection.RECIPES.root, Screen("recipe")), stack(AppSection.RECIPES))
    }
}
