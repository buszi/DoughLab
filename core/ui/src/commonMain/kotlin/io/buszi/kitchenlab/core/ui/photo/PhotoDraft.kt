package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Photos being added in a sheet, before they are saved.
 *
 * @property photoIds those it has now, copied with `PhotoFiles`.
 * @property loadingCount how many are still being copied.
 * @property problem what went wrong the last time, or null.
 */
@Stable
class PhotoDraft internal constructor(
    val photoIds: List<String>,
    val loadingCount: Int,
    val problem: PhotoProblem?,
    val onTake: () -> Unit,
    val onChoose: () -> Unit,
    val onRemove: (photoId: String) -> Unit,
)

enum class PhotoProblem { NOT_ADDED, NO_CAMERA }

/**
 * Survives the trip to the camera also if Android ends the app, so call it where it is composed even while the sheet is
 * closed. Null in previews.
 *
 * @param initial starts the draft, and starts it again whenever it changes.
 */
@Composable
internal fun rememberPhotoDraft(initial: List<String>): PhotoDraft? {
    val files = LocalPhotoFiles.current ?: return null
    var photoIds by rememberSaveable(initial) { mutableStateOf(initial) }
    // Copied one after another, and again from the start if Android ends the app in between.
    var waiting by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var problem by rememberSaveable { mutableStateOf<PhotoProblem?>(null) }
    val next = waiting.firstOrNull()
    LaunchedEffect(next) {
        if (next == null) return@LaunchedEffect
        val photoId = files.import(next)
        if (photoId == null) problem = PhotoProblem.NOT_ADDED else photoIds = photoIds + photoId
        waiting = waiting - next
    }
    fun add(uris: List<String>) {
        waiting = (waiting + uris).distinct()
    }
    val take = rememberPhotoCapture(onTake = { add(listOf(it)) }, onNoCamera = { problem = PhotoProblem.NO_CAMERA })
    val choose = rememberPhotoPicker(onChoose = ::add)
    return PhotoDraft(
        photoIds = photoIds,
        loadingCount = waiting.size,
        problem = problem,
        onTake = {
            problem = null
            take()
        },
        onChoose = {
            problem = null
            choose()
        },
        onRemove = { photoIds = photoIds - it },
    )
}
