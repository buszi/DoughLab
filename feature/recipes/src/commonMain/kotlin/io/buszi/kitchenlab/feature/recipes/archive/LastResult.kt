package io.buszi.kitchenlab.feature.recipes.archive

import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi

/** Null if it isn't finished. */
internal fun PlannedRecipe.toLastResult(): LastResultUi? = cookedAt?.let { LastResultUi(id, it, result) }
