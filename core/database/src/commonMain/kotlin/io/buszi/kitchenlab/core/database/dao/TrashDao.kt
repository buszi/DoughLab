package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.TrashEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrashDao {
    /** The latest deleted first. */
    @Query("SELECT * FROM trash ORDER BY deletedAtEpochMillis DESC, itemId")
    fun observe(): Flow<List<TrashEntity>>

    @Query("SELECT * FROM trash WHERE kind = :kind AND itemId = :itemId")
    suspend fun find(kind: String, itemId: String): TrashEntity?

    @Query("SELECT * FROM trash WHERE itemId = :itemId AND kind != 'photo'")
    suspend fun findOwner(itemId: String): TrashEntity?

    @Query("SELECT * FROM trash WHERE parentId = :itemId AND isWithParent")
    suspend fun photosDeletedWith(itemId: String): List<TrashEntity>

    @Query("SELECT * FROM trash WHERE deletedAtEpochMillis < :time")
    suspend fun deletedBefore(time: Long): List<TrashEntity>

    @Query("SELECT itemId FROM trash WHERE kind = 'photo'")
    suspend fun photoIds(): List<String>

    @Upsert
    suspend fun save(items: List<TrashEntity>)

    @Query("DELETE FROM trash WHERE kind = :kind AND itemId = :itemId")
    suspend fun delete(kind: String, itemId: String)

    /** @return 0 if it isn't there, or was brought back and deleted again since. */
    @Query("DELETE FROM trash WHERE kind = :kind AND itemId = :itemId AND deletedAtEpochMillis = :deletedAt")
    suspend fun deleteIfSame(kind: String, itemId: String, deletedAt: Long): Int
}
