package io.buszi.kitchenlab.core.database.sync

import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.sync.document.PhotoDocument
import io.buszi.kitchenlab.core.database.sync.document.PlanDocument
import io.buszi.kitchenlab.core.database.sync.document.PlanIngredientDocument
import io.buszi.kitchenlab.core.database.sync.document.PlannedRecipeDocument
import io.buszi.kitchenlab.core.database.sync.document.RecipeDocument
import io.buszi.kitchenlab.core.database.sync.document.TagDocument
import io.buszi.kitchenlab.core.database.sync.document.ToppingSetDocument
import kotlinx.serialization.json.Json

/** Leaves out fields that have their default, so a new one doesn't make every item look changed. */
internal val documentJson = Json { ignoreUnknownKeys = true }

/** [toEntity] is the opposite. Lists have a fixed order, because an item that didn't change must give the same text. */
internal fun DatabaseSnapshot.toSyncItems(): List<SyncItem> =
    plans.map { (plan, ingredients) ->
        val document = PlanDocument(
            plannerId = plan.plannerId,
            title = plan.title,
            targetBakeEpochMillis = plan.targetBakeEpochMillis,
            configJson = plan.configJson,
            createdAtEpochMillis = plan.createdAtEpochMillis,
            updatedAtEpochMillis = plan.updatedAtEpochMillis,
            toppingsJson = plan.toppingsJson,
            sourcePlanId = plan.sourcePlanId,
            finishedAtEpochMillis = plan.finishedAtEpochMillis,
            rating = plan.rating,
            note = plan.note,
            ingredients = ingredients.sortedWith(compareBy({ it.sortOrder }, { it.id })).map { it.toDocument() },
        )
        item(SyncKind.PLAN, plan.id, document)
    } + toppingSets.map {
        item(SyncKind.TOPPING_SET, it.id, ToppingSetDocument(it.category, it.name, it.toppingsJson))
    } + ownTags.map {
        item(SyncKind.TAG, it.id, TagDocument(it.name.orEmpty(), it.createdAtEpochMillis))
    } + recipes.map { (recipe, tags) ->
        val document = RecipeDocument(
            title = recipe.title,
            contentJson = recipe.contentJson,
            createdAtEpochMillis = recipe.createdAtEpochMillis,
            updatedAtEpochMillis = recipe.updatedAtEpochMillis,
            tagIds = tags.map { it.id }.sorted(),
        )
        item(SyncKind.RECIPE, recipe.id, document)
    } + plannedRecipes.map { (planned, checks) ->
        val document = PlannedRecipeDocument(
            recipeId = planned.recipeId,
            title = planned.title,
            contentJson = planned.contentJson,
            sizeJson = planned.sizeJson,
            plannedForEpochMillis = planned.plannedForEpochMillis,
            createdAtEpochMillis = planned.createdAtEpochMillis,
            finishedAtEpochMillis = planned.finishedAtEpochMillis,
            rating = planned.rating,
            note = planned.note,
            cookingStep = planned.cookingStep,
            checkedIngredientIds = checks.map { it.ingredientId }.sorted(),
        )
        item(SyncKind.PLANNED_RECIPE, planned.id, document)
    } + photos.map {
        val document = PhotoDocument(it.bakeId, it.plannedRecipeId, it.sortOrder, it.isMain, it.isPicture)
        item(SyncKind.PHOTO, it.id, document, parentId = it.bakeId ?: it.plannedRecipeId)
    }

private inline fun <reified T> item(kind: SyncKind, id: String, document: T, parentId: String? = null) =
    SyncItem(kind, id, parentId, documentJson.encodeToString(document))

private fun PlanIngredientEntity.toDocument() =
    PlanIngredientDocument(id, name, customLabel, amountGrams, bakersPercentage, role, isChecked, sortOrder)
