package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** Items deleted together belong in one request, so that they can be brought back together. */
@Serializable
data class PushRequest(val deviceId: String, val changes: List<DocumentChange>)
