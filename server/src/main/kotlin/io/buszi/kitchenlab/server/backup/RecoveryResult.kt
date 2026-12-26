package io.buszi.kitchenlab.server.backup

/** @property missingPhotos known to the database, but without a copy that opens. The phone may still have them. */
data class RecoveryResult(val name: String, val photos: Int, val missingPhotos: Int)
