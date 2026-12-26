package io.buszi.kitchenlab.core.database.sync

import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import org.koin.core.annotation.Single

/** Reads, saves and deletes single items of every kind, whichever tables they are in. Call it in a transaction. */
@Single
internal class ItemTables(private val database: AppDatabase) {

    /** The item, and after it its photos. Empty if there is none. */
    suspend fun read(kind: SyncKind, id: String): List<SyncItem> {
        val dao = database.syncDao()
        val empty = DatabaseSnapshot(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        return when (kind) {
            SyncKind.TAG -> empty.copy(ownTags = listOfNotNull(dao.ownTag(id)))
            SyncKind.TOPPING_SET -> empty.copy(toppingSets = listOfNotNull(dao.toppingSet(id)))
            SyncKind.PLAN -> empty.copy(plans = listOfNotNull(dao.plan(id)), photos = dao.photosOf(id))
            SyncKind.RECIPE -> empty.copy(recipes = listOfNotNull(dao.recipe(id)))
            SyncKind.PLANNED_RECIPE -> empty.copy(plannedRecipes = listOfNotNull(dao.plannedRecipe(id)), photos = dao.photosOf(id))
            SyncKind.PHOTO -> empty.copy(photos = listOfNotNull(dao.photo(id)))
        }.toSyncItems()
    }

    suspend fun contains(kind: SyncKind, id: String): Boolean = read(kind, id).any { it.kind == kind && it.id == id }

    /** With its photos, but not their files. */
    suspend fun delete(kind: SyncKind, id: String) = when (kind) {
        SyncKind.TAG -> database.tagDao().deleteOwnTag(id)
        SyncKind.TOPPING_SET -> database.toppingSetDao().deleteToppingSet(id)
        SyncKind.PLAN -> database.planDao().deletePlan(id)
        SyncKind.RECIPE -> database.recipeDao().deleteRecipe(id)
        SyncKind.PLANNED_RECIPE -> database.plannedRecipeDao().delete(id)
        SyncKind.PHOTO -> database.photoDao().delete(id)
    }

    /**
     * Saves the item in place of the one there is. A photo is left out if what it belongs to isn't here.
     *
     * @return false if it can't be read.
     */
    suspend fun save(item: ReceivedItem): Boolean {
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
}
