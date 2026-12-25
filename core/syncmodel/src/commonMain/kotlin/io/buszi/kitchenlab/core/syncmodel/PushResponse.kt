package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** @property results in the order of the changes. */
@Serializable
data class PushResponse(val status: ServerStatus, val results: List<PushResult>)
