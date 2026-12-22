package io.buszi.kitchenlab.core.pizza.timeline

import io.buszi.kitchenlab.core.math.dough.DoughTimeline
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaInput
import io.buszi.kitchenlab.core.pizza.teglia.TegliaInput
import kotlin.time.Instant

object PizzaTimeline {
    fun napoletana(input: NapoletanaInput, bakeAt: Instant): PrepTimeline =
        DoughTimeline.balls(input.fermentation, withBiga = input.prefermentMode == PrefermentMode.BIGA, bakeAt)

    fun teglia(input: TegliaInput, bakeAt: Instant): PrepTimeline = DoughTimeline.pans(input.fermentation, bakeAt)
}
