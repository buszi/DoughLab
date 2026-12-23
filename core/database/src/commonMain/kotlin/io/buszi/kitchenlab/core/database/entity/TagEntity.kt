package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * @property id the same as [builtInKey] for built-in tags.
 * @property builtInKey `BuiltInTag.key`, or null for a tag added by the user.
 * @property name as typed by the user, or null for a built-in tag, whose name depends on the language.
 * @property tagGroup `TagGroup.name`, or null for a tag added by the user.
 */
@Entity(tableName = "tag")
data class TagEntity(
    @PrimaryKey val id: String,
    val builtInKey: String?,
    val name: String?,
    val tagGroup: String?,
    val createdAtEpochMillis: Long,
)
