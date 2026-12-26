package io.buszi.kitchenlab.core.database.trash

import androidx.room3.withWriteTransaction
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.dao.SyncDao
import io.buszi.kitchenlab.core.database.dao.TagDao
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.database.entity.TrashEntity
import io.buszi.kitchenlab.core.database.sync.ItemTables
import io.buszi.kitchenlab.core.database.sync.ReceivedItem
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.model.photo.PhotoFiles
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [TrashRepository::class])
internal class RoomTrashRepository(
    private val database: AppDatabase,
    private val dao: TrashDao,
    private val syncDao: SyncDao,
    private val tagDao: TagDao,
    private val tables: ItemTables,
    private val files: PhotoFiles,
    private val clock: Clock,
) : TrashRepository {

    override fun observe(): Flow<List<DeletedItem>> = dao.observe().map { rows ->
        val photoIds = rows.filter { it.isWithParent }.groupBy({ it.parentId }, { it.itemId })
        rows.filterNot { it.isWithParent }.mapNotNull { row ->
            val kind = SyncKind.entries.find { it.key == row.kind } ?: return@mapNotNull null
            DeletedItem(kind, row.itemId, row.parentId, row.content, Instant.fromEpochMilliseconds(row.deletedAtEpochMillis), photoIds[row.itemId].orEmpty())
        }
    }

    override suspend fun bringBack(kind: SyncKind, id: String): BringBackResult = database.withWriteTransaction { restore(kind, id) }

    private suspend fun restore(kind: SyncKind, id: String): BringBackResult {
        val row = dao.find(kind.key, id) ?: return BringBackResult.NOT_HERE
        if (kind == SyncKind.TAG && isTagNameTaken(row.toItem(kind).describe()?.title.orEmpty())) return BringBackResult.NAME_TAKEN
        if (kind == SyncKind.PHOTO && row.parentId != null && syncDao.titleOf(row.parentId) == null) {
            val owner = dao.findOwner(row.parentId) ?: return BringBackResult.NOT_HERE
            restore(SyncKind.entries.first { it.key == owner.kind }, owner.itemId)
        }
        // A classic topping set has a fixed id, so the user may have changed it again since. Both are kept.
        val newId = if (kind == SyncKind.TOPPING_SET && tables.contains(kind, id)) Uuid.random().toString() else id
        if (!tables.save(ReceivedItem(kind, newId, row.content))) return BringBackResult.NOT_HERE
        for (photo in dao.photosDeletedWith(id)) {
            tables.save(ReceivedItem(SyncKind.PHOTO, photo.itemId, photo.content))
            dao.delete(photo.kind, photo.itemId)
        }
        dao.delete(kind.key, id)
        return BringBackResult.DONE
    }

    override suspend fun delete(items: List<DeletedItem>) {
        val photoIds = database.withWriteTransaction {
            items.flatMap { item ->
                val deletedAt = item.deletedAt.toEpochMilliseconds()
                val photos = item.photoIds.filter { dao.deleteIfSame(SyncKind.PHOTO.key, it, deletedAt) > 0 }
                val isDeleted = dao.deleteIfSame(item.kind.key, item.id, deletedAt) > 0
                if (isDeleted && item.kind == SyncKind.PHOTO) photos + item.id else photos
            }
        }
        files.delete(photoIds)
    }

    override suspend fun cleanUp() {
        val photoIds = database.withWriteTransaction {
            val old = dao.deletedBefore((clock.now() - TrashRepository.KEPT_FOR).toEpochMilliseconds())
            for (row in old) dao.delete(row.kind, row.itemId)
            old.filter { it.kind == SyncKind.PHOTO.key }.map { it.itemId }
        }
        files.delete(photoIds)
    }

    override suspend fun isInUse(kind: SyncKind, id: String): Boolean = tables.contains(kind, id)

    override suspend fun isTagNameTaken(name: String): Boolean {
        val searched = name.withoutCaseAndDiacritics()
        return tagDao.ownTags().any { it.name.orEmpty().withoutCaseAndDiacritics() == searched }
    }

    override suspend fun titleOf(id: String): String? = syncDao.titleOf(id)

    private fun TrashEntity.toItem(kind: SyncKind) = DeletedItem(kind, itemId, parentId, content, Instant.fromEpochMilliseconds(deletedAtEpochMillis))
}
