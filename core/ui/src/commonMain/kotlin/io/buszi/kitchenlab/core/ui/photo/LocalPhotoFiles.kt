package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.staticCompositionLocalOf
import io.buszi.kitchenlab.core.model.photo.PhotoFiles

/** Where new photos are copied to. Null in previews, where none can be added. */
val LocalPhotoFiles = staticCompositionLocalOf<PhotoFiles?> { null }
