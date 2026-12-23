package io.buszi.kitchenlab.feature.recipes.tags.model

/** What a check found out about a recipe, in the order they are shown. */
internal enum class TagFit {
    FITS,
    MAYBE,

    /** The user decided this earlier, so the check doesn't change it. */
    HAS_TAG,
    OTHER,
}
