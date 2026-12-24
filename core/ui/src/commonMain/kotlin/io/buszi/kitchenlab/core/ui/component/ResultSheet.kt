package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.ui.archive.model.ArchivedUi
import io.buszi.kitchenlab.core.ui.photo.LocalPhotoFiles
import io.buszi.kitchenlab.core.ui.photo.PhotoDraft
import io.buszi.kitchenlab.core.ui.photo.PhotoInput
import io.buszi.kitchenlab.core.ui.photo.rememberPhotoDraft
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.finish
import io.buszi.kitchenlab.core.ui.resources.ic_edit
import io.buszi.kitchenlab.core.ui.resources.ic_finish
import io.buszi.kitchenlab.core.ui.resources.result_edit
import io.buszi.kitchenlab.core.ui.resources.result_note
import io.buszi.kitchenlab.core.ui.resources.result_rating
import io.buszi.kitchenlab.core.ui.resources.result_save
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Asks how a bake or a recipe turned out before it goes to the archive. The rating, the note and the photos can stay empty.
 *
 * Keep it in the composition while it is closed: it remembers what was typed, so that a stray swipe can't lose it.
 *
 * @param onFinish receives the ids of the photos too, to be added through `PhotoRepository`.
 */
@Composable
fun FinishSheet(isOpen: Boolean, title: String, message: String, onFinish: (CookingResult, photoIds: List<String>) -> Unit, onDismiss: () -> Unit) =
    ResultSheet(isOpen, title, message, stringResource(Res.string.finish), "btn_confirm_finish", CookingResult(), emptyList(), onFinish, onDismiss)

/** Changes the result and photos of something in the archive. Keep it in the composition while it is closed, like [FinishSheet]. */
@Composable
fun EditResultSheet(isOpen: Boolean, archived: ArchivedUi, onSave: (CookingResult, photoIds: List<String>) -> Unit, onDismiss: () -> Unit) = ResultSheet(
    isOpen = isOpen,
    title = stringResource(Res.string.result_edit),
    message = null,
    action = stringResource(Res.string.result_save),
    actionTag = "btn_save_result",
    initial = archived.result,
    initialPhotoIds = archived.photos.all.map { it.id },
    onConfirm = onSave,
    onDismiss = onDismiss,
)

/**
 * @param initial starts the sheet, and starts it again whenever it changes, such as after saving.
 * @param initialPhotoIds the same for the photos.
 */
@Composable
private fun ResultSheet(
    isOpen: Boolean,
    title: String,
    message: String?,
    action: String,
    actionTag: String,
    initial: CookingResult,
    initialPhotoIds: List<String>,
    onConfirm: (CookingResult, photoIds: List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var rating by rememberSaveable(initial) { mutableStateOf(initial.rating) }
    var note by rememberSaveable(initial) { mutableStateOf(initial.note) }
    val photos = rememberPhotoDraft(initialPhotoIds)
    val files = LocalPhotoFiles.current
    KitchenLabSheet(isOpen, onDismiss) {
        ResultSheetContent(
            title = title,
            message = message,
            action = action,
            actionTag = actionTag,
            result = CookingResult(rating, note),
            onChange = {
                rating = it.rating
                note = it.note
            },
            onConfirm = { onConfirm(it, photos?.photoIds ?: initialPhotoIds) },
            // A photo still being copied would be left behind.
            canConfirm = photos == null || photos.loadingCount == 0,
        ) {
            if (photos != null && files != null) PhotoInput(photos, files::pathOf)
        }
    }
}

@Composable
private fun ResultSheetContent(
    title: String,
    message: String?,
    action: String,
    actionTag: String,
    result: CookingResult,
    onChange: (CookingResult) -> Unit,
    onConfirm: (CookingResult) -> Unit,
    canConfirm: Boolean = true,
    photoInput: @Composable () -> Unit = {},
) {
    SheetContent(painterResource(if (message == null) Res.drawable.ic_edit else Res.drawable.ic_finish), title, message = message) {
        Text(stringResource(Res.string.result_rating), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        RatingInput(result.rating, onChange = { onChange(result.copy(rating = it)) })
        OutlinedTextField(
            value = result.note,
            onValueChange = { onChange(result.copy(note = it)) },
            modifier = Modifier.fillMaxWidth().testTag("input_result_note"),
            label = { Text(stringResource(Res.string.result_note)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            minLines = 3,
            maxLines = 6,
        )
        photoInput()
        SheetButton(action, onClick = { onConfirm(result) }, actionTag, enabled = canConfirm)
    }
}

@PreviewLightDark
@Composable
private fun FinishSheetPreview() {
    PreviewSurface { ResultSheetContent("Finish this bake?", "It goes to the archive.", "Finish", "finish", CookingResult(), {}, {}) { PhotoInput(PhotoDraft(emptyList(), 0, null, {}, {}, {}), pathOf = { "" }) } }
}

@PreviewLightDark
@Composable
private fun EditResultSheetPreview() {
    PreviewSurface { ResultSheetContent("Edit rating, note and photos", null, "Save", "save", CookingResult(4, "Less yeast next time"), {}, {}) { PhotoInput(PhotoDraft(listOf("1", "2"), 0, null, {}, {}, {}), pathOf = { "" }) } }
}
