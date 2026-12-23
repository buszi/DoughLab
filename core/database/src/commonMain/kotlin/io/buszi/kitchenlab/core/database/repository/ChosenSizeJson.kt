package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.recipe.model.ChosenSize
import kotlinx.serialization.json.Json

/** How the size of a planned recipe is stored in the database. New fields need defaults. */
internal object ChosenSizeJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(size: ChosenSize): String = json.encodeToString(ChosenSize.serializer(), size)

    /** Null if [text] is damaged or holds values that aren't known. */
    fun decode(text: String): ChosenSize? = try {
        json.decodeFromString(ChosenSize.serializer(), text)
    } catch (_: IllegalArgumentException) {
        null
    }
}
