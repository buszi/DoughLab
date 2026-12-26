package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.ToppingSetDao
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.TrashBin
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [ToppingSetRepository::class])
internal class RoomToppingSetRepository(private val dao: ToppingSetDao, private val trash: TrashBin) : ToppingSetRepository {

    override fun observeToppingSets(category: PlannerCategory): Flow<List<ToppingSet>> =
        dao.observeToppingSets(category.name).map { sets ->
            sets.map { ToppingSet(it.id, it.name, ToppingJson.decodeToppings(it.toppingsJson)) }
        }

    override suspend fun saveToppingSet(category: PlannerCategory, set: ToppingSet): String {
        val id = set.id.ifEmpty { Uuid.random().toString() }
        dao.upsertToppingSet(ToppingSetEntity(id, category.name, set.nameKey, ToppingJson.encodeToppings(set.toppings)))
        return id
    }

    override suspend fun deleteToppingSet(id: String) = trash.move(SyncKind.TOPPING_SET, id)
}
