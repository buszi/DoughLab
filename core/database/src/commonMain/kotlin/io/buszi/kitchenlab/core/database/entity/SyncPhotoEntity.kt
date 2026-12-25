package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** A photo whose file the server had when it was last asked. The photo's own row is synced like any other item. */
@Entity(tableName = "sync_photo")
data class SyncPhotoEntity(@PrimaryKey val photoId: String)
