package io.buszi.kitchenlab.core.database.sync.document

import kotlinx.serialization.Serializable

/** Saved on the server: never rename a field, and give new ones a default. */
@Serializable
data class ToppingSetDocument(val category: String, val name: String, val toppingsJson: String)
