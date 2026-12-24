package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.component.FullScreenDialog
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.photo_close
import io.buszi.kitchenlab.core.ui.resources.photo_delete
import io.buszi.kitchenlab.core.ui.resources.photo_delete_confirm
import io.buszi.kitchenlab.core.ui.resources.photo_delete_message
import io.buszi.kitchenlab.core.ui.resources.photo_delete_title
import io.buszi.kitchenlab.core.ui.resources.photo_main
import io.buszi.kitchenlab.core.ui.resources.photo_number
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Whole photos on black, over the whole screen.
 *
 * @param openId the photo it starts with.
 * @param pictureText the button that makes a photo the picture of the recipe or plan.
 */
@Composable
internal fun PhotoViewer(photos: ArchivePhotosUi, openId: String, pictureText: String, onChange: (PhotoChange) -> Unit, onDismiss: () -> Unit) {
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    val pages = rememberPagerState(photos.all.indexOfFirst { it.id == openId }.coerceAtLeast(0)) { photos.all.size }
    // One less for a moment after the last one was deleted.
    val index = pages.currentPage.coerceIn(photos.all.indices)
    FullScreenDialog(onDismiss, isAlwaysDark = true) {
        PhotoViewerContent(
            photos = photos,
            index = index,
            pictureText = pictureText,
            onChange = onChange,
            onDelete = { isDeleting = true },
            onDismiss = onDismiss,
            modifier = Modifier.exposeTestTags(),
        ) { modifier ->
            HorizontalPager(pages, modifier.testTag("photo_pages"), key = { photos.all.getOrNull(it)?.id ?: it }) { page ->
                photos.all.getOrNull(page)?.let { WholePhoto(it, page + 1, photos.all.size) }
            }
        }
    }
    if (isDeleting) {
        KitchenLabDialog(
            icon = painterResource(Res.drawable.ic_delete),
            title = stringResource(Res.string.photo_delete_title),
            confirmText = stringResource(Res.string.photo_delete_confirm),
            confirmTag = "btn_confirm_delete_photo",
            onConfirm = {
                isDeleting = false
                onChange(PhotoChange.Delete(photos.all[index].id))
            },
            onDismiss = { isDeleting = false },
            isDestructive = true,
        ) {
            Text(stringResource(Res.string.photo_delete_message))
        }
    }
}

@Composable
private fun WholePhoto(photo: DishPhoto, number: Int, count: Int) =
    PhotoImage(photo.path, stringResource(Res.string.photo_number, number, count), Modifier.fillMaxSize(), ContentScale.Fit, Color.Black)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PhotoViewerContent(
    photos: ArchivePhotosUi,
    index: Int,
    pictureText: String,
    onChange: (PhotoChange) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    pages: @Composable (Modifier) -> Unit,
) {
    val photo = photos.all[index]
    Column(modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            val colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            IconButton(onDismiss, IconButtonDefaults.shapes(), Modifier.testTag("btn_close_photo"), colors = colors) {
                Icon(painterResource(Res.drawable.ic_close), stringResource(Res.string.photo_close))
            }
            Text(
                text = stringResource(Res.string.photo_number, index + 1, photos.all.size),
                modifier = Modifier.weight(1f).testTag("photo_number"),
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
            IconButton(onDelete, IconButtonDefaults.shapes(), Modifier.testTag("btn_delete_photo"), colors = colors) {
                Icon(painterResource(Res.drawable.ic_delete), stringResource(Res.string.photo_delete))
            }
        }
        pages(Modifier.weight(1f).fillMaxWidth())
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // A single photo is the main one anyway.
            if (photos.all.size > 1) {
                ChoiceButton(stringResource(Res.string.photo_main), photo.isMain, { onChange(PhotoChange.MakeMain(photo.id)) }, "btn_main_photo")
            }
            if (photos.hasSource) ChoiceButton(pictureText, photo.isPicture, { onChange(PhotoChange.MakePicture(photo.id)) }, "btn_use_photo")
        }
    }
}

/** Another photo is chosen by going to it, so tapping a chosen one doesn't take the choice away. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChoiceButton(text: String, isChosen: Boolean, onChoose: () -> Unit, testTag: String) {
    ToggleButton(
        checked = isChosen,
        onCheckedChange = { onChoose() },
        modifier = Modifier.heightIn(min = 56.dp).testTag(testTag),
        // The same in both themes, since the background is.
        colors = ToggleButtonDefaults.colors(
            containerColor = Color.Black,
            contentColor = Color.White,
            checkedContainerColor = Color.White,
            checkedContentColor = Color.Black,
        ),
        border = BorderStroke(1.dp, Color.White),
    ) {
        if (isChosen) ButtonIcon(Res.drawable.ic_check)
        Text(text)
    }
}

@PreviewLightDark
@Composable
private fun PhotoViewerPreview() {
    val photos = List(3) { DishPhoto("$it", "", isMain = it == 1, isPicture = it == 0) }
    PreviewSurface { PhotoViewerContent(ArchivePhotosUi(photos, hasSource = true), 1, "Use for the recipe", {}, {}, {}) { PhotoImage("", null, it) } }
}
