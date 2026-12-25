package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/** A tag added by the user. Saved on the server: never rename a field, and give new ones a default. */
@Serializable
data class TagDocument(val name: String, val createdAtEpochMillis: Long)
