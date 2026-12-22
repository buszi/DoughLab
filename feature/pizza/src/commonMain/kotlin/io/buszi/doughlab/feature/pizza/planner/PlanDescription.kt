package io.buszi.doughlab.feature.pizza.planner

import io.buszi.doughlab.core.ui.format.loadPercentText
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaConfig
import io.buszi.doughlab.feature.pizza.calculator.model.PizzaStyle
import io.buszi.doughlab.feature.pizza.resources.Res
import io.buszi.doughlab.feature.pizza.resources.ball_count_short
import io.buszi.doughlab.feature.pizza.resources.pan_count
import org.jetbrains.compose.resources.getPluralString

/** "4 balls · 65%", or null if the config can't be read. */
internal suspend fun describePizzaPlan(configJson: String): String? {
    val config = PizzaConfig.fromJson(configJson) ?: return null
    val batch = when (config.style) {
        PizzaStyle.NAPOLETANA -> config.napoletana.ballCount.let { getPluralString(Res.plurals.ball_count_short, it, it) }
        PizzaStyle.TEGLIA -> config.teglia.pans.size.let { getPluralString(Res.plurals.pan_count, it, it) }
    }
    return "$batch · ${loadPercentText(config.hydrationPercent)}"
}
