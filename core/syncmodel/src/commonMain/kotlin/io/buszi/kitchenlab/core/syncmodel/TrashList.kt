package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** @property items the latest deleted first. */
@Serializable
data class TrashList(val items: List<TrashItem>)
