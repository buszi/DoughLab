package io.buszi.kitchenlab.feature.recipes.cooking.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.PresetChips
import io.buszi.kitchenlab.core.ui.component.SheetButton
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_timer
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.timer_duration
import io.buszi.kitchenlab.feature.recipes.resources.timer_own_message
import io.buszi.kitchenlab.feature.recipes.resources.timer_own_title
import io.buszi.kitchenlab.feature.recipes.resources.timer_start
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Asks for a time that isn't in the recipe. The timer is named after the step on the screen, as [title] says. */
@Composable
internal fun OwnTimerSheet(isOpen: Boolean, title: String, onStart: (Duration) -> Unit, onDismiss: () -> Unit) {
    KitchenLabSheet(isOpen, onDismiss) { OwnTimerSheetContent(title, onStart) }
}

@Composable
private fun OwnTimerSheetContent(title: String, onStart: (Duration) -> Unit) {
    var minutes by rememberSaveable { mutableIntStateOf(10) }
    SheetContent(
        icon = painterResource(CoreRes.drawable.ic_timer),
        title = stringResource(Res.string.timer_own_title),
        message = stringResource(Res.string.timer_own_message, title),
    ) {
        TactileStepperCard(
            label = stringResource(Res.string.timer_duration),
            value = durationText(minutes),
            onDecrease = { minutes-- },
            onIncrease = { minutes++ },
            testTag = "own_timer",
            modifier = Modifier.fillMaxWidth(),
            decreaseEnabled = minutes > 1,
            increaseEnabled = minutes < MAX_MINUTES,
        )
        PresetChips(PRESETS, minutes.toDouble(), { durationText(it.toInt()) }, { minutes = it.toInt() }, "own_timer")
        SheetButton(stringResource(Res.string.timer_start), { onStart(minutes.minutes) }, "btn_start_own_timer")
    }
}

private val PRESETS = listOf(1.0, 3.0, 5.0, 10.0, 15.0, 20.0, 30.0, 45.0, 60.0, 90.0)
private const val MAX_MINUTES = 24 * 60

@PreviewLightDark
@Composable
private fun OwnTimerSheetPreview() {
    PreviewSurface { OwnTimerSheetContent("Barley", {}) }
}
