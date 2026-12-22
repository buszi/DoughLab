package io.buszi.kitchenlab.core.recipe.scaling

/**
 * An amount ready to be formatted.
 *
 * @property to the upper end of a range, or null if there is just one number.
 * @property isApproximate whether to say "about", because something that is counted has been rounded.
 */
data class DisplayAmount(val from: Double, val to: Double?, val unit: DisplayUnit, val isApproximate: Boolean = false)
