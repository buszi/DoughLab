package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/**
 * How much of something is over or ready. The waves stand still, since nothing in the app moves by itself. A text next
 * to it must say the same, because screen readers skip it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProgressWave(progress: Float, color: Color, trackColor: Color, modifier: Modifier = Modifier) {
    val shown by animateFloatAsState(progress, MaterialTheme.motionScheme.slowEffectsSpec())
    LinearWavyProgressIndicator(
        progress = { shown.coerceIn(0f, 1f) },
        modifier = modifier.clearAndSetSemantics {},
        color = color,
        trackColor = trackColor,
        stopSize = 0.dp,
        waveSpeed = 0.dp,
    )
}

@PreviewLightDark
@Composable
private fun ProgressWavePreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            for (progress in listOf(0f, 0.4f, 0.8f, 1f)) {
                ProgressWave(progress, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer, Modifier.fillMaxWidth())
            }
        }
    }
}
