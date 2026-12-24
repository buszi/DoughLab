package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/**
 * Slides something new in from the side when it is first shown.
 *
 * @param isNew only matters at first. False shows it at once, such as what was there before the screen opened.
 * @param fromStart the side it comes from.
 */
@Composable
fun SlideIn(isNew: Boolean, fromStart: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val visibility = remember { MutableTransitionState(!isNew) }.apply { targetState = true }
    val enter: EnterTransition = expandVertically(motion.defaultEffectsSpec(), Alignment.Top, clip = false) +
        slideInHorizontally(motion.defaultSpatialSpec()) { if (fromStart) -it / 3 else it / 3 } + fadeIn(motion.defaultEffectsSpec())
    AnimatedVisibility(visibility, modifier, enter = enter) { content() }
}

@PreviewLightDark
@Composable
private fun SlideInPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            SlideIn(isNew = false, fromStart = false) { Text("When do I start?") }
            SlideIn(isNew = false, fromStart = true) { Text("On Friday at 19:00.") }
        }
    }
}
