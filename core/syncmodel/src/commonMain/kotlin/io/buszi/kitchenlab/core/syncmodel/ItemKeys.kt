package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** Which items of the trash to bring back or delete for good, or which ones came back. */
@Serializable
data class ItemKeys(val items: List<ItemKey>)
