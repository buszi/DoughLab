package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.entity.PlanIngredientEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlanWithProgress
import io.buszi.kitchenlab.core.database.entity.SavedPlanEntity
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.result.CookingResult
import kotlin.time.Instant

internal fun PlanWithIngredients.toSavedPlan() = SavedPlan(
    id = plan.id,
    plannerId = plan.plannerId,
    title = plan.title,
    targetBakeAt = plan.targetBakeEpochMillis?.let(Instant::fromEpochMilliseconds),
    configJson = plan.configJson,
    toppings = ToppingJson.decodeSets(plan.toppingsJson),
    ingredients = ingredients.sortedBy { it.sortOrder }.map { it.toItem() },
    createdAt = Instant.fromEpochMilliseconds(plan.createdAtEpochMillis),
    updatedAt = Instant.fromEpochMilliseconds(plan.updatedAtEpochMillis),
    sourcePlanId = plan.sourcePlanId,
    finishedAt = plan.finishedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
    result = CookingResult(plan.rating, plan.note),
)

internal fun PlanWithProgress.toSummary() = SavedPlanSummary(
    id = plan.id,
    plannerId = plan.plannerId,
    title = plan.title,
    targetBakeAt = plan.targetBakeEpochMillis?.let(Instant::fromEpochMilliseconds),
    configJson = plan.configJson,
    ingredientCount = ingredientCount,
    checkedCount = checkedCount,
    finishedAt = plan.finishedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
    result = CookingResult(plan.rating, plan.note),
    sourcePlanId = plan.sourcePlanId,
)

internal fun SavedPlan.toEntity() = SavedPlanEntity(
    id = id,
    plannerId = plannerId,
    title = title,
    targetBakeEpochMillis = targetBakeAt?.toEpochMilliseconds(),
    configJson = configJson,
    createdAtEpochMillis = createdAt.toEpochMilliseconds(),
    updatedAtEpochMillis = updatedAt.toEpochMilliseconds(),
    toppingsJson = ToppingJson.encodeSets(toppings),
    sourcePlanId = sourcePlanId,
    finishedAtEpochMillis = finishedAt?.toEpochMilliseconds(),
    rating = result.rating,
    note = result.note,
)

internal fun IngredientItem.toEntity(planId: String, sortOrder: Int) = PlanIngredientEntity(
    id = id,
    planId = planId,
    name = nameKey,
    customLabel = customLabel,
    amountGrams = amountGrams,
    bakersPercentage = bakersPercentage,
    role = role.name,
    isChecked = isChecked,
    sortOrder = sortOrder,
)

private fun PlanIngredientEntity.toItem() = IngredientItem(
    id = id,
    nameKey = name,
    customLabel = customLabel,
    amountGrams = amountGrams,
    bakersPercentage = bakersPercentage,
    role = IngredientRole.valueOf(role),
    isChecked = isChecked,
)
