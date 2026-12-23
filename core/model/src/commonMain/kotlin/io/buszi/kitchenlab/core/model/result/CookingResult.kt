package io.buszi.kitchenlab.core.model.result

/**
 * How a bake or a recipe turned out, as judged by the user.
 *
 * @property rating one of [RATINGS], or null if not given.
 * @property note empty if there is none.
 */
data class CookingResult(val rating: Int? = null, val note: String = "") {
    init {
        require(rating == null || rating in RATINGS) { "The rating must be in $RATINGS, not $rating" }
    }

    companion object {
        val RATINGS = 1..5
    }
}
