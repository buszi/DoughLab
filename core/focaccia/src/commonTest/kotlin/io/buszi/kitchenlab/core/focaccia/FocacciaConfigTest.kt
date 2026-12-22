package io.buszi.kitchenlab.core.focaccia

import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class FocacciaConfigTest {

    private val bakeAt = Instant.parse("2026-12-26T18:00:00Z")

    @Test
    fun planRestoresItsInputs() {
        val config = FocacciaConfig(FocacciaInput(pans = listOf(RectangularPan(35.0, 25.0), RoundPan(28.0)), hydrationPercent = 95.0))
        val draft = config.toDraft(" Friday ")
        assertEquals("Friday" to "focaccia", draft.title to draft.plannerId)
        assertEquals(config, FocacciaConfig.fromJson(draft.configJson))
    }

    /** Written by the first version, when plans still had a bake time. It has to stay readable. */
    @Test
    fun readsSavedPlans() {
        assertEquals(
            FocacciaConfig(FocacciaInput(pans = listOf(RoundPan(28.0)), hydrationPercent = 90.0)),
            FocacciaConfig.fromJson(SAVED),
        )
    }

    @Test
    fun refusesDamagedPlans() {
        assertNull(FocacciaConfig.fromJson("{"))
        assertNull(FocacciaConfig.fromJson("""{"input":{"hydrationPercent":120.0}}"""))
    }

    @Test
    fun finalRiseInThePanTakesFiveHours() {
        val timeline = FocacciaConfig().timeline(bakeAt)
        assertEquals(
            listOf(
                DoughStepKeys.MIX_DOUGH to "2026-12-24T18:00:00Z",
                DoughStepKeys.BULK_RISE to "2026-12-24T18:20:00Z",
                DoughStepKeys.COLD_FERMENT to "2026-12-24T20:00:00Z",
                DoughStepKeys.DIVIDE_INTO_PANS to "2026-12-26T13:00:00Z",
                DoughStepKeys.PAN_PROOF to "2026-12-26T13:10:00Z",
                DoughStepKeys.BAKE to "2026-12-26T18:00:00Z",
            ),
            timeline.steps.map { it.titleKey to timeline.startOf(it).toString() },
        )
    }

    @Test
    fun scalesToppingsWithTheAreaOfEachPan() {
        val config = FocacciaConfig(FocacciaInput(pans = listOf(RectangularPan(40.0, 30.0), RectangularPan(30.0, 20.0))))
        assertEquals(listOf(1.0, 0.5), config.toppingScales)

        val draft = config.toDraft("Friday")
        assertEquals(listOf("focaccia_classic", "focaccia_classic"), draft.toppings.map { it.id })
        // Oil and coarse salt are always at home.
        assertEquals(listOf(FocacciaIngredientKeys.ROSEMARY to 4.5), draft.ingredients.map { it.nameKey to it.amountGrams })
    }

    private companion object {
        const val SAVED = """{"input":{"pans":[{"type":"round","diameterCm":28.0}],"surfaceFactor":0.8,"hydrationPercent":90.0,"oilPercent":4.0,"saltPercent":2.0,"fermentation":{"totalHours":48.0,"firstRiseHours":2.0,"finalRiseHours":5.0,"roomCelsius":24.0,"coldCelsius":4.0},"yeastPercentOverride":null},"bakeAt":null}"""
    }
}
