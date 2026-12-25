package io.buszi.kitchenlab.core.syncmodel

import kotlinx.serialization.Serializable

/** The photos whose files are on the server. */
@Serializable
data class PhotoList(val ids: List<String>)
