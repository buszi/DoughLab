package io.buszi.kitchenlab.core.model.plan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

class BakedAtTest {

    private val planned = Instant.parse("2026-12-26T18:00:00Z")
    private val bake = SavedPlanSummary("1", "teglia", "Sunday", planned, "{}", ingredientCount = 0, checkedCount = 0)

    @Test
    fun isThePlannedTimeUnlessItWasFinishedEarlier() {
        assertEquals(planned, bake.copy(finishedAt = planned + 3.days).bakedAt)
        assertEquals(planned - 1.days, bake.copy(finishedAt = planned - 1.days).bakedAt)
    }

    @Test
    fun isMissingUntilItIsFinished() = assertNull(bake.bakedAt)
}
