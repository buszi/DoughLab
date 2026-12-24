package io.buszi.kitchenlab.core.ui.navigation

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionScope.ResizeMode
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale

/**
 * Makes a card grow into the screen of [route], and the screen shrink back into it. `AppNavigation` does the same for
 * every screen, so the card is all that has to be marked. Only one card on a screen may have the same route.
 *
 * @param route null leaves the card as it is.
 */
@Composable
fun Modifier.growsInto(route: Any?, shape: Shape = MaterialTheme.shapes.large): Modifier {
    val transition = LocalScreenTransition.current
    if (route == null || transition == null) return this
    val motion = MaterialTheme.motionScheme
    return with(transition.shared) {
        this@growsInto.sharedBounds(
            sharedContentState = rememberSharedContentState(route),
            animatedVisibilityScope = transition.visibility,
            enter = fadeIn(motion.defaultEffectsSpec()),
            exit = fadeOut(motion.defaultEffectsSpec()),
            boundsTransform = BoundsTransform { _, _ -> if (transition.isFollowingFinger()) followFinger() else motion.defaultSpatialSpec() },
            // Scaling is much cheaper than laying the whole screen out again for every frame.
            resizeMode = ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}
