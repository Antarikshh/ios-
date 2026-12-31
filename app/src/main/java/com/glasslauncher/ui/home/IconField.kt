package com.glasslauncher.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.glasslauncher.data.AppInfo
import com.glasslauncher.data.Slot
import com.glasslauncher.ui.components.AppIcon
import com.glasslauncher.ui.theme.Motion

/** A fixed grid of slots, used for both a home page and the dock. */
@Composable
fun IconField(
    apps: List<AppInfo>,
    columns: Int,
    rows: Int,
    firstIndex: Int,
    inDock: Boolean,
    drag: DragState,
    onClick: (AppInfo, Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val cellWidth = maxWidth / columns
        val cellHeight = maxHeight / rows
        val labelSpace = if (inDock) 8.dp else 22.dp
        val iconSize = min(min(cellWidth * 0.74f, cellHeight - labelSpace), 62.dp)
        val widthPx = with(density) { cellWidth.toPx() }
        val heightPx = with(density) { cellHeight.toPx() }
        fun cell(i: Int) = IntOffset((i % columns * widthPx).toInt(), (i / columns * heightPx).toInt())

        // Invisible drop targets stay put while icons animate between them.
        repeat(columns * rows) { i ->
            val slot = Slot(inDock, firstIndex + i)
            DisposableEffect(slot) { onDispose { drag.bounds.remove(slot) } }
            Box(
                Modifier
                    .offset { cell(i) }
                    .size(cellWidth, cellHeight)
                    .onGloballyPositioned { drag.bounds[slot] = it.boundsInRoot() }
            )
        }

        apps.forEachIndexed { i, app ->
            key(app.key) {
                val position by animateIntOffsetAsState(cell(i), Motion.spec(IntOffset(1, 1)), label = "reorder")
                Box(
                    Modifier
                        .offset { position }
                        .size(cellWidth, cellHeight)
                        .graphicsLayer { alpha = if (drag.dragged?.key == app.key) 0f else 1f },
                    contentAlignment = Alignment.Center,
                ) {
                    Jiggle(active = drag.jiggling, seed = i) {
                        AppIcon(app, iconSize, showLabel = !inDock) { a, r -> if (!drag.jiggling) onClick(a, r) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Jiggle(active: Boolean, seed: Int, content: @Composable () -> Unit) {
    if (!active) {
        Box { content() }
        return
    }
    val transition = rememberInfiniteTransition(label = "jiggle")
    val angle = transition.animateFloat(
        initialValue = if (seed % 2 == 0) -1.8f else 1.8f,
        targetValue = if (seed % 2 == 0) 1.8f else -1.8f,
        animationSpec = infiniteRepeatable(tween(120 + seed % 3 * 15), RepeatMode.Reverse),
        label = "angle",
    )
    Box(Modifier.graphicsLayer { rotationZ = angle.value }) { content() }
}
