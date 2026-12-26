package io.buszi.kitchenlab.core.sync

enum class SyncFailure {
    /** Also without a network. */
    UNREACHABLE,

    /** The certificate isn't valid, so nothing was sent. */
    CERTIFICATE,
    WRONG_KEY,

    /** It answered, but not as the app's server does. */
    UNEXPECTED_ANSWER,

    /** It is an older version that can't do what was asked. */
    SERVER_TOO_OLD,
}
