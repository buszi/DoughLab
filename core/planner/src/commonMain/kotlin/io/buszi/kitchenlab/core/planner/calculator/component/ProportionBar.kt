package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ic_cold
import io.buszi.kitchenlab.core.planner.resources.ic_rise
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import org.jetbrains.compose.resources.painterResource

/**
 * Shows how large the [parts] are next to each other. The smallest ones stay just wide enough to be seen. Texts nearby
 * must say the same, because screen readers skip it.
 */
@Composable
internal fun ProportionBar(parts: List<BarPart>, height: Dp, modifier: Modifier = Modifier) {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val total = parts.sumOf { it.size }.takeIf { it > 0 } ?: 1.0
    val shown = parts.map { part ->
        key(part.id) { Triple(part, animateFloatAsState((part.size / total).toFloat(), spec), part.icon?.let { painterResource(it) }) }
    }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.fillMaxWidth().height(height).clearAndSetSemantics {}) {
        val visible = shown.filter { (_, share) -> share.value > 0.0001f }
        val gap = 3.dp.toPx()
        val smallest = 4.dp.toPx()
        // The springs overshoot, so the shares are taken from what they add up to at the moment.
        val sum = visible.sumOf { (_, share) -> share.value.toDouble() }.toFloat()
        val free = size.width - gap * (visible.size - 1) - smallest * visible.size
        if (free <= 0) return@Canvas
        val iconSize = minOf(20.dp.toPx(), size.height * 0.6f)
        var start = 0f
        for ((part, share, icon) in visible) {
            val width = smallest + free * share.value / sum
            val left = if (isRtl) size.width - start - width else start
            drawRoundRect(part.color, Offset(left, 0f), Size(width, size.height), CornerRadius(minOf(size.height / 3, width / 2)))
            if (icon != null && width >= iconSize * 1.4f) {
                translate(left + (width - iconSize) / 2, (size.height - iconSize) / 2) {
                    with(icon) { draw(Size(iconSize, iconSize), colorFilter = ColorFilter.tint(part.tint)) }
                }
            }
            start += width + gap
        }
    }
}

@PreviewLightDark
@Composable
private fun ProportionBarPreview() {
    PreviewSurface {
        val colors = MaterialTheme.colorScheme
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (cold in listOf(0.0, 18.0, 66.0)) {
                ProportionBar(
                    parts = listOf(
                        BarPart("first", 2.0, colors.tertiaryContainer, colors.onTertiaryContainer, Res.drawable.ic_rise),
                        BarPart("cold", cold, colors.secondaryContainer, colors.onSecondaryContainer, Res.drawable.ic_cold),
                        BarPart("final", 4.0, colors.tertiaryContainer, colors.onTertiaryContainer, Res.drawable.ic_rise),
                    ),
                    height = 40.dp,
                )
            }
        }
    }
}
