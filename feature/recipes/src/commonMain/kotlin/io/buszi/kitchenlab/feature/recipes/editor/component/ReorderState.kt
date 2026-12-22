package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * Lets items of a lazy list be dragged to another place. An item can go only to the place of one with the same
 * content type. Keys must be strings.
 */
@Stable
internal class ReorderState(private val listState: LazyListState, private val onMove: (id: String, targetId: String) -> Unit) {

    var draggedId: String? by mutableStateOf(null)
        private set

    /** How far the dragged item is from its place in the list. */
    var offset by mutableFloatStateOf(0f)
        private set

    /** Where the dragged item will be once the list has been laid out again. Until then, positions are out of date. */
    private var expectedIndex: Int? = null

    fun start(id: String) {
        draggedId = id
        offset = 0f
        expectedIndex = null
    }

    fun dragBy(distance: Float) {
        offset += distance
        moveIfOverAnother()
    }

    fun stop() {
        draggedId = null
        offset = 0f
    }

    /** Scrolls while the item is held near the edge of the list. Call it in every frame of a drag. */
    suspend fun scrollAtEdge(edge: Float, speed: Float) {
        val item = draggedItem() ?: return
        val top = item.offset + offset
        val viewport = listState.layoutInfo
        val step = when {
            top < viewport.viewportStartOffset + edge -> -speed
            top + item.size > viewport.viewportEndOffset - edge -> speed
            else -> return
        }
        offset += listState.scrollBy(step)
        moveIfOverAnother()
    }

    private fun draggedItem() = listState.layoutInfo.visibleItemsInfo.find { it.key == draggedId }

    private fun moveIfOverAnother() {
        val dragged = draggedItem() ?: return
        if (expectedIndex != null && expectedIndex != dragged.index) return
        expectedIndex = null

        val center = dragged.offset + offset + dragged.size / 2f
        val target = listState.layoutInfo.visibleItemsInfo.find { item ->
            val middle = item.offset + item.size / 2f
            item.key != dragged.key && item.contentType == dragged.contentType &&
                if (item.index > dragged.index) center > middle && center < item.offset + item.size else center < middle && center > item.offset
        } ?: return

        val newPlace = if (target.index > dragged.index) target.offset + target.size - dragged.size else target.offset
        offset -= newPlace - dragged.offset
        expectedIndex = target.index
        // Otherwise the list would follow its first item to the new place.
        val first = listState.firstVisibleItemIndex
        if (first == dragged.index || first == target.index) listState.requestScrollToItem(first, listState.firstVisibleItemScrollOffset)
        onMove(dragged.key as String, target.key as String)
    }
}

@Composable
internal fun rememberReorderState(listState: LazyListState, onMove: (id: String, targetId: String) -> Unit): ReorderState {
    val currentOnMove by rememberUpdatedState(onMove)
    val state = remember(listState) { ReorderState(listState) { id, targetId -> currentOnMove(id, targetId) } }
    val density = LocalDensity.current
    LaunchedEffect(state.draggedId) {
        while (state.draggedId != null) {
            withFrameNanos {}
            with(density) { state.scrollAtEdge(edge = 32.dp.toPx(), speed = 8.dp.toPx()) }
        }
    }
    return state
}

/** For the item itself. The others move out of its way. */
internal fun LazyItemScope.reorderable(state: ReorderState, id: String): Modifier =
    if (state.draggedId == id) Modifier.zIndex(1f).graphicsLayer { translationY = state.offset } else Modifier.animateItem()

/** For the part of the item that is held to drag it. */
internal fun Modifier.dragHandle(state: ReorderState, id: String, onStart: () -> Unit): Modifier = pointerInput(state, id) {
    detectVerticalDragGestures(
        onDragStart = {
            state.start(id)
            onStart()
        },
        onDragEnd = state::stop,
        onDragCancel = state::stop,
    ) { change, distance ->
        change.consume()
        state.dragBy(distance)
    }
}
