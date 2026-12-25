package io.buszi.kitchenlab.server.document

import org.jetbrains.exposed.v1.core.Table

/** What the current documents and their old versions have in common. */
internal abstract class VersionColumns(name: String) : Table(name) {
    val space = varchar("space", 32)
    val kind = varchar("kind", 64)
    val documentId = varchar("id", 64)
    val parentId = varchar("parent_id", 64).nullable()
    val formatVersion = integer("format_version")

    /** Null if the item was deleted. */
    val content = text("content").nullable()
    val revision = long("revision")
    val deviceId = varchar("device_id", 64)

    /** By the server's clock. The same for everything from one request. */
    val savedAt = long("saved_at_epoch_millis")
}
