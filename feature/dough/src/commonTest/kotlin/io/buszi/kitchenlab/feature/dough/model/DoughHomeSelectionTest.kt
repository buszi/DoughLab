package io.buszi.kitchenlab.feature.dough.model

import kotlin.test.Test
import kotlin.test.assertEquals

class DoughHomeSelectionTest {

    private val baking = DoughHomeSelection().follow(planIds = setOf("plan"), bakeIds = setOf("bake"))

    @Test
    fun leavesBakingOnceTheLastBakeIsOver() {
        assertEquals(DoughHomeTab.BAKING, baking.tab)
        assertEquals(DoughHomeTab.PLANS, baking.follow(setOf("plan"), emptySet()).tab)
        assertEquals(DoughHomeTab.CREATE, baking.copy(tab = DoughHomeTab.CREATE).follow(setOf("plan"), emptySet()).tab)
    }

    @Test
    fun noticesWhatWasAddedElsewhere() {
        val creating = baking.copy(tab = DoughHomeTab.CREATE)
        assertEquals(DoughHomeTab.PLANS, creating.follow(setOf("plan", "new"), setOf("bake")).tab)
        assertEquals(DoughHomeTab.BAKING, creating.follow(setOf("plan"), setOf("bake", "new")).tab)
    }

    @Test
    fun staysOnTheChosenTabWhenNothingIsNew() {
        for (tab in DoughHomeTab.entries) assertEquals(tab, baking.copy(tab = tab).follow(setOf("plan"), setOf("bake")).tab)
        val chosen = DoughHomeSelection().follow(setOf("plan"), emptySet()).copy(tab = DoughHomeTab.BAKING)
        assertEquals(DoughHomeTab.BAKING, chosen.follow(setOf("plan"), emptySet()).tab)
    }
}
