package io.buszi.kitchenlab.core.database.sync

import androidx.room3.withWriteTransaction
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.dao.SyncDao
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import io.buszi.kitchenlab.core.database.entity.SyncPhotoEntity
import io.buszi.kitchenlab.core.database.entity.SyncServerEntity
import io.buszi.kitchenlab.core.database.entity.SyncStateEntity
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [SyncStore::class])
internal class RoomSyncStore(private val database: AppDatabase, private val dao: SyncDao) : SyncStore {

    override suspend fun items(): List<SyncItem> = dao.snapshot().toSyncItems()

    override fun observeChanges(): Flow<Unit> = database.invalidationTracker.createFlow(*SYNCED_TABLES).map { }

    override suspend fun syncedItems(): List<SyncedItem> = dao.states().mapNotNull { state ->
        val kind = SyncKind.entries.find { it.key == state.kind } ?: return@mapNotNull null
        SyncedItem(kind, state.itemId, state.parentId, state.hash, state.revision)
    }

    override suspend fun <T> inTransaction(block: suspend () -> T): T = database.withWriteTransaction { block() }

    override suspend fun apply(received: List<ReceivedItem>): List<ReceivedItem> = inTransaction {
        val (deleted, saved) = received.partition { it.content == null }
        for (item in deleted) delete(item)
        // In the order of the kinds, so that a tag is there before its recipes, and a bake before its photos.
        saved.sortedBy { it.kind }.filterNot { save(it) }
    }

    override suspend fun savePulled(revision: Long) = dao.setPulledRevision(revision)

    override suspend fun server(): KnownServer = serverEntity().let { KnownServer(it.deviceId, it.instanceId, it.latestRevision, it.pulledRevision) }

    override suspend fun startOver(instanceId: String) =
        dao.startOver(serverEntity().copy(instanceId = instanceId, latestRevision = 0, pulledRevision = 0))

    override suspend fun saveSynced(synced: List<SyncedItem>, deleted: List<SyncedItem>, latestRevision: Long) =
        dao.saveSynced(synced.map { it.toEntity() }, deleted.map { it.toEntity() }, latestRevision)

    override suspend fun photoIds(): Set<String> = database.photoDao().ids().toSet()

    override suspend fun photoIdsOnServer(): Set<String> = dao.photoIdsOnServer().toSet()

    override suspend fun savePhotosOnServer(photoIds: Set<String>) {
        if (photoIds != photoIdsOnServer()) dao.setPhotosOnServer(photoIds.map(::SyncPhotoEntity))
    }

    override suspend fun addPhotoOnServer(photoId: String) = dao.savePhotosOnServer(listOf(SyncPhotoEntity(photoId)))

    override fun observePhotos(): Flow<Unit> = database.invalidationTracker.createFlow("photo", "sync_photo").map { }

    private suspend fun delete(item: ReceivedItem) = when (item.kind) {
        SyncKind.TAG -> database.tagDao().deleteOwnTag(item.id)
        SyncKind.TOPPING_SET -> database.toppingSetDao().deleteToppingSet(item.id)
        SyncKind.PLAN -> database.planDao().deletePlan(item.id)
        SyncKind.RECIPE -> database.recipeDao().deleteRecipe(item.id)
        SyncKind.PLANNED_RECIPE -> database.plannedRecipeDao().delete(item.id)
        SyncKind.PHOTO -> database.photoDao().delete(item.id)
    }

    /** @return false if it can't be read. */
    private suspend fun save(item: ReceivedItem): Boolean {
        when (val entity = item.toEntity() ?: return false) {
            is TagEntity -> database.tagDao().upsertTag(entity)
            is ToppingSetEntity -> database.toppingSetDao().upsertToppingSet(entity)
            is PlanWithIngredients -> database.planDao().savePlan(entity.plan, entity.ingredients)
            is ReceivedRecipe -> database.recipeDao().saveRecipe(entity.recipe, entity.tagIds)
            is PlannedRecipeWithChecks -> database.plannedRecipeDao().save(entity.planned, entity.checks)
            is PhotoEntity -> database.photoDao().saveIfOwned(entity)
        }
        return true
    }

    private suspend fun serverEntity(): SyncServerEntity = dao.server()
        ?: SyncServerEntity(deviceId = Uuid.random().toString(), instanceId = null, latestRevision = 0, pulledRevision = 0).also { dao.saveServer(it) }

    private fun SyncedItem.toEntity() = SyncStateEntity(kind.key, id, parentId, hash, revision)

    private companion object {
        /** All that [DatabaseSnapshot] reads. */
        val SYNCED_TABLES = arrayOf(
            "saved_plan", "plan_ingredient", "topping_set", "recipe", "recipe_tag", "planned_recipe", "planned_recipe_check", "tag", "photo",
        )
    }
}
