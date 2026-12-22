package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.ToppingSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ToppingSetDao {
    @Query("SELECT * FROM topping_set WHERE category = :category ORDER BY name COLLATE NOCASE")
    fun observeToppingSets(category: String): Flow<List<ToppingSetEntity>>

    @Upsert
    suspend fun upsertToppingSet(set: ToppingSetEntity)

    @Query("DELETE FROM topping_set WHERE id = :id")
    suspend fun deleteToppingSet(id: String)
}
