package io.buszi.kitchenlab.server.document

/** Versions that were replaced or deleted. */
internal object HistoryTable : VersionColumns("history") {
    val replacedAt = long("replaced_at_epoch_millis").index()

    override val primaryKey = PrimaryKey(space, kind, documentId, revision)
}
