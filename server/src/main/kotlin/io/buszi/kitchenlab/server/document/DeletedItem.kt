package io.buszi.kitchenlab.server.document

import kotlin.time.Instant

/** @property title from its content, if it has one. */
data class DeletedItem(val space: String, val kind: String, val id: String, val title: String?, val deletedAt: Instant)
