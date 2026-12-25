package io.buszi.kitchenlab.server.document

/** The current version of each item. A deleted one keeps its row for good, so that every device learns of it. */
internal object DocumentTable : VersionColumns("document") {
    override val primaryKey = PrimaryKey(space, kind, documentId)

    init {
        uniqueIndex(space, revision)
    }
}
