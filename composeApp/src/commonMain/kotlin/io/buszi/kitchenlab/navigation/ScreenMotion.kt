package io.buszi.kitchenlab.navigation

/** What kind of transition the current one is. Set when one starts, so nothing needs to observe it. */
internal class ScreenMotion {
    /** Whether a screen is going away to show the one below it. */
    var isGoingBack = false
        private set

    /** Whether the user drags the screens, rather than having tapped something. */
    var isFollowingFinger = false
        private set

    fun start(isGoingBack: Boolean, isFollowingFinger: Boolean = false) {
        this.isGoingBack = isGoingBack
        this.isFollowingFinger = isFollowingFinger
    }
}
