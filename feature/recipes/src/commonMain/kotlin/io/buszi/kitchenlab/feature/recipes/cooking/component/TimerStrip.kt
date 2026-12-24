package io.buszi.kitchenlab.feature.recipes.cooking.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.RollingText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import io.buszi.kitchenlab.feature.recipes.cooking.model.KitchenTimerUi
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.timer_add_minute
import io.buszi.kitchenlab.feature.recipes.resources.timer_ended
import io.buszi.kitchenlab.feature.recipes.resources.timer_stop
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** All timers above the step. Three fit, also with large text. With more it scrolls, so that the step keeps its place, and the next one shows partly. */
@Composable
internal fun TimerStrip(timers: List<KitchenTimerUi>, onAddMinute: (timerId: Int) -> Unit, onStop: (timerId: Int) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .heightIn(max = 296.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screenHorizontal, vertical = 8.dp)
            .testTag("cooking_timers"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (timer in timers) key(timer.id) { TimerRow(timer, { onAddMinute(timer.id) }, { onStop(timer.id) }) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TimerRow(timer: KitchenTimerUi, onAddMinute: () -> Unit, onStop: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val isRinging = timer.remaining == null
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val container by animateColorAsState(if (isRinging) colors.tertiary else colors.tertiaryContainer, spec)
    val content by animateColorAsState(if (isRinging) colors.onTertiary else colors.onTertiaryContainer, spec)
    Surface(Modifier.testTag("timer_${timer.id}"), shape = MaterialTheme.shapes.large, color = container, contentColor = content) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(timer.title, Modifier.testTag("timer_${timer.id}_title"), style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                RollingText(
                    text = timer.remaining ?: stringResource(Res.string.timer_ended),
                    modifier = Modifier.testTag("timer_${timer.id}_remaining"),
                    style = MaterialTheme.typography.headlineSmall.tabular(),
                )
            }
            OutlinedButton(
                onClick = onAddMinute,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = 56.dp).testTag("timer_${timer.id}_add_minute"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = content),
                border = BorderStroke(1.dp, content.copy(alpha = 0.5f)),
            ) {
                Text(stringResource(Res.string.timer_add_minute))
            }
            FilledIconButton(
                onClick = onStop,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(56.dp).testTag("timer_${timer.id}_stop"),
                colors = if (isRinging) {
                    IconButtonDefaults.filledIconButtonColors(containerColor = content, contentColor = container)
                } else {
                    IconButtonDefaults.filledIconButtonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary)
                },
            ) {
                Icon(painterResource(CoreRes.drawable.ic_close), stringResource(Res.string.timer_stop, timer.title))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TimerStripPreview() {
    PreviewSurface {
        TimerStrip(listOf(KitchenTimerUi(2, "Stock", null), KitchenTimerUi(1, "Barley with a very long name of the step", "1:04:05")), {}, {})
    }
}
