package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.Recipe
import kotlinx.serialization.json.Json

/** How recipes are stored in the database. New fields need defaults. */
internal object RecipeJson {
    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    fun encode(recipe: Recipe): String = json.encodeToString(Recipe.serializer(), recipe)

    /** Null if [text] is damaged or holds values that aren't allowed. */
    fun decode(text: String): Recipe? = try {
        json.decodeFromString(Recipe.serializer(), text)
    } catch (_: IllegalArgumentException) {
        null
    }
}
