package io.buszi.kitchenlab.core.database.trash

import androidx.room3.withWriteTransaction
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.dao.TrashDao
import io.buszi.kitchenlab.core.database.entity.TrashEntity
import io.buszi.kitchenlab.core.database.sync.ItemTables
import io.buszi.kitchenlab.core.database.sync.SyncKind
import kotlin.time.Clock
import org.koin.core.annotation.Single

/** Where the repositories delete to. */
@Single
internal class TrashBin(
    private val database: AppDatabase,
    private val dao: TrashDao,
    private val tables: ItemTables,
    private val clock: Clock,
) {
    /** Deletes an item and its photos, but keeps them in the trash. Does nothing if there is no such item. */
    suspend fun move(kind: SyncKind, id: String) = database.withWriteTransaction {
        val now = clock.now().toEpochMilliseconds()
        val items = tables.read(kind, id).map { TrashEntity(it.kind.key, it.id, it.parentId, it.content, now, isWithParent = it.kind != kind) }
        if (items.isNotEmpty()) {
            dao.save(items)
            tables.delete(kind, id)
        }
    }
}
