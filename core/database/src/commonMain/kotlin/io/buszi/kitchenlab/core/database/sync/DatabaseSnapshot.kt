package io.buszi.kitchenlab.core.database.sync

import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PlanWithIngredients
import io.buszi.kitchenlab.core.database.entity.PlannedRecipeWithChecks
import io.buszi.kitchenlab.core.database.entity.RecipeWithTags
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity

data class DatabaseSnapshot(
    val plans: List<PlanWithIngredients>,
    val toppingSets: List<ToppingSetEntity>,
    val recipes: List<RecipeWithTags>,
    val plannedRecipes: List<PlannedRecipeWithChecks>,
    val ownTags: List<TagEntity>,
    val photos: List<PhotoEntity>,
)
