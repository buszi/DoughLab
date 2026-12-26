package io.buszi.kitchenlab.core.database.trash

enum class BringBackResult {
    DONE,

    /** The user has another tag with this name now. */
    NAME_TAKEN,

    /** It isn't on the phone, or what it belonged to isn't. */
    NOT_HERE,
}
