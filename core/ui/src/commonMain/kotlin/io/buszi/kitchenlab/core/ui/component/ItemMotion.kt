package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Items of a list slide to their new place while searching, and when something is added, removed or moved. They need a key. */
@Composable
fun LazyItemScope.itemMotion(): Modifier = with(MaterialTheme.motionScheme) {
    Modifier.animateItem(fadeInSpec = defaultEffectsSpec(), placementSpec = defaultSpatialSpec(), fadeOutSpec = fastEffectsSpec())
}

/** The same for a grid. */
@Composable
fun LazyGridItemScope.itemMotion(): Modifier = with(MaterialTheme.motionScheme) {
    Modifier.animateItem(fadeInSpec = defaultEffectsSpec(), placementSpec = defaultSpatialSpec(), fadeOutSpec = fastEffectsSpec())
}
