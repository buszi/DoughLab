package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlinx.coroutines.flow.Flow

/** The user's own topping sets, for use in any plan of a category. */
interface ToppingSetRepository {
    /** By name. A classic set changed by the user is here under its original id. */
    fun observeToppingSets(category: PlannerCategory): Flow<List<ToppingSet>>

    /** Saves a new set, or replaces the one with the same id, and returns its id. */
    suspend fun saveToppingSet(category: PlannerCategory, set: ToppingSet): String

    /** Plans that use the set keep their copy. */
    suspend fun deleteToppingSet(id: String)
}
