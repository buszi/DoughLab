package io.buszi.doughlab.core.pizza.config

import io.buszi.doughlab.core.math.pan.RectangularPan
import io.buszi.doughlab.core.math.pan.RoundPan
import io.buszi.doughlab.core.model.time.TimeCalculator
import io.buszi.doughlab.core.pizza.dough.PrefermentMode
import io.buszi.doughlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.doughlab.core.pizza.teglia.TegliaInput
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant

class PizzaConfigTest {

    /** The text saved plans already hold. If this fails, they no longer load. */
    @Test
    fun readsStoredPlans() {
        val biga = """{"style":"NAPOLETANA","napoletana":{"ballCount":6,"prefermentMode":"BIGA"},"bakeAt":"2026-12-25T18:00:00Z"}"""
        assertEquals(
            PizzaConfig(
                style = PizzaStyle.NAPOLETANA,
                napoletana = NapoletanaInput(ballCount = 6, prefermentMode = PrefermentMode.BIGA),
                bakeAt = Instant.parse("2026-12-25T18:00:00Z"),
            ),
            PizzaConfig.fromJson(biga),
        )
        val pans = """{"type":"rectangular","lengthCm":40.0,"widthCm":30.0},{"type":"round","diameterCm":32.0}"""
        assertEquals(
            PizzaConfig(PizzaStyle.TEGLIA, teglia = TegliaInput(pans = listOf(RectangularPan(40.0, 30.0), RoundPan(32.0)))),
            PizzaConfig.fromJson("""{"style":"TEGLIA","teglia":{"pans":[$pans]}}"""),
        )
    }

    @Test
    fun refusesDamagedOrOutOfRangeText() {
        assertNull(PizzaConfig.fromJson("{"))
        assertNull(PizzaConfig.fromJson("""{"style":"NAPOLETANA","napoletana":{"ballCount":99}}"""))
    }

    @Test
    fun suggestsTheFirstDinnerThatLeavesTimeToPrepare() {
        val calculator = TimeCalculator(
            clock = object : Clock { override fun now() = Instant.parse("2026-12-22T18:30:00Z") },
            timeZoneProvider = { TimeZone.UTC },
        )
        assertEquals(Instant.parse("2026-12-23T19:00:00Z"), PizzaConfig(PizzaStyle.NAPOLETANA).suggestedBakeAt(calculator))
    }

    @Test
    fun draftKeepsTheBakeTimeItWasMadeFor() {
        val bakeAt = Instant.parse("2026-12-25T18:00:00Z")
        val draft = PizzaConfig(PizzaStyle.TEGLIA).toDraft(" Friday ", bakeAt)
        assertEquals(listOf("pizza_teglia", "Friday"), listOf(draft.plannerId, draft.title))
        assertEquals(bakeAt, draft.targetBakeAt)
        assertEquals(bakeAt, PizzaConfig.fromJson(draft.configJson)?.bakeAt)
    }
}
