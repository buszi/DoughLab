package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_thermostat
import io.buszi.kitchenlab.core.ui.resources.ic_yeast
import io.buszi.kitchenlab.core.ui.resources.timeline_status_active
import io.buszi.kitchenlab.core.ui.resources.timeline_status_completed
import io.buszi.kitchenlab.core.ui.resources.timeline_status_upcoming
import io.buszi.kitchenlab.core.ui.theme.PillShape
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * One step on the vertical prep timeline. Stack items without spacing so the rail stays continuous.
 *
 * @param time formatted clock time, e.g. "Fri 18:00".
 * @param icon what is done in the step. A completed one shows a tick instead.
 * @param progress how much of an active step is over, from 0 to 1, or null if it isn't known.
 * @param isFirst hides the rail above the node.
 * @param isLast hides the rail below the node.
 */
@Composable
fun PrepTimelineItem(
    time: String,
    title: String,
    status: PrepTimelineStatus,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    duration: String? = null,
    temperature: String? = null,
    progress: Float? = null,
    isFirst: Boolean = false,
    isLast: Boolean = false,
) {
    val statusLabel = stringResource(
        when (status) {
            PrepTimelineStatus.COMPLETED -> Res.string.timeline_status_completed
            PrepTimelineStatus.ACTIVE -> Res.string.timeline_status_active
            PrepTimelineStatus.UPCOMING -> Res.string.timeline_status_upcoming
        },
    )
    val isActive = status == PrepTimelineStatus.ACTIVE
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .semantics(mergeDescendants = true) { stateDescription = statusLabel },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TimelineRail(status, icon, isFirst, isLast)
        Surface(
            modifier = Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 12.dp),
            shape = MaterialTheme.shapes.large,
            color = if (isActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = if (isActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        ) {
            Column(Modifier.padding(horizontal = Spacing.cardPadding, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = time,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = if (isActive) LocalContentColor.current else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (temperature != null) TemperatureBadge(temperature)
                }
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (duration != null) {
                    Text(
                        text = duration,
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = if (isActive) LocalContentColor.current else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isActive && progress != null) {
                    ProgressWave(
                        progress = progress,
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TemperatureBadge(temperature: String) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.tertiaryContainer, PillShape)
            .padding(start = 6.dp, top = 4.dp, end = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_thermostat), contentDescription = null, Modifier.size(16.dp), MaterialTheme.colorScheme.onTertiaryContainer)
        Text(temperature, style = MaterialTheme.typography.labelLarge.tabular(), color = MaterialTheme.colorScheme.onTertiaryContainer)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TimelineRail(status: PrepTimelineStatus, icon: DrawableResource, isFirst: Boolean, isLast: Boolean) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier.width(44.dp).fillMaxHeight().drawBehind {
            val node = Offset(size.width / 2, NODE_CENTER.toPx())
            if (!isFirst) drawLine(lineColor, Offset(node.x, 0f), node, strokeWidth = 3.dp.toPx())
            if (!isLast) drawLine(lineColor, node, Offset(node.x, size.height), strokeWidth = 3.dp.toPx())
        },
        contentAlignment = Alignment.TopCenter,
    ) {
        val colors = MaterialTheme.colorScheme
        val (color, tint) = when (status) {
            PrepTimelineStatus.COMPLETED -> colors.surfaceContainerHighest to colors.onSurfaceVariant
            PrepTimelineStatus.ACTIVE -> colors.secondary to colors.onSecondary
            PrepTimelineStatus.UPCOMING -> colors.primaryContainer to colors.onPrimaryContainer
        }
        ShapeIcon(
            icon = painterResource(if (status == PrepTimelineStatus.COMPLETED) Res.drawable.ic_check else icon),
            color = color,
            tint = tint,
            modifier = Modifier.padding(top = NODE_CENTER - 22.dp),
            size = 44.dp,
            shape = when (status) {
                PrepTimelineStatus.COMPLETED -> CircleShape
                PrepTimelineStatus.ACTIVE -> MaterialShapes.SoftBurst.toShape()
                PrepTimelineStatus.UPCOMING -> MaterialShapes.Cookie9Sided.toShape()
            },
        )
    }
}

/** Next to the first line of the card. */
private val NODE_CENTER = 30.dp

@PreviewLightDark
@Composable
private fun PrepTimelineItemPreview() {
    PreviewSurface {
        val icon = Res.drawable.ic_yeast
        Column(Modifier.padding(16.dp)) {
            PrepTimelineItem("Fri 18:00", "Mix the dough", PrepTimelineStatus.COMPLETED, icon, duration = "20 min", isFirst = true)
            PrepTimelineItem("Fri 19:00", "Cold ferment", PrepTimelineStatus.ACTIVE, icon, duration = "20 h", temperature = "4°C", progress = 0.4f)
            PrepTimelineItem("Sat 19:00", "Bake", PrepTimelineStatus.UPCOMING, icon, temperature = "450°C", isLast = true)
        }
    }
}
