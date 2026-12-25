package io.buszi.kitchenlab.core.database.sync

/**
 * @property key saved on the server, so never change one.
 * @property formatVersion of its document. Raise it only for a change that an older app would read wrongly: a new field
 * with a default isn't one.
 */
enum class SyncKind(val key: String, val formatVersion: Int) {
    /** Saved plans and bakes. */
    PLAN("plan", 1),
    TOPPING_SET("topping_set", 1),

    /** Only the user's own. */
    TAG("tag", 1),
    RECIPE("recipe", 1),
    PLANNED_RECIPE("planned_recipe", 1),
    PHOTO("photo", 1),
}
