package io.buszi.kitchenlab.navigation

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import io.buszi.kitchenlab.core.ui.navigation.ContinuedRoute
import io.buszi.kitchenlab.core.ui.navigation.LocalScreenTransition
import io.buszi.kitchenlab.core.ui.navigation.ScreenTransition
import io.buszi.kitchenlab.core.ui.navigation.growsInto

/**
 * Lets the card that opens [route] grow into this screen, if there is one on the screen before.
 *
 * @param bottomPadding room for the bottom bar.
 */
@Composable
internal fun AppScreen(
    route: NavKey,
    sharedTransition: SharedTransitionScope,
    screenMotion: ScreenMotion,
    bottomPadding: Dp,
    content: @Composable () -> Unit,
) {
    val visibility = LocalNavAnimatedContentScope.current
    val padding = PaddingValues(bottom = bottomPadding)
    val transition = remember(sharedTransition, visibility) {
        ScreenTransition(sharedTransition, visibility, isFollowingFinger = { screenMotion.isFollowingFinger })
    }
    // One that is dragged may still come back.
    val isGone = visibility.transition.targetState == EnterExitState.PostExit && screenMotion.isGoingBack && !screenMotion.isFollowingFinger
    CompositionLocalProvider(LocalScreenTransition provides transition) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .growsInto((route as? ContinuedRoute)?.cardRoute ?: route)
                .pictureOnly(isGone)
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            content()
        }
    }
}

/**
 * Leaves only the picture of a screen that is going away. Its content is placed far outside of the window, but still
 * drawn where it was. Taps then reach the screen below at once, instead of something that is no longer there, and screen
 * readers don't find it either.
 */
private fun Modifier.pictureOnly(isPicture: Boolean): Modifier = if (!isPicture) {
    this
} else {
    drawWithContent {
        translate(top = -FAR_AWAY) { this@drawWithContent.drawContent() }
    }.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, FAR_AWAY.toInt()) }
    }
}

/** In pixels, and more than any window is high. */
private const val FAR_AWAY = 100_000f
