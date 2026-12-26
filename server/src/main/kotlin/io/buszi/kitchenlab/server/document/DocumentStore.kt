package io.buszi.kitchenlab.server.document

import io.buszi.kitchenlab.core.syncmodel.DocumentChange
import io.buszi.kitchenlab.core.syncmodel.ItemKey
import io.buszi.kitchenlab.core.syncmodel.PHOTO_KIND
import io.buszi.kitchenlab.core.syncmodel.PullResponse
import io.buszi.kitchenlab.core.syncmodel.PushOutcome
import io.buszi.kitchenlab.core.syncmodel.PushRequest
import io.buszi.kitchenlab.core.syncmodel.PushResponse
import io.buszi.kitchenlab.core.syncmodel.PushResult
import io.buszi.kitchenlab.core.syncmodel.ServerStatus
import io.buszi.kitchenlab.core.syncmodel.TrashItem
import io.buszi.kitchenlab.server.photo.PhotoKey
import java.io.File
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.sqlite.SQLiteConfig
import org.sqlite.SQLiteDataSource

/**
 * The documents of all spaces with their history. Nothing is kept in memory, because the commands for whoever runs the
 * server work on the same file while it is running.
 */
class DocumentStore(file: File, private val clock: Clock) : AutoCloseable {

    private val source = SQLiteDataSource(
        SQLiteConfig().apply {
            setJournalMode(SQLiteConfig.JournalMode.WAL)
            setSynchronous(SQLiteConfig.SynchronousMode.FULL)
            // Takes the write lock at once. A transaction that first reads could otherwise fail when it starts to write.
            setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE)
            busyTimeout = 10_000
        },
    ).apply { url = "jdbc:sqlite:${file.path}" }
    private val database = Database.connect(source)

    init {
        transaction(database) { SchemaUtils.create(SpaceTable, DocumentTable, HistoryTable) }
    }

    suspend fun status(space: String): ServerStatus = inTransaction { statusOf(space) }

    suspend fun push(space: String, request: PushRequest): PushResponse = inTransaction {
        var latest = statusOf(space).latestRevision
        val now = clock.now().toEpochMilliseconds()
        val results = request.changes.map { change ->
            val current = find(space, change.kind, change.id)
            when {
                current != null && current.content != null && change.formatVersion < current.formatVersion ->
                    PushResult(change.kind, change.id, current.revision, PushOutcome.NEWER_FORMAT)
                current != null && current.isSameAs(change) ->
                    PushResult(change.kind, change.id, current.revision, PushOutcome.SAVED)
                else -> {
                    // A deleted item still knows what it belonged to, so that both can be brought back.
                    val parentId = change.parentId ?: current?.parentId.takeIf { change.content == null }
                    save(space, change.copy(parentId = parentId).toVersion(++latest, request.deviceId, now), current)
                    val isOverAnother = current != null && current.revision != change.baseRevision
                    PushResult(change.kind, change.id, latest, if (isOverAnother) PushOutcome.SAVED_OVER_ANOTHER else PushOutcome.SAVED)
                }
            }
        }
        setLatestRevision(space, latest)
        PushResponse(statusOf(space), results)
    }

    suspend fun pull(space: String, since: Long, limit: Int): PullResponse = inTransaction {
        val status = statusOf(space)
        val found = DocumentTable.selectAll()
            .where { (DocumentTable.space eq space) and (DocumentTable.revision greater since) }
            .orderBy(DocumentTable.revision, SortOrder.ASC)
            .limit(limit + 1)
            .map { it.toVersion(DocumentTable) }
        PullResponse(status, found.take(limit).map { it.toDocument() }, hasMore = found.size > limit)
    }

    /** What can still be brought back, the latest first. */
    suspend fun deletedItems(): List<DeletedItem> = inTransaction {
        DocumentTable.selectAll().where { DocumentTable.content.isNull() }.orderBy(DocumentTable.savedAt, SortOrder.DESC).mapNotNull { row ->
            val deleted = row.toVersion(DocumentTable)
            val space = row[DocumentTable.space]
            val last = lastWithContent(space, deleted.kind, deleted.id) ?: return@mapNotNull null
            DeletedItem(space, deleted.kind, deleted.id, last.title(), Instant.fromEpochMilliseconds(deleted.savedAt))
        }
    }

    /** Like [deletedItems], but for a device. Photos deleted together with their item are part of it. */
    suspend fun trash(space: String): List<TrashItem> = inTransaction {
        val deleted = deletedIn(space)
        val byId = deleted.associateBy { it.id }
        val (belonging, separate) = deleted.partition { it.isDeletedWith(byId[it.parentId]) }
        val photoIds = belonging.filter { it.kind == PHOTO_KIND }.groupBy({ it.parentId }, { it.id })
        separate.mapNotNull { item ->
            val last = lastWithContent(space, item.kind, item.id) ?: return@mapNotNull null
            val content = Json.parseToJsonElement(last.content ?: return@mapNotNull null)
            TrashItem(item.kind, item.id, item.parentId, last.formatVersion, content, item.savedAt, photoIds[item.id].orEmpty())
        }
    }

    /**
     * Brings back deleted items and everything that belonged to them and was deleted in the same request. One whose parent
     * is deleted too brings that back as well, because it can't be anywhere without it.
     *
     * @return what was brought back, parents first, and empty if there is nothing to bring back.
     */
    suspend fun restore(space: String, items: List<ItemKey>): List<ItemKey> = inTransaction {
        val deleted = deletedIn(space)
        val byId = deleted.associateBy { it.id }
        val chosen = deleted.filter { it.key in items }
        val parents = chosen.mapNotNull { byId[it.parentId] }
        val belonging = deleted.filter { item -> (parents + chosen).any { item.isDeletedWith(it) } }
        var latest = statusOf(space).latestRevision
        val now = clock.now().toEpochMilliseconds()
        val restored = (parents + chosen + belonging).distinct().mapNotNull { item ->
            val last = lastWithContent(space, item.kind, item.id) ?: return@mapNotNull null
            save(space, last.copy(revision = ++latest, deviceId = SERVER_DEVICE, savedAt = now), item)
            item.key
        }
        setLatestRevision(space, latest)
        restored
    }

    /** For whoever runs the server, who sees only ids. */
    suspend fun restore(space: String, id: String): List<String> {
        val items = inTransaction { deletedIn(space).filter { it.id == id }.map { it.key } }
        return restore(space, items).map { it.id }
    }

    /**
     * Forgets the content of deleted items and of all deleted photos that belonged to them. That they were deleted stays
     * known, for other devices. An item that isn't deleted, or no longer is, stays as it is.
     *
     * @return the photos whose files must go too.
     */
    suspend fun deleteForGood(space: String, items: List<ItemKey>): List<PhotoKey> = inTransaction {
        val deleted = deletedIn(space)
        val chosen = deleted.filter { it.key in items }
        val chosenIds = chosen.mapTo(mutableSetOf()) { it.id }
        val all = (chosen + deleted.filter { it.parentId in chosenIds }).distinct()
        for (item in all) {
            HistoryTable.deleteWhere { (HistoryTable.space eq space) and (kind eq item.kind) and (documentId eq item.id) }
        }
        all.filter { it.kind == PHOTO_KIND }.map { PhotoKey(space, it.id) }
    }

    suspend fun deleteHistoryBefore(time: Instant): Int = inTransaction {
        HistoryTable.deleteWhere { replacedAt less time.toEpochMilliseconds() }
    }

    /** Photos that are in use or were deleted after [time], and so may still be brought back. */
    suspend fun photoIdsToKeep(space: String, time: Instant): Set<String> = inTransaction {
        DocumentTable.selectAll()
            .where {
                (DocumentTable.space eq space) and (DocumentTable.kind eq PHOTO_KIND) and
                    (DocumentTable.content.isNotNull() or (DocumentTable.savedAt greaterEq time.toEpochMilliseconds()))
            }
            .mapTo(mutableSetOf()) { it[DocumentTable.documentId] }
    }

    suspend fun isEmpty(): Boolean = inTransaction { DocumentTable.selectAll().limit(1).empty() }

    /** All photos that are in use or can still be brought back. */
    suspend fun photos(): Set<PhotoKey> = inTransaction {
        listOf(DocumentTable, HistoryTable).flatMapTo(mutableSetOf()) { table ->
            table.select(table.space, table.documentId)
                .where { (table.kind eq PHOTO_KIND) and table.content.isNotNull() }
                .map { PhotoKey(it[table.space], it[table.documentId]) }
        }
    }

    /**
     * Writes everything as it is now into a database of its own, also while something else is being saved. Only SQLite can
     * do this, and it can't run in a transaction.
     *
     * @param target a file that doesn't exist yet.
     */
    suspend fun copyTo(target: File): Unit = withContext(Dispatchers.IO) {
        source.connection.use { connection ->
            connection.prepareStatement("VACUUM INTO ?").use {
                it.setString(1, target.path)
                it.execute()
            }
        }
    }

    /** Needed only for a store that is used for a moment, such as one opened from a copy. */
    override fun close() = TransactionManager.closeAndUnregister(database)

    private suspend fun <T> inTransaction(block: () -> T): T = withContext(Dispatchers.IO) { transaction(database) { block() } }

    private fun statusOf(space: String): ServerStatus {
        SpaceTable.selectAll().where { SpaceTable.name eq space }.firstOrNull()?.let {
            return ServerStatus(it[SpaceTable.instanceId], it[SpaceTable.latestRevision])
        }
        val created = ServerStatus(Uuid.random().toString(), latestRevision = 0)
        SpaceTable.insert {
            it[name] = space
            it[instanceId] = created.instanceId
            it[latestRevision] = created.latestRevision
        }
        return created
    }

    private fun setLatestRevision(space: String, revision: Long) {
        SpaceTable.update({ SpaceTable.name eq space }) { it[latestRevision] = revision }
    }

    /** The latest first, also those whose content is already forgotten. */
    private fun deletedIn(space: String): List<StoredVersion> = DocumentTable.selectAll()
        .where { (DocumentTable.space eq space) and DocumentTable.content.isNull() }
        .orderBy(DocumentTable.savedAt to SortOrder.DESC, DocumentTable.revision to SortOrder.ASC)
        .map { it.toVersion(DocumentTable) }

    private val StoredVersion.key get() = ItemKey(kind, id)

    /** Deleted in the same request, which everything saved at the same time comes from. */
    private fun StoredVersion.isDeletedWith(parent: StoredVersion?) = parent != null && parentId == parent.id && savedAt == parent.savedAt

    private fun find(space: String, kind: String, id: String): StoredVersion? = DocumentTable.selectAll()
        .where { (DocumentTable.space eq space) and (DocumentTable.kind eq kind) and (DocumentTable.documentId eq id) }
        .firstOrNull()?.toVersion(DocumentTable)

    private fun lastWithContent(space: String, kind: String, id: String): StoredVersion? = HistoryTable.selectAll()
        .where {
            (HistoryTable.space eq space) and (HistoryTable.kind eq kind) and (HistoryTable.documentId eq id) and
                HistoryTable.content.isNotNull()
        }
        .orderBy(HistoryTable.revision, SortOrder.DESC)
        .limit(1)
        .firstOrNull()?.toVersion(HistoryTable)

    /** Moves [current] to the history. */
    private fun save(space: String, version: StoredVersion, current: StoredVersion?) {
        if (current != null) {
            HistoryTable.insert {
                it.set(HistoryTable, space, current)
                it[replacedAt] = version.savedAt
            }
            DocumentTable.deleteWhere { (DocumentTable.space eq space) and (kind eq current.kind) and (documentId eq current.id) }
        }
        DocumentTable.insert { it.set(DocumentTable, space, version) }
    }

    private fun org.jetbrains.exposed.v1.core.statements.UpdateBuilder<*>.set(table: VersionColumns, space: String, version: StoredVersion) {
        this[table.space] = space
        this[table.kind] = version.kind
        this[table.documentId] = version.id
        this[table.parentId] = version.parentId
        this[table.formatVersion] = version.formatVersion
        this[table.content] = version.content
        this[table.revision] = version.revision
        this[table.deviceId] = version.deviceId
        this[table.savedAt] = version.savedAt
    }

    private fun DocumentChange.toVersion(revision: Long, deviceId: String, savedAt: Long) =
        StoredVersion(kind, id, parentId, formatVersion, content?.toString(), revision, deviceId, savedAt)

    /** Compares parsed JSON, in which the order of fields doesn't matter. */
    private fun StoredVersion.isSameAs(change: DocumentChange): Boolean = when {
        content == null || change.content == null -> content == null && change.content == null
        else -> formatVersion == change.formatVersion && parentId == change.parentId && Json.parseToJsonElement(content) == change.content
    }

    private fun StoredVersion.title(): String? {
        val fields = content?.let(Json::parseToJsonElement) as? JsonObject ?: return null
        return listOf("title", "name").firstNotNullOfOrNull { (fields[it] as? JsonPrimitive)?.contentOrNull }
    }

    private companion object {
        /** Stands for the device in what the server changed itself. */
        const val SERVER_DEVICE = "server"
    }
}
