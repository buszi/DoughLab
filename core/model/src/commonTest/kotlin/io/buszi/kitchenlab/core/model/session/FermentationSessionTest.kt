package io.buszi.kitchenlab.core.model.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class FermentationSessionTest {

    private val start = Instant.parse("2026-12-22T18:00:00Z")
    private val mix = SessionStep("mix", start)
    private val fridge = SessionStep("fridge", start + 2.hours, temperatureCelsius = 4.0)
    private val bake = SessionStep("bake", start + 24.hours)
    private val session = FermentationSession("1", "pizza", "Friday", listOf(mix, fridge, bake))

    @Test
    fun waitsForTheFirstStep() {
        assertEquals(SessionStage(step = null, endsAt = start), session.stageAt(start - 1.seconds))
    }

    @Test
    fun changesStageExactlyWhenAStepStarts() {
        assertEquals(SessionStage(mix, endsAt = fridge.startAt), session.stageAt(start))
        assertEquals(SessionStage(mix, endsAt = fridge.startAt), session.stageAt(fridge.startAt - 1.seconds))
        assertEquals(SessionStage(fridge, endsAt = bake.startAt), session.stageAt(fridge.startAt))
    }

    @Test
    fun isOverWhenBakingStarts() {
        assertEquals(bake.startAt, session.endsAt)
        assertNull(session.stageAt(bake.startAt))
    }

    @Test
    fun needsSteps() {
        assertFailsWith<IllegalArgumentException> { session.copy(steps = emptyList()) }
    }
}
