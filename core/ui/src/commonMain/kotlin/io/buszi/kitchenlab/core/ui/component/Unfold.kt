package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/** Unfolds a part of a screen that isn't always there, and moves what is below it. */
@Composable
fun Unfold(isOpen: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = isOpen,
        modifier = modifier,
        enter = expandVertically(motion.defaultSpatialSpec(), Alignment.Top) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.defaultEffectsSpec(), Alignment.Top) + fadeOut(motion.fastEffectsSpec()),
    ) {
        content()
    }
}

@PreviewLightDark
@Composable
private fun UnfoldPreview() {
    var isOpen by remember { mutableStateOf(true) }
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            // Works in the interactive preview.
            Button({ isOpen = !isOpen }) { Text("Details") }
            Unfold(isOpen) { Text("Biga: 495 g of flour") }
        }
    }
}
