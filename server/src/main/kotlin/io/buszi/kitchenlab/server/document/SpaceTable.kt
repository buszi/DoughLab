package io.buszi.kitchenlab.server.document

import org.jetbrains.exposed.v1.core.Table

/** One row for each space, which is the data of one key. */
internal object SpaceTable : Table("space") {
    val name = varchar("name", 32)
    val instanceId = varchar("instance_id", 36)
    val latestRevision = long("latest_revision")

    override val primaryKey = PrimaryKey(name)
}
