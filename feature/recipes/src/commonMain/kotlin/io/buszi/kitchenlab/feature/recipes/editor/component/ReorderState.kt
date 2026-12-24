package io.buszi.kitchenlab.feature.recipes.editor.component

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Lets items of a lazy list be dragged to another place. An item can go only to the place of one with the same
 * content type. Keys must be strings.
 *
 * @param settling how a dropped item goes to its place.
 */
@Stable
internal class ReorderState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val settling: FiniteAnimationSpec<Float>,
    private val onMove: (id: String, targetId: String) -> Unit,
) {
    /** The item under the finger. */
    var heldId: String? by mutableStateOf(null)
        private set

    /** The item that isn't in its place, which is [heldId] or one that was dropped and is still on its way. */
    var draggedId: String? by mutableStateOf(null)
        private set

    /** How far the dragged item is from its place in the list. */
    var offset by mutableFloatStateOf(0f)
        private set

    /**
     * Whether items slide to a new place. Only when their order changes: while a card opens or closes, those below stay
     * attached to it, and so does the field that is being typed in.
     */
    var slidesItems by mutableStateOf(false)

    /** Where the dragged item will be once the list has been laid out again. Until then, positions are out of date. */
    private var expectedIndex: Int? = null

    /** The place that [offset] is counted from. */
    private var place = 0
    private var drop: Job? = null

    fun start(id: String) {
        drop?.cancel()
        draggedId = id
        heldId = id
        offset = 0f
        expectedIndex = null
        place = draggedItem()?.offset ?: 0
    }

    fun dragBy(distance: Float) {
        offset += distance
        moveIfOverAnother()
    }

    fun stop() {
        heldId = null
        drop = scope.launch {
            animate(offset, 0f, animationSpec = settling) { value, _ -> offset = value }
            draggedId = null
        }
    }

    /**
     * Keeps the held item under the finger when the list moves, such as when a card above it closes, and scrolls while it
     * is near the edge. Call it in every frame of a drag.
     */
    suspend fun followList(edge: Float, speed: Float) {
        stayUnderFinger()
        val item = draggedItem() ?: return
        val top = item.offset + offset
        val viewport = listState.layoutInfo
        val step = when {
            top < viewport.viewportStartOffset + edge -> -speed
            top + item.size > viewport.viewportEndOffset - edge -> speed
            else -> return
        }
        listState.scrollBy(step)
        stayUnderFinger()
        moveIfOverAnother()
    }

    private fun stayUnderFinger() {
        val item = draggedItem() ?: return
        if (expectedIndex != null && expectedIndex != item.index) return
        offset += place - item.offset
        place = item.offset
    }

    private fun draggedItem() = listState.layoutInfo.visibleItemsInfo.find { it.key == draggedId }

    private fun moveIfOverAnother() {
        stayUnderFinger()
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
        place = newPlace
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
    val scope = rememberCoroutineScope()
    val settling = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val state = remember(listState) { ReorderState(listState, scope, settling) { id, targetId -> currentOnMove(id, targetId) } }
    val density = LocalDensity.current
    LaunchedEffect(state.heldId) {
        while (state.heldId != null) {
            withFrameNanos {}
            with(density) { state.followList(edge = 32.dp.toPx(), speed = 8.dp.toPx()) }
        }
    }
    return state
}

/** For the item itself, a card in the theme's `large` shape. It is lifted while it is held, and the others move out of its way. */
@Composable
internal fun LazyItemScope.reorderable(state: ReorderState, id: String): Modifier {
    val motion = MaterialTheme.motionScheme
    val lift by animateFloatAsState(if (state.heldId == id) 1f else 0f, motion.fastSpatialSpec())
    val shape = MaterialTheme.shapes.large
    val isDragged = state.draggedId == id
    val place = if (isDragged) {
        Modifier.zIndex(1f)
    } else {
        Modifier.animateItem(
            fadeInSpec = motion.defaultEffectsSpec(),
            placementSpec = if (state.slidesItems) motion.defaultSpatialSpec() else null,
            fadeOutSpec = motion.fastEffectsSpec(),
        )
    }
    return place.graphicsLayer {
        translationY = if (isDragged) state.offset else 0f
        scaleX = 1 + 0.03f * lift
        scaleY = scaleX
        shadowElevation = (12.dp * lift.coerceAtLeast(0f)).toPx()
        this.shape = shape
    }
}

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
