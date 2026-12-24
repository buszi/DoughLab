package io.buszi.kitchenlab.core.ui.photo

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import kotlin.uuid.Uuid

@Composable
actual fun rememberPhotoCapture(onTake: (uri: String) -> Unit, onNoCamera: () -> Unit): () -> Unit {
    val context = LocalContext.current
    // Only its success comes back from the camera, not where it saved the photo.
    var target by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(TakePhoto) { isTaken ->
        val uri = target
        target = null
        when {
            uri == null -> Unit
            isTaken -> onTake(uri)
            else -> context.contentResolver.delete(uri.toUri(), null, null)
        }
    }
    return {
        val uri = context.newPhotoUri()
        target = uri.toString()
        try {
            launcher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            target = null
            onNoCamera()
        }
    }
}

/** Lets the camera write the photo explicitly, without relying on the system to do it for this kind of intent. */
private object TakePhoto : ActivityResultContracts.TakePicture() {
    override fun createIntent(context: Context, input: Uri): Intent = super.createIntent(context, input).apply {
        clipData = ClipData.newRawUri("", input)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    }
}

/** `PhotoFiles.import` deletes the file once it is copied. */
private fun Context.newPhotoUri(): Uri {
    val folder = File(cacheDir, "camera").apply { mkdirs() }
    return FileProvider.getUriForFile(this, "$packageName.photos", File(folder, "${Uuid.random()}.jpg"))
}

@Composable
actual fun rememberPhotoPicker(onChoose: (uris: List<String>) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris -> onChoose(uris.map { it.toString() }) }
    return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}
