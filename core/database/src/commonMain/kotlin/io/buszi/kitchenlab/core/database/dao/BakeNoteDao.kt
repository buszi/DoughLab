package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.BakeNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BakeNoteDao {
    @Query("SELECT * FROM bake_note WHERE planId = :planId ORDER BY createdAtEpochMillis DESC")
    fun observeNotes(planId: String): Flow<List<BakeNoteEntity>>

    @Upsert
    suspend fun upsertNote(note: BakeNoteEntity)

    @Query("DELETE FROM bake_note WHERE id = :noteId")
    suspend fun deleteNote(noteId: String)
}
