package io.buszi.kitchenlab.core.database.sync

import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeCheckEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeEntity
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import io.buszi.kitchenlab.core.database.entity.RecipeEntity
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import io.buszi.kitchenlab.core.database.sync.document.PhotoDocument
import io.buszi.kitchenlab.core.database.sync.document.PlanDocument
import io.buszi.kitchenlab.core.database.sync.document.PlanIngredientDocument
import io.buszi.kitchenlab.core.database.sync.document.PlannedRecipeDocument
import io.buszi.kitchenlab.core.database.sync.document.RecipeDocument
import io.buszi.kitchenlab.core.database.sync.document.TagDocument
import io.buszi.kitchenlab.core.database.sync.document.ToppingSetDocument

/** The opposite of [toSyncItems], so a new field belongs in both. Null if the document can't be read. */
internal fun ReceivedItem.toEntity(): Any? {
    val text = content ?: return null
    return try {
        when (kind) {
            SyncKind.TAG -> read<TagDocument>(text).toEntity(id)
            SyncKind.TOPPING_SET -> read<ToppingSetDocument>(text).toEntity(id)
            SyncKind.PLAN -> read<PlanDocument>(text).toEntity(id)
            SyncKind.RECIPE -> read<RecipeDocument>(text).toEntity(id)
            SyncKind.PLANNED_RECIPE -> read<PlannedRecipeDocument>(text).toEntity(id)
            SyncKind.PHOTO -> read<PhotoDocument>(text).toEntity(id)
        }
    } catch (_: IllegalArgumentException) {
        null
    }
}

private inline fun <reified T> read(text: String): T = documentJson.decodeFromString(text)

private fun TagDocument.toEntity(id: String) = TagEntity(id, builtInKey = null, name, tagGroup = null, createdAtEpochMillis)

private fun ToppingSetDocument.toEntity(id: String) = ToppingSetEntity(id, category, name, toppingsJson)

private fun PlanDocument.toEntity(id: String) = PlanWithIngredients(
    plan = SavedPlanEntity(
        id = id,
        plannerId = plannerId,
        title = title,
        targetBakeEpochMillis = targetBakeEpochMillis,
        configJson = configJson,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
        toppingsJson = toppingsJson,
        sourcePlanId = sourcePlanId,
        finishedAtEpochMillis = finishedAtEpochMillis,
        rating = rating,
        note = note,
    ),
    ingredients = ingredients.map { it.toEntity(planId = id) },
)

private fun PlanIngredientDocument.toEntity(planId: String) =
    PlanIngredientEntity(id, planId, name, customLabel, amountGrams, bakersPercentage, role, isChecked, sortOrder)

private fun RecipeDocument.toEntity(id: String) =
    ReceivedRecipe(RecipeEntity(id, title, contentJson, createdAtEpochMillis, updatedAtEpochMillis), tagIds.toSet())

private fun PlannedRecipeDocument.toEntity(id: String) = PlannedRecipeWithChecks(
    PlannedRecipeEntity(
        id = id,
        recipeId = recipeId,
        title = title,
        contentJson = contentJson,
        sizeJson = sizeJson,
        plannedForEpochMillis = plannedForEpochMillis,
        createdAtEpochMillis = createdAtEpochMillis,
        finishedAtEpochMillis = finishedAtEpochMillis,
        rating = rating,
        note = note,
        cookingStep = cookingStep,
    ),
    checkedIngredientIds.map { PlannedRecipeCheckEntity(id, it) },
)

private fun PhotoDocument.toEntity(id: String) = PhotoEntity(id, bakeId, plannedRecipeId, sortOrder, isMain, isPicture)
