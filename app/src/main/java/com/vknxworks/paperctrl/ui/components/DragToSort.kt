package com.vknxworks.paperctrl.ui.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/** How hard an item held at [y] pulls a list of height [height]: -1 (up) to 1 (down), 0 away from the ends. All in dp. */
internal fun scrollPull(y: Float, height: Float): Float {
    val near = minOf(80f, height / 4).coerceAtLeast(1f)
    return (if (y < near) (y - near) / near else (y - (height - near)).coerceAtLeast(0f) / near).coerceIn(-1f, 1f)
}

/** Long-press and drag moves an item of [grid]. Held near the upper or lower end, the list scrolls along. */
class DragToSort internal constructor(private val grid: LazyGridState) {
    /** The key of the held item. */
    var held by mutableStateOf<Any?>(null)
        private set
    private var offset by mutableStateOf(Offset.Zero)
    private var fingerY by mutableFloatStateOf(0f)

    /** Puts the item with the first key at the place of the second; false when it can't. */
    internal var move: (Any, Any) -> Boolean = { _, _ -> false }

    private fun start(pos: Offset) {
        // Items are placed inside the grid's padding, which is the same on every side.
        val padding = -grid.layoutInfo.viewportStartOffset
        val (x, y) = Offset(pos.x - padding, pos.y - padding)
        held = grid.layoutInfo.visibleItemsInfo.firstOrNull { item ->
            x >= item.offset.x && x <= item.offset.x + item.size.width &&
                y >= item.offset.y && y <= item.offset.y + item.size.height
        }?.key
        offset = Offset.Zero
        fingerY = pos.y
    }

    private fun drag(amount: Offset) {
        if (held == null) return
        offset += amount
        fingerY += amount.y
        place()
    }

    private fun stop() {
        held = null
        offset = Offset.Zero
    }

    /** The held item goes to the place under it. */
    private fun place() {
        val key = held ?: return
        val items = grid.layoutInfo.visibleItemsInfo
        val current = items.firstOrNull { it.key == key } ?: return
        val x = current.offset.x + offset.x + current.size.width / 2f
        // Above the first or under the last row counts as that row.
        val top = items.first().offset.y
        val bottom = items.last().let { maxOf(it.offset.y + it.size.height, top) }
        val y = (current.offset.y + offset.y + current.size.height / 2f).coerceIn(top.toFloat(), bottom.toFloat())
        val target = items.firstOrNull { item ->
            item.key != key &&
                x >= item.offset.x && x <= item.offset.x + item.size.width &&
                y >= item.offset.y && y <= item.offset.y + item.size.height
        } ?: return
        if (!move(key, target.key)) return
        // The card jumps to its new slot; keep it under the finger.
        offset += Offset((current.offset.x - target.offset.x).toFloat(), (current.offset.y - target.offset.y).toFloat())
        // The list stays where it is, also when its first item is the one that moved.
        grid.requestScrollToItem(grid.firstVisibleItemIndex, grid.firstVisibleItemScrollOffset)
    }

    /** As long as an item is held: near an end the list scrolls, faster the nearer, and the item stays under the finger. */
    internal suspend fun scrollAlong(density: Float) {
        var before = 0L
        while (held != null) {
            val now = withFrameNanos { it }
            val seconds = if (before == 0L) 0f else ((now - before) / 1e9f).coerceAtMost(0.05f)
            before = now
            val pull = scrollPull(fingerY / density, grid.layoutInfo.viewportSize.height / density)
            if (pull == 0f || seconds == 0f) continue
            val moved = grid.dispatchRawDelta(pull * 700 * seconds * density)
            if (moved != 0f) {
                offset += Offset(0f, moved)
                place()
            }
        }
    }

    /** For the grid. [onDone] gets true when the finger was lifted, false when the drag was broken off. */
    internal fun gestures(key: Any?, onStart: () -> Unit, onDone: (Boolean) -> Unit): Modifier = Modifier.pointerInput(key) {
        detectDragGesturesAfterLongPress(
            onDragStart = { onStart(); start(it) },
            onDrag = { change, amount -> change.consume(); drag(amount) },
            onDragEnd = { stop(); onDone(true) },
            onDragCancel = { stop(); onDone(false) },
        )
    }

    /** For the item with this [key]: the held one lies above the others, under the finger. */
    fun item(key: Any): Modifier {
        val lifted = key == held
        return Modifier.zIndex(if (lifted) 1f else 0f).graphicsLayer {
            if (lifted) {
                translationX = offset.x
                translationY = offset.y
                scaleX = 1.05f
                scaleY = 1.05f
            }
        }
    }
}

@Composable
fun rememberDragToSort(grid: LazyGridState, move: (Any, Any) -> Boolean): DragToSort {
    val sort = remember(grid) { DragToSort(grid) }
    val newest by rememberUpdatedState(move)
    sort.move = { held, target -> newest(held, target) }
    val density = LocalDensity.current.density
    LaunchedEffect(sort, sort.held != null) { sort.scrollAlong(density) }
    return sort
}
