package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import io.buszi.kitchenlab.core.ui.navigation.LocalScreenTransition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/** Tabs whose pages can be swiped. Give [pagerState] to a `HorizontalPager`, and [select] and [position] to [CountedTabRow]. */
@Stable
class TabPagerState internal constructor(
    val pagerState: PagerState,
    private val scope: CoroutineScope,
    private val animation: AnimationSpec<Float>,
    private val onSelect: (index: Int) -> Unit,
) {
    /**
     * Where the pages are, or are being moved to, by the app. Arriving there isn't a swipe, even if another tab was
     * chosen in the meantime. Null after a swipe.
     */
    private var movedTo: Int? = pagerState.currentPage
    private var swipedTo: Int? = null
    private var movement: Job? = null

    /** The tab that is shown or, while the pages are moving, will be. */
    val selectedIndex: Int get() = pagerState.targetPage

    /** An index with a fraction. */
    val position: Float get() = pagerState.currentPage + pagerState.currentPageOffsetFraction

    /** For a tap on a tab. It counts even if the pages are just being swiped away from it. */
    fun select(index: Int) {
        moveTo(index)
        onSelect(index)
    }

    /** Follows a tab chosen by the ViewModel, at once if the screen itself is still [appearing][isAppearing]. */
    internal fun follow(index: Int, isAppearing: Boolean) {
        // The pages are already there or on their way, and the user may be swiping on.
        if (index != movedTo && index != swipedTo) moveTo(index, isAnimated = !isAppearing)
    }

    private fun moveTo(index: Int, isAnimated: Boolean = true) {
        movedTo = index
        swipedTo = null
        // Moving to the page it is still on would do nothing, and leave an earlier movement running.
        movement?.cancel()
        movement = scope.launch {
            if (isAnimated) pagerState.animateScrollToPage(index, animationSpec = animation) else pagerState.scrollToPage(index)
        }
    }

    internal suspend fun reportSwipes() {
        snapshotFlow { pagerState.isScrollInProgress }
            // An animation that was cut short stops between two pages, and isn't a choice.
            .filter { !pagerState.isScrollInProgress && pagerState.currentPageOffsetFraction == 0f }
            .collect {
                val page = pagerState.currentPage
                // The app is still about to move the pages, so they only rest where they were before.
                if (movement?.isActive == true) return@collect
                if (page != movedTo && page != swipedTo) {
                    movedTo = null
                    swipedTo = page
                    onSelect(page)
                }
            }
    }
}

/**
 * Keeps the pages on the chosen tab, whoever chooses it: a tap, a swipe or the ViewModel. Pages don't slide while the whole
 * screen is still appearing, or a card that the last screen shrinks into would come from the side.
 *
 * @param onSelect called when the user has tapped a tab or swiped to it.
 */
@Composable
fun rememberTabPagerState(selectedIndex: Int, tabCount: Int, onSelect: (index: Int) -> Unit): TabPagerState {
    val pagerState = rememberPagerState(selectedIndex) { tabCount }
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val animation = remember(motion) { motion.untilLastPixel() }
    val currentOnSelect = rememberUpdatedState(onSelect)
    val state = remember(pagerState, animation) { TabPagerState(pagerState, scope, animation, onSelect = { currentOnSelect.value(it) }) }

    val screen = LocalScreenTransition.current?.visibility?.transition
    LaunchedEffect(state, selectedIndex) { state.follow(selectedIndex, isAppearing = screen != null && screen.currentState != screen.targetState) }
    LaunchedEffect(state) { state.reportSwipes() }
    return state
}

/**
 * Ends a spring when less than a pixel is left. It would go on for much longer without a visible change, and moving
 * pages take every tap.
 */
private fun FiniteAnimationSpec<Float>.untilLastPixel(): FiniteAnimationSpec<Float> =
    if (this is SpringSpec) spring(dampingRatio, stiffness, visibilityThreshold = 1f) else this
