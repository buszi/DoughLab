package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.BuiltInTag

/** A tag that recipes can have. */
sealed interface RecipeTag {
    val id: String

    data class BuiltIn(val tag: BuiltInTag) : RecipeTag {
        override val id: String get() = tag.key
    }

    /** @property name as typed by the user, the same in every language. */
    data class Own(override val id: String, val name: String) : RecipeTag
}
