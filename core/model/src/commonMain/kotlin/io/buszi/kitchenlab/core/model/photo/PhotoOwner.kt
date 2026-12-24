package io.buszi.kitchenlab.core.model.photo

/** What was made and has photos. */
sealed interface PhotoOwner {
    val id: String

    data class Bake(override val id: String) : PhotoOwner

    data class PlannedRecipe(override val id: String) : PhotoOwner
}
