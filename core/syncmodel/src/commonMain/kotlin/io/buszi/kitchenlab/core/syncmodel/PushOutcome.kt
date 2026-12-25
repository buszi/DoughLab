package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

@Serializable
enum class PushOutcome {
    /** Also if the server had the same content already, as after a repeated request. */
    SAVED,

    /** Saved, but another device had changed the item meanwhile. Its version is in the history. */
    SAVED_OVER_ANOTHER,

    /** Not saved, because the server has the item in a newer format. */
    NEWER_FORMAT,
}
