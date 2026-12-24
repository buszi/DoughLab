package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_camera
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_image
import io.buszi.kitchenlab.core.ui.resources.photo_choose
import io.buszi.kitchenlab.core.ui.resources.photo_failed
import io.buszi.kitchenlab.core.ui.resources.photo_no_camera
import io.buszi.kitchenlab.core.ui.resources.photo_remove
import io.buszi.kitchenlab.core.ui.resources.photo_take
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Two ways of adding photos, and those added so far. */
@Composable
internal fun PhotoInput(draft: PhotoDraft, pathOf: (photoId: String) -> String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Large text needs the whole width for each button.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = if (LocalDensity.current.fontScale > 1.3f) 1 else 2,
        ) {
            AddButton(stringResource(Res.string.photo_take), Res.drawable.ic_camera, draft.onTake, Modifier.weight(1f).testTag("btn_take_photo"))
            AddButton(stringResource(Res.string.photo_choose), Res.drawable.ic_image, draft.onChoose, Modifier.weight(1f).testTag("btn_choose_photo"))
        }
        if (draft.photoIds.isNotEmpty() || draft.loadingCount > 0) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                draft.photoIds.forEachIndexed { index, id -> key(id) { AddedPhoto(pathOf(id), index + 1, onRemove = { draft.onRemove(id) }) } }
                repeat(draft.loadingCount) { LoadingPhoto() }
            }
        }
        draft.problem?.let { problem ->
            Text(
                text = stringResource(if (problem == PhotoProblem.NO_CAMERA) Res.string.photo_no_camera else Res.string.photo_failed),
                modifier = Modifier.testTag("photo_problem"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddButton(text: String, icon: DrawableResource, onClick: () -> Unit, modifier: Modifier) {
    FilledTonalButton(onClick, ButtonDefaults.shapes(), modifier.heightIn(min = 56.dp), contentPadding = ButtonDefaults.SmallContentPadding) {
        ButtonIcon(icon)
        Text(text)
    }
}

/** @param number counted from 1. */
@Composable
private fun AddedPhoto(path: String, number: Int, onRemove: () -> Unit) {
    Box(Modifier.testTag("added_photo_$number")) {
        PhotoImage(path, contentDescription = null, Modifier.size(PHOTO_SIZE).clip(MaterialTheme.shapes.large))
        // Larger than it looks, to be easy to hit.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(Spacing.minTouchTarget)
                .clip(MaterialTheme.shapes.large)
                .clickable(role = Role.Button, onClick = onRemove)
                .testTag("btn_remove_photo_$number"),
            contentAlignment = Alignment.TopEnd,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_close),
                contentDescription = stringResource(Res.string.photo_remove, number),
                modifier = Modifier.padding(6.dp).background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape).padding(3.dp).size(18.dp),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingPhoto() {
    Box(
        modifier = Modifier.size(PHOTO_SIZE).background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator()
    }
}

private val PHOTO_SIZE = 80.dp

@PreviewLightDark
@Composable
private fun PhotoInputPreview() {
    PreviewSurface {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PhotoInput(PhotoDraft(emptyList(), 0, null, {}, {}, {}), pathOf = { "" })
            PhotoInput(PhotoDraft(listOf("1", "2"), 1, null, {}, {}, {}), pathOf = { "" })
            PhotoInput(PhotoDraft(emptyList(), 0, PhotoProblem.NOT_ADDED, {}, {}, {}), pathOf = { "" })
        }
    }
}
