package io.buszi.kitchenlab.core.math.timeline

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Instant

class PrepTimelineGeneratorTest {

    private val bakeAt = Instant.parse("2026-12-26T18:00:00Z")

    @Test
    fun countsBackFromTheBake() {
        val timeline = PrepTimelineGenerator.generate(
            stages = listOf(TimelineStage("mix", 30), TimelineStage("rest", 24 * 60, 4.0), TimelineStage("proof", 90)),
            bakeTitleKey = "bake",
            bakeAt = bakeAt,
        )

        assertEquals(
            listOf(
                "mix" to "2026-12-25T16:00:00Z",
                "rest" to "2026-12-25T16:30:00Z",
                "proof" to "2026-12-26T16:30:00Z",
                "bake" to "2026-12-26T18:00:00Z",
            ),
            timeline.steps.map { it.titleKey to timeline.startOf(it).toString() },
        )
        assertEquals(listOf(0, 1, 2, 3), timeline.steps.map { it.order })
        assertEquals(4.0, timeline.steps[1].temperatureCelsius)
        assertNull(timeline.steps.last().durationMinutes)
        assertEquals(bakeAt, timeline.bakeAt)
    }

    @Test
    fun withoutStagesOnlyTheBakeRemains() {
        val timeline = PrepTimelineGenerator.generate(emptyList(), "bake", bakeAt)

        assertEquals(listOf("bake"), timeline.steps.map { it.titleKey })
        assertEquals(bakeAt, timeline.startAt)
    }

    @Test
    fun rejectsStagesWithoutDuration() {
        assertFailsWith<IllegalArgumentException> { TimelineStage("mix", 0) }
    }
}
