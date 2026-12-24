package io.buszi.kitchenlab.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.scene.Scene
import io.buszi.kitchenlab.core.ui.navigation.followFinger

private const val SECTION_KEY = "section"

/** Tells [screenTransition] which section a screen belongs to. */
internal fun AppSection.asMetadata(): Map<String, Any> = mapOf(SECTION_KEY to this)

private val Scene<*>.section get() = entries.lastOrNull()?.metadata?.get(SECTION_KEY)

/**
 * The upper screen slides a little to the side, while the one below only fades. If it moved too, everything around a card
 * that grows into its screen would slide away from it. The sections fade into each other.
 */
internal fun AnimatedContentTransitionScope<out Scene<*>>.screenTransition(motion: MotionScheme, isForward: Boolean): ContentTransform =
    screenTransition(fade = motion.defaultEffectsSpec(), slide = motion.defaultEffectsSpec(), isForward)

/** Like going back with a tap, but at the pace of the finger. */
internal fun AnimatedContentTransitionScope<out Scene<*>>.draggedBackTransition(): ContentTransform =
    screenTransition(fade = followFinger(), slide = followFinger(), isForward = false)

private fun AnimatedContentTransitionScope<out Scene<*>>.screenTransition(
    fade: FiniteAnimationSpec<Float>,
    slide: FiniteAnimationSpec<IntOffset>,
    isForward: Boolean,
): ContentTransform {
    if (initialState.section != targetState.section) return fadeIn(fade) togetherWith fadeOut(fade)
    return if (isForward) {
        fadeIn(fade) + slideInHorizontally(slide) { it / 5 } togetherWith fadeOut(fade)
    } else {
        fadeIn(fade) togetherWith fadeOut(fade) + slideOutHorizontally(slide) { it / 5 }
    }
}
