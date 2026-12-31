package com.glasslauncher.ui.home

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import com.glasslauncher.data.AppInfo
import com.glasslauncher.data.Slot

/** Jiggle mode and the icon currently being dragged. */
@Stable
class DragState {
    var jiggling by mutableStateOf(false)
    var dragged by mutableStateOf<AppInfo?>(null)
        private set
    var position by mutableStateOf(Offset.Zero)
        private set
    var slot: Slot? = null

    /** Screen bounds of every composed slot. Read only from gesture code. */
    val bounds = HashMap<Slot, Rect>()

    fun slotAt(point: Offset): Slot? = bounds.entries.firstOrNull { it.value.contains(point) }?.key

    fun start(app: AppInfo, from: Slot, at: Offset) {
        slot = from
        position = at
        dragged = app
    }

    fun moveTo(point: Offset) {
        position = point
    }

    fun end() {
        dragged = null
        slot = null
    }
}

/**
 * One handler for long-press and drag. It lives above the pager, so a drag survives page changes.
 * It reads events in the Initial pass so it can claim them before icons and the pager.
 */
fun Modifier.iconDragGestures(
    state: DragState,
    appAt: (Slot) -> AppInfo?,
    onLongPress: () -> Unit,
    onHover: (from: Slot, to: Slot) -> Slot,
    onDrop: () -> Unit,
): Modifier = pointerInput(state) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val from = state.slotAt(down.position) ?: return@awaitEachGesture
        val app = appAt(from) ?: return@awaitEachGesture

        if (!state.jiggling) {
            // Completes early (non-null) if the finger lifts or moves before the long-press time.
            val interrupted = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
                }
                true
            }
            if (interrupted != null) return@awaitEachGesture
            state.jiggling = true
            onLongPress()
        }

        state.start(app, from, down.position)
        try {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                event.changes.forEach { it.consume() }
                if (!change.pressed) break
                state.moveTo(change.position)
                val current = state.slot ?: break
                val target = state.slotAt(change.position)
                if (target != null && target != current) state.slot = onHover(current, target)
            }
        } finally {
            state.end()
            onDrop()
        }
    }
}
