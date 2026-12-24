package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ic_diameter
import io.buszi.kitchenlab.core.planner.resources.ic_height
import io.buszi.kitchenlab.core.planner.resources.ic_length
import io.buszi.kitchenlab.core.planner.resources.pan_diameter
import io.buszi.kitchenlab.core.planner.resources.pan_length
import io.buszi.kitchenlab.core.planner.resources.pan_number
import io.buszi.kitchenlab.core.planner.resources.pan_remove
import io.buszi.kitchenlab.core.planner.resources.pan_shape_rectangular
import io.buszi.kitchenlab.core.planner.resources.pan_shape_round
import io.buszi.kitchenlab.core.planner.resources.pan_width
import io.buszi.kitchenlab.core.ui.component.RollingText
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.centimetersText
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

private val defaultRectangular = RectangularPan(lengthCm = 40.0, widthCm = 30.0)
private val defaultRound = RoundPan(diameterCm = 32.0)

/**
 * One pan's shape and size, and how much dough goes into it.
 *
 * @param scaleCm what fills the whole drawing of a pan.
 * @param onRemove null when this is the only pan.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PanCard(
    index: Int,
    pan: Pan,
    doughGrams: Double,
    scaleCm: Double,
    onChange: ((Pan) -> Pan) -> Unit,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                PanDrawing(pan, scaleCm, Modifier.size(88.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.pan_number, index + 1),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    RollingText(
                        text = gramsText(doughGrams),
                        modifier = Modifier.testTag("pan_${index}_dough_grams"),
                        style = MaterialTheme.typography.headlineMedium.tabular(),
                    )
                }
                if (onRemove != null) {
                    IconButton(onClick = onRemove, shapes = IconButtonDefaults.shapes(), modifier = Modifier.testTag("pan_${index}_remove")) {
                        Icon(painterResource(CoreRes.drawable.ic_close), stringResource(Res.string.pan_remove, index + 1))
                    }
                }
            }
            SegmentedControl(
                options = listOf(
                    SegmentedOption(false, stringResource(Res.string.pan_shape_rectangular), "pan_${index}_rectangular"),
                    SegmentedOption(true, stringResource(Res.string.pan_shape_round), "pan_${index}_round"),
                ),
                selected = pan is RoundPan,
                onSelect = { isRound ->
                    if (isRound != pan is RoundPan) onChange { if (isRound) defaultRound else defaultRectangular }
                },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                when (pan) {
                    is RectangularPan -> {
                        DimensionStepper(
                            label = stringResource(Res.string.pan_length),
                            centimeters = pan.lengthCm,
                            onStep = { by -> onChange { if (it is RectangularPan) it.copy(lengthCm = it.lengthCm.step(by, Pan.DIMENSION_CM)) else it } },
                            testTag = "pan_${index}_length",
                            icon = Res.drawable.ic_length,
                            modifier = Modifier.weight(1f),
                        )
                        DimensionStepper(
                            label = stringResource(Res.string.pan_width),
                            centimeters = pan.widthCm,
                            onStep = { by -> onChange { if (it is RectangularPan) it.copy(widthCm = it.widthCm.step(by, Pan.DIMENSION_CM)) else it } },
                            testTag = "pan_${index}_width",
                            icon = Res.drawable.ic_height,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    is RoundPan -> DimensionStepper(
                        label = stringResource(Res.string.pan_diameter),
                        centimeters = pan.diameterCm,
                        onStep = { by -> onChange { if (it is RoundPan) it.copy(diameterCm = it.diameterCm.step(by, Pan.DIMENSION_CM)) else it } },
                        testTag = "pan_${index}_diameter",
                            icon = Res.drawable.ic_diameter,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DimensionStepper(
    label: String,
    centimeters: Double,
    onStep: (Double) -> Unit,
    testTag: String,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
) {
    TactileStepperCard(
        label = label,
        value = centimetersText(centimeters),
        onDecrease = { onStep(-1.0) },
        onIncrease = { onStep(1.0) },
        testTag = testTag,
        icon = icon,
        modifier = modifier,
        decreaseEnabled = centimeters > Pan.DIMENSION_CM.start,
        increaseEnabled = centimeters < Pan.DIMENSION_CM.endInclusive,
    )
}

@PreviewLightDark
@Composable
private fun PanCardPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PanCard(index = 0, pan = defaultRectangular, doughGrams = 720.0, scaleCm = 40.0, onChange = {}, onRemove = null)
            PanCard(index = 1, pan = defaultRound, doughGrams = 482.5, scaleCm = 40.0, onChange = {}, onRemove = {})
        }
    }
}
