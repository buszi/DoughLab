package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** Finds one item among those of a key. */
@Serializable
data class ItemKey(val kind: String, val id: String)
