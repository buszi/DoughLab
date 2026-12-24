package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.Composable

/**
 * Returns a function that opens the phone's camera app. It works also if Android ends the app meanwhile, as long as this is
 * still in the composition when it comes back.
 *
 * @param onTake receives the uri of the photo, to be copied with `PhotoFiles.import`. Not called if the user took none.
 * @param onNoCamera called if the phone has no app for it.
 */
@Composable
expect fun rememberPhotoCapture(onTake: (uri: String) -> Unit, onNoCamera: () -> Unit): () -> Unit

/** Like [rememberPhotoCapture], but opens the system's photo picker, where the user can choose several. */
@Composable
expect fun rememberPhotoPicker(onChoose: (uris: List<String>) -> Unit): () -> Unit
