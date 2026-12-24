package io.buszi.kitchenlab.feature.dough

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.feature.dough.resources.Res
import io.buszi.kitchenlab.feature.dough.resources.category_bread
import io.buszi.kitchenlab.feature.dough.resources.category_focaccia
import io.buszi.kitchenlab.feature.dough.resources.category_other
import io.buszi.kitchenlab.feature.dough.resources.category_pasta
import io.buszi.kitchenlab.feature.dough.resources.category_pizza
import org.jetbrains.compose.resources.StringResource

internal val PlannerCategory.labelRes: StringResource
    get() = when (this) {
        PlannerCategory.PIZZA -> Res.string.category_pizza
        PlannerCategory.BREAD -> Res.string.category_bread
        PlannerCategory.FOCACCIA -> Res.string.category_focaccia
        PlannerCategory.PASTA -> Res.string.category_pasta
        PlannerCategory.OTHER -> Res.string.category_other
    }
