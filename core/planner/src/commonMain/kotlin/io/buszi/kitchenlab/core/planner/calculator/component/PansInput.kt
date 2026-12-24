package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.planner.plan.component.ButtonIcon
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.pan_add
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_add
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/**
 * A card for every pan. There is always at least one, and at most [Pan.MAX_COUNT].
 *
 * @param gramsPerPan the dough for each of the [pans].
 * @param onChange receives a function of the current pans, so that quick taps all count.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PansInput(
    pans: List<Pan>,
    gramsPerPan: List<Double>,
    onChange: ((List<Pan>) -> List<Pan>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scaleCm = pans.maxOf { it.longestCm }
    Column(
        modifier = modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        pans.forEachIndexed { index, pan ->
            PanCard(
                index = index,
                pan = pan,
                doughGrams = gramsPerPan[index],
                scaleCm = scaleCm,
                onChange = { change -> onChange { all -> all.mapIndexed { i, old -> if (i == index) change(old) else old } } },
                onRemove = if (pans.size > 1) {
                    { onChange { all -> if (all.size > 1) all.filterIndexed { i, _ -> i != index } else all } }
                } else {
                    null
                },
            )
        }
        if (pans.size < Pan.MAX_COUNT) {
            // Starts as a copy: the next pan is usually a small change away from the last one.
            FilledTonalButton(
                onClick = { onChange { all -> if (all.size < Pan.MAX_COUNT) all + all.last() else all } },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_add_pan"),
            ) {
                ButtonIcon(CoreRes.drawable.ic_add)
                Text(stringResource(Res.string.pan_add))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PansInputPreview() {
    PreviewSurface {
        PansInput(listOf(RectangularPan(40.0, 30.0), RoundPan(32.0)), listOf(720.0, 482.5), {}, Modifier.padding(16.dp))
    }
}
