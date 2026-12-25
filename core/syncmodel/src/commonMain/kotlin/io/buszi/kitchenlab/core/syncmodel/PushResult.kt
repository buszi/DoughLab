package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** @property revision the item's current one on the server. */
@Serializable
data class PushResult(val kind: String, val id: String, val revision: Long, val outcome: PushOutcome)
