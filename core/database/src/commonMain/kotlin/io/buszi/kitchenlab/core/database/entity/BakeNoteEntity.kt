package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "bake_note",
    foreignKeys = [
        ForeignKey(
            entity = SavedPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("planId")],
)
data class BakeNoteEntity(
    @PrimaryKey val id: String,
    val planId: String,
    val rating: Int?,
    val notes: String,
    val createdAtEpochMillis: Long,
)
