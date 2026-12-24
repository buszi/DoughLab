package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/** The longest side of a pan. */
internal val Pan.longestCm: Double
    get() = when (this) {
        is RectangularPan -> maxOf(lengthCm, widthCm)
        is RoundPan -> diameterCm
    }

/**
 * A pan with dough in it, seen from above, in its real proportions. Only decoration, since its size is written next to it.
 *
 * @param scaleCm what fills the whole drawing. The same for all pans, so that they can be compared.
 */
@Composable
internal fun PanDrawing(pan: Pan, scaleCm: Double, modifier: Modifier = Modifier) {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val (length, width) = when (pan) {
        is RectangularPan -> pan.lengthCm to pan.widthCm
        is RoundPan -> pan.diameterCm to pan.diameterCm
    }
    val shownLength by animateFloatAsState((length / scaleCm).toFloat(), spec)
    val shownWidth by animateFloatAsState((width / scaleCm).toFloat(), spec)
    val roundness by animateFloatAsState(if (pan is RoundPan) 0.5f else 0.12f, spec)
    val rim = MaterialTheme.colorScheme.onSurfaceVariant
    val dough = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier) {
        // The springs overshoot, but the pan can't be larger than its place.
        val outer = Size(size.width * shownLength.coerceIn(0f, 1f), size.height * shownWidth.coerceIn(0f, 1f))
        val border = 4.dp.toPx()
        val inner = Size((outer.width - 2 * border).coerceAtLeast(0f), (outer.height - 2 * border).coerceAtLeast(0f))
        for ((area, color) in listOf(outer to rim, inner to dough)) {
            val topLeft = Offset((size.width - area.width) / 2, (size.height - area.height) / 2)
            drawRoundRect(color, topLeft, area, CornerRadius(area.minDimension * roundness.coerceIn(0f, 0.5f)))
        }
    }
}

@PreviewLightDark
@Composable
private fun PanDrawingPreview() {
    PreviewSurface {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            for (pan in listOf(RectangularPan(60.0, 40.0), RectangularPan(40.0, 30.0), RoundPan(32.0))) PanDrawing(pan, scaleCm = 60.0, Modifier.size(88.dp))
        }
    }
}
