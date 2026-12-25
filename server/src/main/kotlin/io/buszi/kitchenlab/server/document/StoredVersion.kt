package io.buszi.kitchenlab.server.document

import io.buszi.kitchenlab.core.syncmodel.SyncDocument
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.ResultRow

/** A row of one of the [VersionColumns] tables. */
internal data class StoredVersion(
    val kind: String,
    val id: String,
    val parentId: String?,
    val formatVersion: Int,
    val content: String?,
    val revision: Long,
    val deviceId: String,
    val savedAt: Long,
) {
    fun toDocument() = SyncDocument(kind, id, parentId, formatVersion, content?.let(Json::parseToJsonElement), revision, deviceId)
}

internal fun ResultRow.toVersion(table: VersionColumns) = StoredVersion(
    kind = this[table.kind],
    id = this[table.documentId],
    parentId = this[table.parentId],
    formatVersion = this[table.formatVersion],
    content = this[table.content],
    revision = this[table.revision],
    deviceId = this[table.deviceId],
    savedAt = this[table.savedAt],
)
