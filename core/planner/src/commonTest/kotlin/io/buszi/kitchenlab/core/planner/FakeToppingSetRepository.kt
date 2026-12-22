package io.buszi.kitchenlab.core.planner

import io.buszi.kitchenlab.core.database.repository.ToppingSetRepository
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Keeps sets in memory under the ids "own1", "own2" and so on. */
class FakeToppingSetRepository : ToppingSetRepository {
    val sets = MutableStateFlow(emptyList<ToppingSet>())

    override fun observeToppingSets(category: PlannerCategory) = sets

    override suspend fun saveToppingSet(category: PlannerCategory, set: ToppingSet): String {
        val id = set.id.ifEmpty { "own${sets.value.size + 1}" }
        sets.update { sets -> sets.filter { it.id != id } + set.copy(id = id) }
        return id
    }

    override suspend fun deleteToppingSet(id: String) = sets.update { sets -> sets.filter { it.id != id } }
}
