package io.buszi.kitchenlab.core.planner.text

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ball_count_and_weight
import io.buszi.kitchenlab.core.planner.resources.ball_count_short
import io.buszi.kitchenlab.core.planner.resources.pan_count
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.format.loadPercentText
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.pluralStringResource

/** "4 balls × 260 g" or "2 pans" */
@Composable
internal fun batchText(batch: DoughBatch): String = when (batch) {
    is DoughBatch.Balls -> pluralStringResource(Res.plurals.ball_count_and_weight, batch.count, batch.count, gramsText(batch.gramsPerBall))
    is DoughBatch.Pans -> batch.gramsPerPan.size.let { pluralStringResource(Res.plurals.pan_count, it, it) }
}

/** "4 balls · 65%", for lists of plans. */
suspend fun loadPlanDescription(config: DoughConfig): String {
    val batch = when (val batch = config.batch) {
        is DoughBatch.Balls -> getPluralString(Res.plurals.ball_count_short, batch.count, batch.count)
        is DoughBatch.Pans -> batch.gramsPerPan.size.let { getPluralString(Res.plurals.pan_count, it, it) }
    }
    return "$batch · ${loadPercentText(config.hydrationPercent)}"
}
