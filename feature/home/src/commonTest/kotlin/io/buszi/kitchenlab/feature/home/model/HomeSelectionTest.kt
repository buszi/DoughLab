package io.buszi.kitchenlab.feature.home.model

import kotlin.test.Test
import kotlin.test.assertEquals

class HomeSelectionTest {

    private val baking = HomeSelection().follow(planIds = setOf("plan"), bakeIds = setOf("bake"))

    @Test
    fun leavesBakingOnceTheLastBakeIsOver() {
        assertEquals(HomeTab.BAKING, baking.tab)
        assertEquals(HomeTab.PLANS, baking.follow(setOf("plan"), emptySet()).tab)
        assertEquals(HomeTab.CREATE, baking.copy(tab = HomeTab.CREATE).follow(setOf("plan"), emptySet()).tab)
    }

    @Test
    fun noticesWhatWasAddedElsewhere() {
        val creating = baking.copy(tab = HomeTab.CREATE)
        assertEquals(HomeTab.PLANS, creating.follow(setOf("plan", "new"), setOf("bake")).tab)
        assertEquals(HomeTab.BAKING, creating.follow(setOf("plan"), setOf("bake", "new")).tab)
    }

    @Test
    fun staysOnTheChosenTabWhenNothingIsNew() {
        for (tab in HomeTab.entries) assertEquals(tab, baking.copy(tab = tab).follow(setOf("plan"), setOf("bake")).tab)
        val chosen = HomeSelection().follow(setOf("plan"), emptySet()).copy(tab = HomeTab.BAKING)
        assertEquals(HomeTab.BAKING, chosen.follow(setOf("plan"), emptySet()).tab)
    }
}
