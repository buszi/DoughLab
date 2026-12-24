package io.buszi.kitchenlab.core.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf

/**
 * What a card needs to turn into the screen it opens. Each screen has its own.
 *
 * @property isFollowingFinger whether the user is dragging the screen back, rather than having tapped something.
 */
class ScreenTransition(
    val shared: SharedTransitionScope,
    val visibility: AnimatedVisibilityScope,
    val isFollowingFinger: () -> Boolean,
)

/**
 * For screens dragged back: they move evenly with the finger. The theme's springs would do most of the way in the first
 * part of the gesture.
 */
fun <T> followFinger(): FiniteAnimationSpec<T> = tween(durationMillis = 300, easing = LinearEasing)

/** Null outside of the app's navigation, such as in previews. */
val LocalScreenTransition = compositionLocalOf<ScreenTransition?> { null }
