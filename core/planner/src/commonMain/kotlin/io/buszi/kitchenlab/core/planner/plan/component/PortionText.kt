package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.for_pans
import io.buszi.kitchenlab.core.planner.resources.for_pizzas
import io.buszi.kitchenlab.core.planner.resources.pan_number
import io.buszi.kitchenlab.core.planner.resources.pizza_number
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** "Pizza 2" or "Pan 2" */
@Composable
internal fun portionText(batch: DoughBatch?, index: Int): String = when (batch) {
    is DoughBatch.Pans -> stringResource(Res.string.pan_number, index + 1)
    else -> stringResource(Res.string.pizza_number, index + 1)
}

/** "for 4 pizzas" or "for 2 pans" */
@Composable
internal fun forPortionsText(batch: DoughBatch?, count: Int): String = when (batch) {
    is DoughBatch.Pans -> pluralStringResource(Res.plurals.for_pans, count, count)
    else -> pluralStringResource(Res.plurals.for_pizzas, count, count)
}
