package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.decode.DataSource
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import kotlinx.coroutines.launch

/**
 * A photo from a file, loaded in the background in the size of [modifier], which must not depend on the photo. It fades in,
 * unless it was loaded before.
 *
 * @param background shown until then, and if the file can't be read.
 */
@Composable
fun PhotoImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    background: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val fade = remember(path) { Animatable(0f) }
    var isCached by remember(path) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Box(modifier.background(background)) {
        AsyncImage(
            model = path,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = if (isCached) 1f else fade.value },
            onSuccess = { state ->
                if (state.result.dataSource == DataSource.MEMORY_CACHE) isCached = true else scope.launch { fade.animateTo(1f, spec) }
            },
            contentScale = contentScale,
        )
    }
}

/** Previews can't read files, so this shows the background. */
@PreviewLightDark
@Composable
private fun PhotoImagePreview() {
    PreviewSurface { PhotoImage("", null, Modifier.size(120.dp).clip(MaterialTheme.shapes.large)) }
}
